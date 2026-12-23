package com.example.medjai.storage

import com.example.medjai.core.BuildingInstance
import com.example.medjai.core.BuildingType
import com.example.medjai.core.GameSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MedjaiRepository(private val dao: MedjaiDao) {

    val buildingsFlow: Flow<List<BuildingInstance>> = dao.observeBuildings().map { list ->
        list.mapNotNull { it.toDomain() }
    }

    val playerStateFlow: Flow<PlayerStateEntity?> = dao.observePlayerState()

    val settingsFlow: Flow<GameSettings> = dao.observeSettings().map { entity ->
        if (entity == null) GameSettings()
        else GameSettings(
            alwaysShowGrid = entity.alwaysShowGrid,
            showShadows = entity.showShadows,
            soundEnabled = entity.soundEnabled
        )
    }

    suspend fun ensureInitialized() {
        val existing = dao.getBuildingsOnce()
        if (existing.isEmpty()) {
            seedStarterKingdom()
        }
        if (dao.getPlayerStateOnce() == null) {
            dao.upsertPlayerState(
                PlayerStateEntity(
                    id = 1,
                    gold = 1800,
                    elixir = 1800,
                    xp = 120,
                    townHallLevel = 1,
                    lastSavedMs = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun resetStarterKingdom() {
        dao.clearAllBuildings()
        seedStarterKingdom()
        dao.upsertPlayerState(
            PlayerStateEntity(
                id = 1,
                gold = 1800,
                elixir = 1800,
                xp = 120,
                townHallLevel = 1,
                lastSavedMs = System.currentTimeMillis()
            )
        )
    }

    private suspend fun seedStarterKingdom() {
        val now = System.currentTimeMillis()
        // Grid is 20x20 (0..19). Place a well-balanced royal starter village at the center.
        val starter = listOf(
            BuildingEntity(
                typeName = BuildingType.TOWN_HALL.name,
                gridX = 8, gridZ = 8, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.HOUSE.name,
                gridX = 5, gridZ = 8, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.GOLD_MINE.name,
                gridX = 4, gridZ = 12, level = 1, storedResource = 110.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.ELIXIR_COLLECTOR.name,
                gridX = 13, gridZ = 12, level = 1, storedResource = 110.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.GOLD_STORAGE.name,
                gridX = 4, gridZ = 4, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.ELIXIR_STORAGE.name,
                gridX = 13, gridZ = 4, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.ARCHER_TOWER.name,
                gridX = 13, gridZ = 8, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.CANNON.name,
                gridX = 9, gridZ = 13, level = 1, storedResource = 0.0, lastUpdatedMs = now
            ),
            BuildingEntity(
                typeName = BuildingType.BARRACKS.name,
                gridX = 8, gridZ = 4, level = 1, storedResource = 0.0, lastUpdatedMs = now
            )
        )
        dao.insertBuildings(starter)
    }

    suspend fun insertBuilding(instance: BuildingInstance): Long {
        return dao.insertBuilding(instance.toEntity())
    }

    suspend fun updateBuilding(instance: BuildingInstance) {
        dao.updateBuilding(instance.toEntity())
    }

    suspend fun deleteBuilding(id: Long) {
        dao.deleteBuildingById(id)
    }

    suspend fun savePlayerState(gold: Int, elixir: Int, xp: Int, townHallLevel: Int) {
        dao.upsertPlayerState(
            PlayerStateEntity(
                id = 1,
                gold = gold,
                elixir = elixir,
                xp = xp,
                townHallLevel = townHallLevel,
                lastSavedMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveSettings(settings: GameSettings) {
        dao.upsertSettings(
            GameSettingsEntity(
                id = 1,
                alwaysShowGrid = settings.alwaysShowGrid,
                showShadows = settings.showShadows,
                soundEnabled = settings.soundEnabled
            )
        )
    }

    private fun BuildingEntity.toDomain(): BuildingInstance? {
        val parsed = runCatching { BuildingType.valueOf(typeName) }.getOrNull() ?: return null
        return BuildingInstance(
            id = id,
            type = parsed,
            gridX = gridX,
            gridZ = gridZ,
            level = level,
            storedResource = storedResource,
            lastUpdatedMs = lastUpdatedMs
        )
    }

    private fun BuildingInstance.toEntity(): BuildingEntity = BuildingEntity(
        id = id,
        typeName = type.name,
        gridX = gridX,
        gridZ = gridZ,
        level = level,
        storedResource = storedResource,
        lastUpdatedMs = lastUpdatedMs
    )
}
