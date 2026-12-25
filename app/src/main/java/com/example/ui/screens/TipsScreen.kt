package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.GermPurple
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SunnyGold

data class DentalTipItem(
    val id: String,
    val titleFa: String,
    val bodyFa: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun TipsScreen(
    onReadTipAloud: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tips = remember {
        listOf(
            DentalTipItem(
                id = "tip_two_minutes",
                titleFa = "دو دقیقه مسواک طلایی",
                bodyFa = "هر بار دو دقیقه مسواک بزن؛ هم دندان‌های بالا، هم پایین و هم زبان را فراموش نکن!",
                icon = Icons.Rounded.Timer,
                color = MintPrimary
            ),
            DentalTipItem(
                id = "tip_bedtime",
                titleFa = "مبارزه با میکروب‌های شب",
                bodyFa = "حتماً شب‌ها قبل از خواب مسواک بزن تا میکروب‌ها در خواب به دندان‌ها آسیب نزنند.",
                icon = Icons.Rounded.Bedtime,
                color = GermPurple
            ),
            DentalTipItem(
                id = "tip_pea_paste",
                titleFa = "خمیردندان به اندازه نخود",
                bodyFa = "برای مسواک زدن، یک تکه کوچک خمیردندان به اندازه یک نخود کافی است و نباید آن را قورت بدهیم.",
                icon = Icons.Rounded.CleaningServices,
                color = BerryPop
            ),
            DentalTipItem(
                id = "tip_water_apple",
                titleFa = "آب بنوش و میوه بخور",
                bodyFa = "بعد از خوردن شکلات یا آب‌میوه شیرین، یک لیوان آب بنوش و خوراکی‌های ترد مثل سیب و هویج بخور.",
                icon = Icons.Rounded.LocalDrink,
                color = AquaSecondary
            ),
            DentalTipItem(
                id = "tip_dentist_friend",
                titleFa = "دوستی با دندان‌پزشک مهربان",
                bodyFa = "هر شش ماه یک‌بار برای معاینه پیش دندان‌پزشک مهربان برو تا همیشه لبخندی درخشان داشته باشی.",
                icon = Icons.Rounded.Favorite,
                color = Color(0xFFFB8C00)
            )
        )
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dental_tips_hero)
    } else {
        null
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "باغ دانستنی‌های دندون شاد",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MintPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "روی هر کارت بزن تا راهنمای صوتی آن را برایت بخواند!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    AsyncImage(
                        model = R.drawable.img_dental_tips_hero,
                        contentDescription = stringResource(R.string.cd_tips_hero),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.large)
                    )
                }
            }

            items(tips, key = { it.id }) { tip ->
                Card(
                    onClick = { onReadTipAloud("${tip.titleFa}. ${tip.bodyFa}") },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, tip.color.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_card_${tip.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = tip.color.copy(alpha = 0.16f),
                            shape = CircleShape,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = tip.icon,
                                    contentDescription = tip.titleFa,
                                    tint = tip.color,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tip.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tip.bodyFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "خواندن نکته",
                            tint = tip.color,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
