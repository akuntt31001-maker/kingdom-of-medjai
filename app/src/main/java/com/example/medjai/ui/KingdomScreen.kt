package com.example.medjai.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medjai.camera.IsometricCamera
import com.example.medjai.core.KingdomViewModel
import com.example.medjai.core.PlacementState
import com.example.medjai.world.RenderSceneSnapshot

@Composable
fun KingdomScreen(viewModel: KingdomViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val camera = remember { IsometricCamera() }

    // Support back button cleanly across overlays, placement, and selection
    BackHandler(
        enabled = state.isShopOpen || state.isSettingsOpen ||
            state.placementState !is PlacementState.Idle || state.selectedBuildingId != null
    ) {
        when {
            state.isShopOpen -> viewModel.closeShop()
            state.isSettingsOpen -> viewModel.closeSettings()
            state.placementState !is PlacementState.Idle -> viewModel.cancelPlacement()
            state.selectedBuildingId != null -> viewModel.clearSelection()
        }
    }

    val sceneSnapshot = remember(
        state.buildings,
        state.selectedBuildingId,
        state.placementState,
        state.shouldRenderGrid,
        state.settings.showShadows
    ) {
        RenderSceneSnapshot(
            buildings = state.buildings,
            selectedBuildingId = state.selectedBuildingId,
            placementState = state.placementState,
            showGrid = state.shouldRenderGrid,
            showShadows = state.settings.showShadows
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed live 3D isometric kingdom world
        MedjaiGLView(
            sceneSnapshot = sceneSnapshot,
            camera = camera,
            onWorldTap = { wx, wz -> viewModel.handleWorldTap(wx, wz) },
            modifier = Modifier.fillMaxSize()
        )

        // Active Gameplay HUD (hidden while on Title Intro screen so the 3D citadel breathes)
        if (!state.showTitleOverlay) {
            TopKingdomHud(
                resources = state.resources,
                onSettingsClick = viewModel::openSettings,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            )

            // Notification Banner
            ToastBannerOverlay(
                banner = state.banner,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 86.dp)
            )

            // Right-edge compact controls
            if (state.placementState is PlacementState.Idle) {
                FloatingSideControls(
                    showGrid = state.settings.alwaysShowGrid,
                    pendingGold = state.pendingCollectGold,
                    pendingElixir = state.pendingCollectElixir,
                    onToggleGrid = viewModel::toggleAlwaysShowGrid,
                    onCenterCamera = { camera.centerOnVillage() },
                    onCollectAll = viewModel::collectAllResources,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                )
            }

            // Bottom Action Area: Placement bar, OR Inspector, OR Build FAB
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                when {
                    state.placementState !is PlacementState.Idle -> {
                        PlacementControlBar(
                            placementState = state.placementState,
                            onNudge = { dx, dz ->
                                val curX = when (val p = state.placementState) {
                                    is PlacementState.PlacingNew -> p.gridX
                                    is PlacementState.MovingExisting -> p.gridX
                                    PlacementState.Idle -> 0
                                }
                                val curZ = when (val p = state.placementState) {
                                    is PlacementState.PlacingNew -> p.gridZ
                                    is PlacementState.MovingExisting -> p.gridZ
                                    PlacementState.Idle -> 0
                                }
                                viewModel.updatePlacementTarget(curX + dx, curZ + dz)
                            },
                            onConfirm = viewModel::confirmPlacement,
                            onCancel = viewModel::cancelPlacement
                        )
                    }
                    state.selectedBuilding != null -> {
                        BuildingInspectorPanel(
                            building = state.selectedBuilding,
                            resources = state.resources,
                            onCollect = { state.selectedBuilding?.id?.let(viewModel::collectFromBuilding) },
                            onMove = viewModel::startMovingSelected,
                            onUpgrade = viewModel::upgradeSelectedBuilding,
                            onRemove = viewModel::removeSelectedBuilding,
                            onClose = viewModel::clearSelection
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier.padding(bottom = 4.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            FloatingBuildFab(onClick = viewModel::openShop)
                        }
                    }
                }
            }
        }

        // Building Shop Drawer
        BuildingShopSheet(
            isOpen = state.isShopOpen,
            resources = state.resources,
            onSelectBuilding = viewModel::startPlacingBuilding,
            onDismiss = viewModel::closeShop
        )

        // Settings Dialog
        KingdomSettingsDialog(
            isOpen = state.isSettingsOpen,
            settings = state.settings,
            onToggleGrid = viewModel::toggleAlwaysShowGrid,
            onToggleShadows = viewModel::toggleShowShadows,
            onToggleSound = viewModel::toggleSound,
            onResetVillage = viewModel::resetVillage,
            onDismiss = viewModel::closeSettings
        )

        // Title Intro Overlay (fades seamlessly into the live 3D kingdom)
        KingdomTitleOverlay(
            visible = state.showTitleOverlay && !state.isLoading,
            onEnterKingdom = viewModel::enterKingdom
        )
    }
}
