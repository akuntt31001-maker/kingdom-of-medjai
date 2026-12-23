package com.example.medjai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.medjai.core.GameSettings
import com.example.ui.theme.MedjaiCrimson
import com.example.ui.theme.MedjaiElixir
import com.example.ui.theme.MedjaiGold
import com.example.ui.theme.MedjaiGoldBright
import com.example.ui.theme.MedjaiGoldDark
import com.example.ui.theme.MedjaiInkDark
import com.example.ui.theme.MedjaiMutedText
import com.example.ui.theme.MedjaiParchment
import com.example.ui.theme.MedjaiStoneBorder
import com.example.ui.theme.MedjaiSuccess
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalEmeraldDark
import com.example.ui.theme.RoyalEmeraldLight

@Composable
fun KingdomTitleOverlay(
    visible: Boolean,
    onEnterKingdom: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut() + scaleOut(targetScale = 1.04f),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RoyalEmeraldDark.copy(alpha = 0.72f),
                            RoyalEmeraldDark.copy(alpha = 0.35f),
                            RoyalEmeraldDark.copy(alpha = 0.85f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(2.5.dp, MedjaiGold, RoundedCornerShape(28.dp))
                        .background(Color(0xFF12211B)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_medjai_crest_1798056398386),
                        contentDescription = stringResource(R.string.cd_medjai_crest),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = stringResource(R.string.game_title),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 32.sp,
                        letterSpacing = 2.6.sp
                    ),
                    color = MedjaiGoldBright,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MedjaiParchment.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalEmeraldDark.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, MedjaiElixir.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "100% OFFLINE • 3D ISOMETRIK • SIMPAN LOKAL",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MedjaiElixir,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    onClick = onEnterKingdom,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .testTag("enter_kingdom_button")
                        .border(2.dp, MedjaiGoldBright, RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(listOf(MedjaiGoldBright, MedjaiGold, MedjaiGoldDark)),
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MedjaiInkDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_play),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 16.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = MedjaiInkDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KingdomSettingsDialog(
    isOpen: Boolean,
    settings: GameSettings,
    onToggleGrid: () -> Unit,
    onToggleShadows: () -> Unit,
    onToggleSound: () -> Unit,
    onResetVillage: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.60f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isOpen,
                enter = scaleIn(initialScale = 0.92f) + fadeIn(),
                exit = scaleOut(targetScale = 0.92f) + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RoyalEmeraldDark,
                    border = BorderStroke(1.6.dp, MedjaiGold),
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .clickable(enabled = false, onClick = {})
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_settings),
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp),
                                color = MedjaiGoldBright
                            )
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_button")) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close), tint = MedjaiParchment)
                            }
                        }

                        SettingToggleRow(
                            label = stringResource(R.string.label_show_grid),
                            checked = settings.alwaysShowGrid,
                            onCheckedChange = { onToggleGrid() }
                        )
                        SettingToggleRow(
                            label = stringResource(R.string.label_show_shadows),
                            checked = settings.showShadows,
                            onCheckedChange = { onToggleShadows() }
                        )
                        SettingToggleRow(
                            label = stringResource(R.string.label_sound_fx),
                            checked = settings.soundEnabled,
                            onCheckedChange = { onToggleSound() }
                        )

                        HorizontalDivider(color = MedjaiStoneBorder.copy(alpha = 0.4f))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                tint = MedjaiSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_saved),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MedjaiSuccess
                            )
                        }

                        OutlinedButton(
                            onClick = onResetVillage,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, MedjaiCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("reset_village_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = MedjaiCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_reset_village),
                                style = MaterialTheme.typography.labelLarge,
                                color = MedjaiCrimson
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedjaiGold,
                                contentColor = MedjaiInkDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(RoyalEmerald)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MedjaiParchment
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MedjaiInkDark,
                checkedTrackColor = MedjaiGold,
                uncheckedThumbColor = MedjaiMutedText,
                uncheckedTrackColor = RoyalEmeraldLight
            )
        )
    }
}
