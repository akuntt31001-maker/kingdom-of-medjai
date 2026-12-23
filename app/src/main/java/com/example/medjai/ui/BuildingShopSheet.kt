package com.example.medjai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.medjai.core.BuildingCategory
import com.example.medjai.core.BuildingType
import com.example.medjai.core.PlayerResources
import com.example.ui.theme.MedjaiCrimson
import com.example.ui.theme.MedjaiElixir
import com.example.ui.theme.MedjaiGold
import com.example.ui.theme.MedjaiGoldBright
import com.example.ui.theme.MedjaiInkDark
import com.example.ui.theme.MedjaiMutedText
import com.example.ui.theme.MedjaiParchment
import com.example.ui.theme.MedjaiStoneBorder
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalEmeraldDark
import com.example.ui.theme.RoyalEmeraldSurface

@Composable
fun BuildingShopSheet(
    isOpen: Boolean,
    resources: PlayerResources,
    onSelectBuilding: (BuildingType) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<BuildingCategory?>(null) }

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = RoyalEmeraldDark,
                    border = BorderStroke(1.5.dp, MedjaiGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .clickable(enabled = false, onClick = {})
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp, bottom = 16.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.label_shop_title),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp),
                                    color = MedjaiGoldBright
                                )
                                Text(
                                    text = "Pilih bangunan 3D untuk diletakkan di grid",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MedjaiMutedText
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_shop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = MedjaiParchment
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryChip(
                                label = "Semua",
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                            BuildingCategory.entries.forEach { cat ->
                                CategoryChip(
                                    label = cat.displayName,
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val buildableList = BuildingType.entries.filter { type ->
                            type != BuildingType.TOWN_HALL &&
                                (selectedCategory == null || type.category == selectedCategory)
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 156.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                        ) {
                            items(buildableList, key = { it.name }) { type ->
                                ShopBuildingCard(
                                    type = type,
                                    canAfford = resources.gold >= type.baseCostGold &&
                                        resources.elixir >= type.baseCostElixir,
                                    onBuild = { onSelectBuilding(type) }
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
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MedjaiGold,
            selectedLabelColor = MedjaiInkDark,
            containerColor = RoyalEmeraldSurface,
            labelColor = MedjaiParchment
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MedjaiStoneBorder,
            selectedBorderColor = MedjaiGoldBright
        )
    )
}

@Composable
private fun ShopBuildingCard(
    type: BuildingType,
    canAfford: Boolean,
    onBuild: () -> Unit
) {
    val accent = buildingAccentColor(type)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RoyalEmerald,
        border = BorderStroke(1.2.dp, if (canAfford) accent.copy(alpha = 0.55f) else MedjaiStoneBorder.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = buildingIcon(type),
                        contentDescription = type.displayName,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                        color = MedjaiParchment,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${type.footprint}×${type.footprint} petak • ${type.category.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MedjaiMutedText
                    )
                }
            }

            Text(
                text = type.description,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = MedjaiParchment.copy(alpha = 0.78f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onBuild,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canAfford) MedjaiGold else RoyalEmeraldSurface,
                    contentColor = if (canAfford) MedjaiInkDark else MedjaiCrimson
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag("shop_build_${type.name.lowercase()}")
            ) {
                val isGold = type.baseCostGold > 0
                Icon(
                    imageVector = if (isGold) Icons.Filled.MonetizationOn else Icons.Filled.WaterDrop,
                    contentDescription = null,
                    tint = if (canAfford) {
                        MedjaiInkDark
                    } else if (isGold) MedjaiGold else MedjaiElixir,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = "${if (isGold) type.baseCostGold else type.baseCostElixir} ${if (isGold) "Emas" else "Elixir"}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
