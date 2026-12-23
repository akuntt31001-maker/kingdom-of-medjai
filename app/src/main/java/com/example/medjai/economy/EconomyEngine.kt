package com.example.medjai.economy

import com.example.medjai.core.BuildingInstance
import com.example.medjai.core.BuildingType
import com.example.medjai.core.PlayerResources

object EconomyEngine {

    fun computeStorageCaps(buildings: List<BuildingInstance>): Pair<Int, Int> {
        var maxGold = 0
        var maxElixir = 0
        for (b in buildings) {
            maxGold += b.type.goldStorageBonus(b.level)
            maxElixir += b.type.elixirStorageBonus(b.level)
        }
        return maxGold.coerceAtLeast(1000) to maxElixir.coerceAtLeast(1000)
    }

    fun computePopulation(buildings: List<BuildingInstance>): Int {
        return buildings.sumOf { it.type.populationBonus(it.level) }.coerceAtLeast(2)
    }

    fun computeTownHallLevel(buildings: List<BuildingInstance>): Int {
        return buildings.firstOrNull { it.type == BuildingType.TOWN_HALL }?.level ?: 1
    }

    fun computeResources(
        gold: Int,
        elixir: Int,
        xp: Int,
        buildings: List<BuildingInstance>
    ): PlayerResources {
        val (maxGold, maxElixir) = computeStorageCaps(buildings)
        return PlayerResources(
            gold = gold.coerceIn(0, maxGold),
            elixir = elixir.coerceIn(0, maxElixir),
            maxGold = maxGold,
            maxElixir = maxElixir,
            townHallLevel = computeTownHallLevel(buildings),
            population = computePopulation(buildings),
            xp = xp
        )
    }

    fun accrueProduction(
        building: BuildingInstance,
        nowMs: Long
    ): BuildingInstance {
        if (!building.type.isProducer()) return building
        val elapsedSec = ((nowMs - building.lastUpdatedMs) / 1000.0).coerceAtLeast(0.0)
        if (elapsedSec <= 0.0) return building
        val perSec = building.type.productionPerMin(building.level) / 60.0
        val cap = building.maxStored.toDouble()
        val updated = (building.storedResource + elapsedSec * perSec).coerceAtMost(cap)
        return building.copy(storedResource = updated, lastUpdatedMs = nowMs)
    }

    fun pendingCollectTotals(buildings: List<BuildingInstance>): Pair<Int, Int> {
        var gold = 0
        var elixir = 0
        for (b in buildings) {
            when (b.type) {
                BuildingType.GOLD_MINE -> gold += b.storedInt
                BuildingType.ELIXIR_COLLECTOR -> elixir += b.storedInt
                else -> Unit
            }
        }
        return gold to elixir
    }
}
