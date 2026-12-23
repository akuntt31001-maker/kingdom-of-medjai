package com.example.medjai.core

data class BuildingInstance(
    val id: Long = 0L,
    val type: BuildingType,
    val gridX: Int,
    val gridZ: Int,
    val level: Int = 1,
    val storedResource: Double = 0.0,
    val lastUpdatedMs: Long = System.currentTimeMillis()
) {
    val footprint: Int get() = type.footprint
    val maxStored: Int get() = type.localCapacity(level)
    val storedInt: Int get() = storedResource.toInt().coerceIn(0, maxStored)
    val hasCollectable: Boolean get() = type.isProducer() && storedInt >= 1
}

data class PlayerResources(
    val gold: Int = 1800,
    val elixir: Int = 1800,
    val maxGold: Int = 5000,
    val maxElixir: Int = 5000,
    val townHallLevel: Int = 1,
    val population: Int = 6,
    val xp: Int = 120
)

data class GameSettings(
    val alwaysShowGrid: Boolean = false,
    val showShadows: Boolean = true,
    val soundEnabled: Boolean = true
)

data class WorldDecoration(
    val x: Float,
    val z: Float,
    val scale: Float,
    val rotationDeg: Float,
    val kind: DecoKind
)

enum class DecoKind {
    PINE_TREE,
    OAK_TREE,
    PALM_TREE,
    ROCK_CLUSTER,
    BUSH,
    BANNER_TORCH
}

sealed interface PlacementState {
    data object Idle : PlacementState
    data class PlacingNew(
        val type: BuildingType,
        val gridX: Int,
        val gridZ: Int,
        val isValid: Boolean
    ) : PlacementState

    data class MovingExisting(
        val buildingId: Long,
        val type: BuildingType,
        val originalX: Int,
        val originalZ: Int,
        val gridX: Int,
        val gridZ: Int,
        val isValid: Boolean
    ) : PlacementState
}

data class FloatingBanner(
    val id: Long,
    val message: String,
    val isPositive: Boolean = true
)

data class GameUiState(
    val isLoading: Boolean = true,
    val showTitleOverlay: Boolean = true,
    val buildings: List<BuildingInstance> = emptyList(),
    val resources: PlayerResources = PlayerResources(),
    val settings: GameSettings = GameSettings(),
    val selectedBuildingId: Long? = null,
    val placementState: PlacementState = PlacementState.Idle,
    val isShopOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val banner: FloatingBanner? = null,
    val pendingCollectGold: Int = 0,
    val pendingCollectElixir: Int = 0
) {
    val selectedBuilding: BuildingInstance?
        get() = buildings.firstOrNull { it.id == selectedBuildingId }

    val shouldRenderGrid: Boolean
        get() = settings.alwaysShowGrid || placementState !is PlacementState.Idle || selectedBuildingId != null
}
