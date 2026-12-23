package com.example.medjai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.GridOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.medjai.core.BuildingType
import com.example.medjai.core.FloatingBanner
import com.example.medjai.core.PlayerResources
import com.example.ui.theme.MedjaiCrimson
import com.example.ui.theme.MedjaiElixir
import com.example.ui.theme.MedjaiElixirDark
import com.example.ui.theme.MedjaiGold
import com.example.ui.theme.MedjaiGoldBright
import com.example.ui.theme.MedjaiGoldDark
import com.example.ui.theme.MedjaiInkDark
import com.example.ui.theme.MedjaiParchment
import com.example.ui.theme.MedjaiStoneBorder
import com.example.ui.theme.MedjaiSuccess
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalEmeraldDark
import com.example.ui.theme.RoyalEmeraldLight

fun buildingIcon(type: BuildingType): ImageVector = when (type) {
    BuildingType.TOWN_HALL -> Icons.Filled.Castle
    BuildingType.HOUSE -> Icons.Filled.Home
    BuildingType.GOLD_MINE -> Icons.Filled.MonetizationOn
    BuildingType.ELIXIR_COLLECTOR -> Icons.Filled.WaterDrop
    BuildingType.GOLD_STORAGE -> Icons.Filled.Inventory2
    BuildingType.ELIXIR_STORAGE -> Icons.Filled.AccountBalance
    BuildingType.ARCHER_TOWER -> Icons.Filled.Security
    BuildingType.CANNON -> Icons.Filled.MyLocation
    BuildingType.BARRACKS -> Icons.Filled.Shield
}

fun buildingAccentColor(type: BuildingType): Color = when (type) {
    BuildingType.TOWN_HALL -> MedjaiGoldBright
    BuildingType.HOUSE -> Color(0xFFE08B5A)
    BuildingType.GOLD_MINE, BuildingType.GOLD_STORAGE -> MedjaiGold
    BuildingType.ELIXIR_COLLECTOR, BuildingType.ELIXIR_STORAGE -> MedjaiElixir
    BuildingType.ARCHER_TOWER -> Color(0xFF56D364)
    BuildingType.CANNON -> Color(0xFFAAB4BE)
    BuildingType.BARRACKS -> Color(0xFFE05248)
}

@Composable
fun TopKingdomHud(
    resources: PlayerResources,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Town Hall Level Crest Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoyalEmeraldDark.copy(alpha = 0.90f),
                border = BorderStroke(1.5.dp, MedjaiGold),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Castle,
                        contentDescription = stringResource(R.string.label_town_hall),
                        tint = MedjaiGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "TH ${resources.townHallLevel}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = MedjaiGoldBright
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.People,
                                contentDescription = null,
                                tint = MedjaiParchment.copy(alpha = 0.78f),
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${resources.population}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MedjaiParchment.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Gold Gauge
            ResourceGauge(
                icon = Icons.Filled.MonetizationOn,
                contentDesc = stringResource(R.string.cd_gold_icon),
                current = resources.gold,
                max = resources.maxGold,
                barColor = MedjaiGold,
                barHighlight = MedjaiGoldBright,
                borderColor = MedjaiGoldDark,
                modifier = Modifier.weight(1f)
            )

            // Elixir Gauge
            ResourceGauge(
                icon = Icons.Filled.WaterDrop,
                contentDesc = stringResource(R.string.cd_elixir_icon),
                current = resources.elixir,
                max = resources.maxElixir,
                barColor = MedjaiElixirDark,
                barHighlight = MedjaiElixir,
                borderColor = MedjaiElixirDark,
                modifier = Modifier.weight(1f)
            )

            // Settings Button (48dp touch target)
            Surface(
                shape = CircleShape,
                color = RoyalEmeraldDark.copy(alpha = 0.90f),
                border = BorderStroke(1.2.dp, MedjaiStoneBorder),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings_button),
                        tint = MedjaiParchment,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Kingdom Identity Crest Banner (Always displays KINGDOM OF MEDJAI clearly)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = RoyalEmeraldDark.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MedjaiGold.copy(alpha = 0.55f))
            ) {
                Text(
                    text = stringResource(R.string.game_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = MedjaiGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = RoyalEmerald.copy(alpha = 0.80f),
                border = BorderStroke(0.8.dp, MedjaiSuccess.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MedjaiSuccess)
                    )
                    Text(
                        text = stringResource(R.string.label_offline_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MedjaiSuccess
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourceGauge(
    icon: ImageVector,
    contentDesc: String,
    current: Int,
    max: Int,
    barColor: Color,
    barHighlight: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val fraction = if (max > 0) (current.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = RoyalEmeraldDark.copy(alpha = 0.90f),
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDesc,
                    tint = barHighlight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = formatCompact(current),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MedjaiParchment,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "/${formatCompact(max)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MedjaiParchment.copy(alpha = 0.58f),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF0A1611))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(listOf(barColor, barHighlight))
                        )
                )
            }
        }
    }
}

@Composable
fun FloatingSideControls(
    showGrid: Boolean,
    pendingGold: Int,
    pendingElixir: Int,
    onToggleGrid: () -> Unit,
    onCenterCamera: () -> Unit,
    onCollectAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End
    ) {
        SideCircleButton(
            icon = Icons.Filled.CenterFocusStrong,
            contentDescription = stringResource(R.string.cd_center_camera),
            isActive = false,
            onClick = onCenterCamera,
            testTag = "center_camera_button"
        )
        SideCircleButton(
            icon = if (showGrid) Icons.Filled.GridOn else Icons.Outlined.GridOff,
            contentDescription = stringResource(R.string.cd_toggle_grid),
            isActive = showGrid,
            onClick = onToggleGrid,
            testTag = "toggle_grid_button"
        )
        AnimatedVisibility(visible = pendingGold > 0 || pendingElixir > 0) {
            Surface(
                onClick = onCollectAll,
                shape = RoundedCornerShape(14.dp),
                color = MedjaiGold,
                border = BorderStroke(1.5.dp, MedjaiGoldBright),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("collect_all_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = stringResource(R.string.cd_collect_all),
                        tint = MedjaiInkDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_collect),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                        color = MedjaiInkDark
                    )
                }
            }
        }
    }
}

@Composable
private fun SideCircleButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (isActive) RoyalEmeraldLight else RoyalEmeraldDark.copy(alpha = 0.88f),
        border = BorderStroke(
            1.4.dp,
            if (isActive) MedjaiGold else MedjaiStoneBorder
        ),
        shadowElevation = 5.dp
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) MedjaiGoldBright else MedjaiParchment,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun FloatingBuildFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp,
        modifier = modifier
            .testTag("open_shop_button")
            .border(2.dp, MedjaiGoldBright, RoundedCornerShape(18.dp))
            .background(
                brush = Brush.verticalGradient(listOf(MedjaiGoldBright, MedjaiGold, MedjaiGoldDark)),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Construction,
                contentDescription = stringResource(R.string.cd_build_button),
                tint = MedjaiInkDark,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stringResource(R.string.action_build),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                ),
                color = MedjaiInkDark
            )
        }
    }
}

@Composable
fun ToastBannerOverlay(
    banner: FloatingBanner?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        if (banner != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoyalEmeraldDark.copy(alpha = 0.94f),
                border = BorderStroke(
                    1.5.dp,
                    if (banner.isPositive) MedjaiGold else MedjaiCrimson
                ),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (banner.isPositive) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = if (banner.isPositive) MedjaiSuccess else MedjaiCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = banner.message,
                        style = MaterialTheme.typography.labelLarge,
                        color = MedjaiParchment
                    )
                }
            }
        }
    }
}

fun formatCompact(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
        value >= 10_000 -> String.format("%.1fk", value / 1_000f)
        else -> value.toString()
    }
}
