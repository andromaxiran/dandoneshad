package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StageProgressEntity
import com.example.data.repository.DentalCatalog
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.GermPurple
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.viewmodel.MainUiState

@Composable
fun StageMapScreen(
    uiState: MainUiState,
    onPlayStage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stageIcons = listOf(
        Icons.Rounded.BugReport,
        Icons.Rounded.CleaningServices,
        Icons.Rounded.LinearScale,
        Icons.Rounded.WaterDrop
    )
    val stageColors = listOf(GermPurple, MintPrimary, BerryPop, AquaSecondary)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE3FBF7), MaterialTheme.colorScheme.background)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "نقشه ماجراجویی دندون شاد",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MintPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "هر مرحله را کامل کن تا مرحله بعدی باز شود!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            itemsIndexed(DentalCatalog.stages, key = { _, item -> item.stageId }) { idx, meta ->
                val progress: StageProgressEntity? = uiState.stages.firstOrNull { it.stageId == meta.stageId }
                val isUnlocked = progress?.isUnlocked ?: (meta.stageId == 1)
                val stars = progress?.starsEarned ?: 0
                val accent = stageColors[idx % stageColors.size]
                val icon = stageIcons[idx % stageIcons.size]

                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) Color.White else Color(0xFFF1F6F5)
                    ),
                    border = BorderStroke(
                        width = if (isUnlocked) 2.dp else 1.dp,
                        color = if (isUnlocked) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 4.dp else 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stage_card_${meta.stageId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isUnlocked) accent.copy(alpha = 0.16f) else Color(0xFFE2ECEA),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isUnlocked) icon else Icons.Rounded.Lock,
                                    contentDescription = if (isUnlocked) meta.titleFa else stringResource(R.string.cd_lock_icon),
                                    tint = if (isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = MintContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "مرحله ${meta.stageId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnMintContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = meta.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = meta.subtitleFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(3) { s ->
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = stringResource(R.string.cd_star_icon),
                                            tint = if (s < stars) SunnyGold else Color(0xFFDDE6E4),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onPlayStage(meta.stageId) },
                                    enabled = isUnlocked,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("play_stage_${meta.stageId}_button")
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isUnlocked) "بازی کن!" else "قفل")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
