package com.example.medjai.core

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medjai.economy.EconomyEngine
import com.example.medjai.storage.MedjaiDatabase
import com.example.medjai.storage.MedjaiRepository
import com.example.medjai.world.GridSystem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KingdomViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MedjaiRepository(
        MedjaiDatabase.getInstance(application).medjaiDao()
    )

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var bannerCounter = 0L
    private var bannerDismissJob: Job? = null
    private var liveBuildings: List<BuildingInstance> = emptyList()
    private var savedGold = 1800
    private var savedElixir = 1800
    private var savedXp = 120
    private var tickSaveCounter = 0

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            combine(
                repository.buildingsFlow,
                repository.playerStateFlow,
                repository.settingsFlow
            ) { buildings, player, settings ->
                val now = System.currentTimeMillis()
                // Accrue offline/elapsed production seamlessly on load
                val accrued = buildings.map { EconomyEngine.accrueProduction(it, now) }
                Triple(accrued, player, settings)
            }.collect { (buildings, player, settings) ->
                liveBuildings = buildings
                if (player != null) {
                    savedGold = player.gold
                    savedElixir = player.elixir
                    savedXp = player.xp
                }
                val resources = EconomyEngine.computeResources(savedGold, savedElixir, savedXp, buildings)
                val (pendingGold, pendingElixir) = EconomyEngine.pendingCollectTotals(buildings)
                _uiState.update { cur ->
                    val validSelection = cur.selectedBuildingId?.takeIf { id ->
                        buildings.any { it.id == id }
                    }
                    cur.copy(
                        isLoading = false,
                        buildings = buildings,
                        resources = resources,
                        settings = settings,
                        selectedBuildingId = validSelection,
                        pendingCollectGold = pendingGold,
                        pendingCollectElixir = pendingElixir
                    )
                }
            }
        }
        startProductionLoop()
    }

    private fun startProductionLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                val cur = _uiState.value
                if (cur.isLoading || cur.buildings.isEmpty()) continue

                val updated = cur.buildings.map { EconomyEngine.accrueProduction(it, now) }
                liveBuildings = updated
                val (pendingGold, pendingElixir) = EconomyEngine.pendingCollectTotals(updated)
                _uiState.update {
                    it.copy(
                        buildings = updated,
                        pendingCollectGold = pendingGold,
                        pendingCollectElixir = pendingElixir
                    )
                }
                // Persist producer accumulation locally every 15 seconds so offline closing never loses progress
                tickSaveCounter++
                if (tickSaveCounter >= 15) {
                    tickSaveCounter = 0
                    updated.filter { it.type.isProducer() }.forEach { b ->
                        repository.updateBuilding(b)
                    }
                }
            }
        }
    }

    fun enterKingdom() {
        SoundFx.playPlace(_uiState.value.settings.soundEnabled)
        _uiState.update { it.copy(showTitleOverlay = false) }
    }

    fun openShop() {
        SoundFx.playClick(_uiState.value.settings.soundEnabled)
        _uiState.update {
            it.copy(
                isShopOpen = true,
                isSettingsOpen = false,
                selectedBuildingId = null
            )
        }
    }

    fun closeShop() {
        _uiState.update { it.copy(isShopOpen = false) }
    }

    fun openSettings() {
        SoundFx.playClick(_uiState.value.settings.soundEnabled)
        _uiState.update { it.copy(isSettingsOpen = true, isShopOpen = false) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun toggleAlwaysShowGrid() {
        val next = _uiState.value.settings.copy(
            alwaysShowGrid = !_uiState.value.settings.alwaysShowGrid
        )
        SoundFx.playClick(next.soundEnabled)
        viewModelScope.launch { repository.saveSettings(next) }
    }

    fun toggleShowShadows() {
        val next = _uiState.value.settings.copy(
            showShadows = !_uiState.value.settings.showShadows
        )
        SoundFx.playClick(next.soundEnabled)
        viewModelScope.launch { repository.saveSettings(next) }
    }

    fun toggleSound() {
        val next = _uiState.value.settings.copy(
            soundEnabled = !_uiState.value.settings.soundEnabled
        )
        if (next.soundEnabled) SoundFx.playClick(true)
        viewModelScope.launch { repository.saveSettings(next) }
    }

    fun startPlacingBuilding(type: BuildingType) {
        val res = _uiState.value.resources
        val sound = _uiState.value.settings.soundEnabled
        if (res.gold < type.baseCostGold) {
            SoundFx.playError(sound)
            showBanner("Emas tidak cukup untuk ${type.displayName}!", isPositive = false)
            return
        }
        if (res.elixir < type.baseCostElixir) {
            SoundFx.playError(sound)
            showBanner("Elixir tidak cukup untuk ${type.displayName}!", isPositive = false)
            return
        }

        val (openX, openZ) = GridSystem.findOpenSpot(type.footprint, _uiState.value.buildings)
        val valid = GridSystem.canPlace(openX, openZ, type.footprint, _uiState.value.buildings)
        SoundFx.playClick(sound)
        _uiState.update {
            it.copy(
                isShopOpen = false,
                selectedBuildingId = null,
                placementState = PlacementState.PlacingNew(type, openX, openZ, valid)
            )
        }
    }

    fun startMovingSelected() {
        val selected = _uiState.value.selectedBuilding ?: return
        SoundFx.playClick(_uiState.value.settings.soundEnabled)
        _uiState.update {
            it.copy(
                placementState = PlacementState.MovingExisting(
                    buildingId = selected.id,
                    type = selected.type,
                    originalX = selected.gridX,
                    originalZ = selected.gridZ,
                    gridX = selected.gridX,
                    gridZ = selected.gridZ,
                    isValid = true
                )
            )
        }
    }

    fun updatePlacementTarget(gridX: Int, gridZ: Int) {
        val cur = _uiState.value
        when (val p = cur.placementState) {
            is PlacementState.PlacingNew -> {
                val clampedX = gridX.coerceIn(0, GridSystem.GRID_SIZE - p.type.footprint)
                val clampedZ = gridZ.coerceIn(0, GridSystem.GRID_SIZE - p.type.footprint)
                if (clampedX == p.gridX && clampedZ == p.gridZ) return
                val valid = GridSystem.canPlace(clampedX, clampedZ, p.type.footprint, cur.buildings)
                _uiState.update {
                    it.copy(placementState = p.copy(gridX = clampedX, gridZ = clampedZ, isValid = valid))
                }
            }
            is PlacementState.MovingExisting -> {
                val clampedX = gridX.coerceIn(0, GridSystem.GRID_SIZE - p.type.footprint)
                val clampedZ = gridZ.coerceIn(0, GridSystem.GRID_SIZE - p.type.footprint)
                if (clampedX == p.gridX && clampedZ == p.gridZ) return
                val valid = GridSystem.canPlace(
                    clampedX, clampedZ, p.type.footprint, cur.buildings, ignoreBuildingId = p.buildingId
                )
                _uiState.update {
                    it.copy(placementState = p.copy(gridX = clampedX, gridZ = clampedZ, isValid = valid))
                }
            }
            PlacementState.Idle -> Unit
        }
    }

    fun cancelPlacement() {
        SoundFx.playClick(_uiState.value.settings.soundEnabled)
        _uiState.update { it.copy(placementState = PlacementState.Idle) }
    }

    fun confirmPlacement() {
        val cur = _uiState.value
        val sound = cur.settings.soundEnabled
        when (val p = cur.placementState) {
            is PlacementState.PlacingNew -> {
                if (!p.isValid) {
                    SoundFx.playError(sound)
                    showBanner("Lokasi terhalang bangunan lain!", isPositive = false)
                    return
                }
                if (cur.resources.gold < p.type.baseCostGold || cur.resources.elixir < p.type.baseCostElixir) {
                    SoundFx.playError(sound)
                    showBanner("Sumber daya tidak cukup!", isPositive = false)
                    return
                }
                val newGold = cur.resources.gold - p.type.baseCostGold
                val newElixir = cur.resources.elixir - p.type.baseCostElixir
                val newXp = cur.resources.xp + 25
                val entity = BuildingInstance(
                    type = p.type,
                    gridX = p.gridX,
                    gridZ = p.gridZ,
                    level = 1,
                    storedResource = 0.0,
                    lastUpdatedMs = System.currentTimeMillis()
                )
                SoundFx.playPlace(sound)
                _uiState.update { it.copy(placementState = PlacementState.Idle) }
                viewModelScope.launch {
                    val insertedId = repository.insertBuilding(entity)
                    repository.savePlayerState(newGold, newElixir, newXp, cur.resources.townHallLevel)
                    _uiState.update { it.copy(selectedBuildingId = insertedId) }
                }
                showBanner("${p.type.displayName} selesai dibangun!", isPositive = true)
            }
            is PlacementState.MovingExisting -> {
                if (!p.isValid) {
                    SoundFx.playError(sound)
                    showBanner("Tidak bisa dipindah ke lokasi itu!", isPositive = false)
                    return
                }
                val target = cur.buildings.firstOrNull { it.id == p.buildingId } ?: return
                val moved = target.copy(gridX = p.gridX, gridZ = p.gridZ)
                SoundFx.playPlace(sound)
                _uiState.update { it.copy(placementState = PlacementState.Idle) }
                viewModelScope.launch {
                    repository.updateBuilding(moved)
                }
                showBanner("${target.type.displayName} dipindahkan", isPositive = true)
            }
            PlacementState.Idle -> Unit
        }
    }

    fun handleWorldTap(worldX: Float, worldZ: Float) {
        val cur = _uiState.value
        val (gx, gz) = GridSystem.worldToGrid(worldX, worldZ)

        // If placing or moving, tapping a grid tile snaps the preview there
        if (cur.placementState !is PlacementState.Idle) {
            val fp = when (val p = cur.placementState) {
                is PlacementState.PlacingNew -> p.type.footprint
                is PlacementState.MovingExisting -> p.type.footprint
                PlacementState.Idle -> 1
            }
            updatePlacementTarget(gx - fp / 2, gz - fp / 2)
            return
        }

        // Tap on a building: if producer with ready loot, collect AND select!
        val tapped = GridSystem.findBuildingAt(worldX, worldZ, cur.buildings)
        if (tapped == null) {
            _uiState.update { it.copy(selectedBuildingId = null) }
            return
        }
        if (tapped.hasCollectable) {
            collectFromBuilding(tapped.id)
        } else {
            SoundFx.playClick(cur.settings.soundEnabled)
        }
        _uiState.update { it.copy(selectedBuildingId = tapped.id) }
    }

    fun collectFromBuilding(buildingId: Long) {
        val cur = _uiState.value
        val target = cur.buildings.firstOrNull { it.id == buildingId } ?: return
        val amount = target.storedInt
        if (amount <= 0) return

        var newGold = cur.resources.gold
        var newElixir = cur.resources.elixir
        val label: String
        when (target.type) {
            BuildingType.GOLD_MINE -> {
                val room = cur.resources.maxGold - cur.resources.gold
                val added = amount.coerceAtMost(room.coerceAtLeast(0))
                if (added <= 0) {
                    SoundFx.playError(cur.settings.soundEnabled)
                    showBanner("Gudang Emas penuh!", isPositive = false)
                    return
                }
                newGold += added
                label = "+$added Emas"
            }
            BuildingType.ELIXIR_COLLECTOR -> {
                val room = cur.resources.maxElixir - cur.resources.elixir
                val added = amount.coerceAtMost(room.coerceAtLeast(0))
                if (added <= 0) {
                    SoundFx.playError(cur.settings.soundEnabled)
                    showBanner("Gudang Elixir penuh!", isPositive = false)
                    return
                }
                newElixir += added
                label = "+$added Elixir"
            }
            else -> return
        }

        val updated = target.copy(
            storedResource = 0.0,
            lastUpdatedMs = System.currentTimeMillis()
        )
        SoundFx.playCollect(cur.settings.soundEnabled)
        viewModelScope.launch {
            repository.updateBuilding(updated)
            repository.savePlayerState(newGold, newElixir, cur.resources.xp + 5, cur.resources.townHallLevel)
        }
        showBanner(label, isPositive = true)
    }

    fun collectAllResources() {
        val cur = _uiState.value
        val producers = cur.buildings.filter { it.hasCollectable }
        if (producers.isEmpty()) return

        var goldAdded = 0
        var elixirAdded = 0
        var remGold = (cur.resources.maxGold - cur.resources.gold).coerceAtLeast(0)
        var remElixir = (cur.resources.maxElixir - cur.resources.elixir).coerceAtLeast(0)
        val now = System.currentTimeMillis()
        val updatedProducers = mutableListOf<BuildingInstance>()

        for (p in producers) {
            if (p.type == BuildingType.GOLD_MINE && remGold > 0) {
                val take = p.storedInt.coerceAtMost(remGold)
                goldAdded += take
                remGold -= take
                updatedProducers.add(p.copy(storedResource = (p.storedInt - take).toDouble(), lastUpdatedMs = now))
            } else if (p.type == BuildingType.ELIXIR_COLLECTOR && remElixir > 0) {
                val take = p.storedInt.coerceAtMost(remElixir)
                elixirAdded += take
                remElixir -= take
                updatedProducers.add(p.copy(storedResource = (p.storedInt - take).toDouble(), lastUpdatedMs = now))
            }
        }
        if (goldAdded == 0 && elixirAdded == 0) {
            SoundFx.playError(cur.settings.soundEnabled)
            showBanner("Penyimpanan sudah penuh!", isPositive = false)
            return
        }
        SoundFx.playCollect(cur.settings.soundEnabled)
        viewModelScope.launch {
            updatedProducers.forEach { repository.updateBuilding(it) }
            repository.savePlayerState(
                cur.resources.gold + goldAdded,
                cur.resources.elixir + elixirAdded,
                cur.resources.xp + 8,
                cur.resources.townHallLevel
            )
        }
        val msg = buildString {
            if (goldAdded > 0) append("+$goldAdded Emas")
            if (goldAdded > 0 && elixirAdded > 0) append("  •  ")
            if (elixirAdded > 0) append("+$elixirAdded Elixir")
        }
        showBanner(msg, isPositive = true)
    }

    fun upgradeSelectedBuilding() {
        val cur = _uiState.value
        val b = cur.selectedBuilding ?: return
        val sound = cur.settings.soundEnabled

        if (b.level >= b.type.maxLevel) {
            SoundFx.playError(sound)
            showBanner("Bangunan sudah level maksimal!", isPositive = false)
            return
        }
        val reqTh = b.type.requiredTownHallForUpgrade(b.level)
        if (b.type != BuildingType.TOWN_HALL && cur.resources.townHallLevel < reqTh) {
            SoundFx.playError(sound)
            showBanner("Butuh Town Hall Lv.$reqTh!", isPositive = false)
            return
        }
        val costGold = b.type.upgradeCostGold(b.level)
        val costElixir = b.type.upgradeCostElixir(b.level)
        if (cur.resources.gold < costGold) {
            SoundFx.playError(sound)
            showBanner("Emas tidak cukup ($costGold)!", isPositive = false)
            return
        }
        if (cur.resources.elixir < costElixir) {
            SoundFx.playError(sound)
            showBanner("Elixir tidak cukup ($costElixir)!", isPositive = false)
            return
        }

        val upgraded = b.copy(level = b.level + 1, lastUpdatedMs = System.currentTimeMillis())
        val nextTh = if (b.type == BuildingType.TOWN_HALL) upgraded.level else cur.resources.townHallLevel
        SoundFx.playUpgrade(sound)
        viewModelScope.launch {
            repository.updateBuilding(upgraded)
            repository.savePlayerState(
                cur.resources.gold - costGold,
                cur.resources.elixir - costElixir,
                cur.resources.xp + 60 * b.level,
                nextTh
            )
        }
        showBanner("${b.type.displayName} naik ke Lv.${upgraded.level}!", isPositive = true)
    }

    fun removeSelectedBuilding() {
        val cur = _uiState.value
        val b = cur.selectedBuilding ?: return
        if (!b.type.isRemovable()) return
        val refundGold = (b.type.baseCostGold * 0.5).toInt()
        val refundElixir = (b.type.baseCostElixir * 0.5).toInt()
        SoundFx.playClick(cur.settings.soundEnabled)
        _uiState.update { it.copy(selectedBuildingId = null) }
        viewModelScope.launch {
            repository.deleteBuilding(b.id)
            repository.savePlayerState(
                (cur.resources.gold + refundGold).coerceAtMost(cur.resources.maxGold),
                (cur.resources.elixir + refundElixir).coerceAtMost(cur.resources.maxElixir),
                cur.resources.xp,
                cur.resources.townHallLevel
            )
        }
        showBanner("${b.type.displayName} dibongkar", isPositive = true)
    }

    fun resetVillage() {
        SoundFx.playClick(_uiState.value.settings.soundEnabled)
        _uiState.update {
            it.copy(
                selectedBuildingId = null,
                placementState = PlacementState.Idle,
                isSettingsOpen = false
            )
        }
        viewModelScope.launch { repository.resetStarterKingdom() }
        showBanner("Desa awal KINGDOM OF MEDJAI dipulihkan", isPositive = true)
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedBuildingId = null) }
    }

    private fun showBanner(message: String, isPositive: Boolean) {
        bannerCounter++
        val id = bannerCounter
        _uiState.update { it.copy(banner = FloatingBanner(id, message, isPositive)) }
        bannerDismissJob?.cancel()
        bannerDismissJob = viewModelScope.launch {
            delay(2300L)
            _uiState.update { cur -> if (cur.banner?.id == id) cur.copy(banner = null) else cur }
        }
    }
}
