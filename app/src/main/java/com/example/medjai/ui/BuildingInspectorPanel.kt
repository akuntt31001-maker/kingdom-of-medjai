package com.example.medjai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.medjai.core.BuildingInstance
import com.example.medjai.core.BuildingType
import com.example.medjai.core.PlacementState
import com.example.medjai.core.PlayerResources
import com.example.ui.theme.MedjaiCrimson
import com.example.ui.theme.MedjaiElixir
import com.example.ui.theme.MedjaiGold
import com.example.ui.theme.MedjaiGoldBright
import com.example.ui.theme.MedjaiInkDark
import com.example.ui.theme.MedjaiMutedText
import com.example.ui.theme.MedjaiParchment
import com.example.ui.theme.MedjaiStoneBorder
import com.example.ui.theme.MedjaiSuccess
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalEmeraldDark
import com.example.ui.theme.RoyalEmeraldSurface

@Composable
fun BuildingInspectorPanel(
    building: BuildingInstance?,
    resources: PlayerResources,
    onCollect: () -> Unit,
    onMove: () -> Unit,
    onUpgrade: () -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = building != null,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = modifier
    ) {
        if (building != null) {
            val accent = buildingAccentColor(building.type)
            val isMax = building.level >= building.type.maxLevel
            val goldCost = building.type.upgradeCostGold(building.level)
            val elixirCost = building.type.upgradeCostElixir(building.level)
            val reqTh = building.type.requiredTownHallForUpgrade(building.level)
            val thLocked = building.type != BuildingType.TOWN_HALL && resources.townHallLevel < reqTh
            val canAfford = !isMax && !thLocked &&
                resources.gold >= goldCost && resources.elixir >= elixirCost

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalEmeraldDark.copy(alpha = 0.95f),
                border = BorderStroke(1.5.dp, MedjaiGold),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = buildingIcon(building.type),
                                contentDescription = building.type.displayName,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = building.type.displayName,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 16.sp),
                                    color = MedjaiParchment
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MedjaiGold.copy(alpha = 0.20f)
                                ) {
                                    Text(
                                        text = "Lv.${building.level}/${building.type.maxLevel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MedjaiGoldBright,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = buildStatSummary(building),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MedjaiMutedText
                            )
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("close_inspector_button")) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = MedjaiMutedText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (building.hasCollectable) {
                            Button(
                                onClick = onCollect,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (building.type == BuildingType.GOLD_MINE) MedjaiGold else MedjaiElixir,
                                    contentColor = MedjaiInkDark
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("inspector_collect_button")
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+${building.storedInt}", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        OutlinedButton(
                            onClick = onMove,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MedjaiStoneBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("inspector_move_button")
                        ) {
                            Icon(
                                Icons.Filled.OpenWith,
                                contentDescription = stringResource(R.string.action_move),
                                tint = MedjaiParchment,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.action_move),
                                style = MaterialTheme.typography.labelLarge,
                                color = MedjaiParchment
                            )
                        }

                        // Primary Upgrade Action
                        Button(
                            onClick = onUpgrade,
                            enabled = !isMax,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) MedjaiGold else RoyalEmeraldSurface,
                                contentColor = if (canAfford) MedjaiInkDark else MedjaiMutedText,
                                disabledContainerColor = RoyalEmeraldSurface,
                                disabledContentColor = MedjaiMutedText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inspector_upgrade_button")
                        ) {
                            when {
                                isMax -> Text("MAX", style = MaterialTheme.typography.labelLarge)
                                thLocked -> Text("Butuh TH $reqTh", style = MaterialTheme.typography.labelLarge)
                                else -> {
                                    val isGold = goldCost > 0
                                    Icon(
                                        imageVector = Icons.Filled.ArrowUpward,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${if (isGold) goldCost else elixirCost}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = if (isGold) Icons.Filled.MonetizationOn else Icons.Filled.WaterDrop,
                                        contentDescription = null,
                                        tint = if (canAfford) MedjaiInkDark else if (isGold) MedjaiGold else MedjaiElixir,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        if (building.type.isRemovable()) {
                            IconButton(
                                onClick = onRemove,
                                modifier = Modifier.testTag("inspector_remove_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_remove),
                                    tint = MedjaiCrimson
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlacementControlBar(
    placementState: PlacementState,
    onNudge: (dx: Int, dz: Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = placementState !is PlacementState.Idle
    AnimatedVisibility(
        visible = active,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = modifier
    ) {
        if (placementState !is PlacementState.Idle) {
            val isValid = when (placementState) {
                is PlacementState.PlacingNew -> placementState.isValid
                is PlacementState.MovingExisting -> placementState.isValid
                PlacementState.Idle -> false
            }
            val type = when (placementState) {
                is PlacementState.PlacingNew -> placementState.type
                is PlacementState.MovingExisting -> placementState.type
                PlacementState.Idle -> BuildingType.HOUSE
            }
            val gx = when (placementState) {
                is PlacementState.PlacingNew -> placementState.gridX
                is PlacementState.MovingExisting -> placementState.gridX
                PlacementState.Idle -> 0
            }
            val gz = when (placementState) {
                is PlacementState.PlacingNew -> placementState.gridZ
                is PlacementState.MovingExisting -> placementState.gridZ
                PlacementState.Idle -> 0
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalEmeraldDark.copy(alpha = 0.95f),
                border = BorderStroke(1.8.dp, if (isValid) MedjaiSuccess else MedjaiCrimson),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${type.displayName} (${gx}, ${gz})",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp),
                                color = MedjaiParchment
                            )
                            Text(
                                text = if (isValid) stringResource(R.string.label_placement_valid)
                                else stringResource(R.string.label_placement_invalid),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isValid) MedjaiSuccess else MedjaiCrimson
                            )
                        }
                        // Fine grid nudge pad for effortless exact snapping
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onNudge(-1, 0) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Geser kiri", tint = MedjaiParchment)
                            }
                            Column {
                                IconButton(onClick = { onNudge(0, -1) }) {
                                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Geser atas", tint = MedjaiParchment)
                                }
                                IconButton(onClick = { onNudge(0, 1) }) {
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Geser bawah", tint = MedjaiParchment)
                                }
                            }
                            IconButton(onClick = { onNudge(1, 0) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Geser kanan", tint = MedjaiParchment)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, MedjaiCrimson),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("cancel_placement_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = MedjaiCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_cancel),
                                style = MaterialTheme.typography.labelLarge,
                                color = MedjaiCrimson
                            )
                        }

                        Button(
                            onClick = onConfirm,
                            enabled = isValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedjaiSuccess,
                                contentColor = MedjaiInkDark,
                                disabledContainerColor = RoyalEmeraldSurface,
                                disabledContentColor = MedjaiMutedText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("confirm_placement_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_confirm),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildStatSummary(b: BuildingInstance): String {
    val hp = "HP ${b.type.maxHp(b.level)}"
    val extra = when (b.type) {
        BuildingType.TOWN_HALL -> "Kapasitas +${b.type.goldStorageBonus(b.level)}"
        BuildingType.HOUSE -> "Warga +${b.type.populationBonus(b.level)}"
        BuildingType.GOLD_MINE -> "Produksi ${b.type.productionPerMin(b.level)}/mnt • Simpan ${b.storedInt}/${b.maxStored}"
        BuildingType.ELIXIR_COLLECTOR -> "Produksi ${b.type.productionPerMin(b.level)}/mnt • Simpan ${b.storedInt}/${b.maxStored}"
        BuildingType.GOLD_STORAGE -> "Kapasitas Emas +${b.type.goldStorageBonus(b.level)}"
        BuildingType.ELIXIR_STORAGE -> "Kapasitas Elixir +${b.type.elixirStorageBonus(b.level)}"
        BuildingType.ARCHER_TOWER, BuildingType.CANNON -> "Serangan ${b.type.defenseDps(b.level)} DPS"
        BuildingType.BARRACKS -> "Kapasitas Pasukan +${b.type.populationBonus(b.level)}"
    }
    return "$hp • $extra"
}
