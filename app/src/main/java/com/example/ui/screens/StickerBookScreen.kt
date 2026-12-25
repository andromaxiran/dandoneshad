package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StickerEntity
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.GermPurple
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.viewmodel.MainUiState

@Composable
fun StickerBookScreen(
    uiState: MainUiState,
    onStickerTap: (StickerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sticker_album_banner)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF8E1), MaterialTheme.colorScheme.background)
                )
            )
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "دفترچه برچسب‌ها و مدال‌ها",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MintPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    AsyncImage(
                        model = R.drawable.img_sticker_album_banner,
                        contentDescription = stringResource(R.string.cd_sticker_chest),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.large)
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = SunnyGoldLight,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "برچسب‌های بازشده: ${uiState.unlockedStickersCount} از ${uiState.stickers.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF8C4A00),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            items(uiState.stickers, key = { it.stickerId }) { sticker ->
                StickerBadgeCard(
                    sticker = sticker,
                    onClick = { onStickerTap(sticker) }
                )
            }
        }
    }
}

@Composable
private fun StickerBadgeCard(
    sticker: StickerEntity,
    onClick: () -> Unit
) {
    val badgeColor = when (sticker.badgeType) {
        "SPARKLE" -> SunnyGold
        "SHIELD" -> GermPurple
        "BRUSH" -> MintPrimary
        "FLOSS" -> BerryPop
        "CROWN" -> Color(0xFFFF9800)
        "SUN" -> Color(0xFFFB8C00)
        "MOON" -> AquaSecondary
        else -> Color(0xFF00ACC1)
    }

    val badgeIcon = when (sticker.badgeType) {
        "SPARKLE" -> Icons.Rounded.AutoAwesome
        "SHIELD" -> Icons.Rounded.Shield
        "BRUSH" -> Icons.Rounded.CleaningServices
        "FLOSS" -> Icons.Rounded.LinearScale
        "CROWN" -> Icons.Rounded.EmojiEvents
        "SUN" -> Icons.Rounded.WbSunny
        "MOON" -> Icons.Rounded.NightsStay
        else -> Icons.Rounded.Diamond
    }

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (sticker.isUnlocked) Color.White else Color(0xFFF0F5F4)
        ),
        border = BorderStroke(
            width = if (sticker.isUnlocked) 2.dp else 1.dp,
            color = if (sticker.isUnlocked) badgeColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sticker_card_${sticker.stickerId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = if (sticker.isUnlocked) badgeColor.copy(alpha = 0.16f) else Color(0xFFE0E8E6),
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (sticker.isUnlocked) badgeIcon else Icons.Rounded.Lock,
                        contentDescription = sticker.titleFa,
                        tint = if (sticker.isUnlocked) badgeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = sticker.titleFa,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = if (sticker.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = sticker.descriptionFa,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (sticker.isUnlocked) {
                Spacer(Modifier.height(8.dp))
                Surface(color = MintContainer, shape = CircleShape) {
                    Text(
                        text = "دریافت شد!",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnMintContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
