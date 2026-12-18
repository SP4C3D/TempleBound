package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Inventory
import com.example.model.PlayerStats
import com.example.ui.theme.CardSurfaceTranslucent
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EnergyCyan
import com.example.ui.theme.FoodGreen
import com.example.ui.theme.HygieneAmber
import com.example.ui.theme.MoodBlue
import java.util.Calendar

@Composable
fun StatusBarCard(
    username: String,
    money: Int,
    stats: PlayerStats,
    inventory: Inventory,
    startTimeMillis: Long,
    virtualTimeMillis: Long,
    compact: Boolean,
    useFourColumnBars: Boolean,
    onOpenBackpack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calendar = remember(virtualTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = virtualTimeMillis }
    }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val day = (((virtualTimeMillis - startTimeMillis) / (1000L * 60L * 1440L)).toInt() + 1)
        .coerceAtLeast(1)

    val greeting = when {
        hour < 12 -> stringResource(R.string.greeting_morning)
        hour < 18 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CardSurfaceTranslucent,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 6.dp else 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            if (compact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$greeting, $username!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.day_time_format, day, hour, minute),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onOpenBackpack,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("backpack_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backpack,
                            contentDescription = stringResource(R.string.backpack_title),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.items_count_format, inventory.totalCount),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = money.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("money_text")
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$greeting, $username!",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.day_time_format, day, hour, minute),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onOpenBackpack,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("backpack_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backpack,
                            contentDescription = stringResource(R.string.backpack_title),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.items_count_format, inventory.totalCount),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = money.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("money_text")
                        )
                    }
                }
            }

            if (useFourColumnBars) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatProgressBar(
                        icon = Icons.Default.Restaurant,
                        label = stringResource(R.string.stat_food),
                        value = stats.food,
                        barColor = FoodGreen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("food_bar")
                    )
                    StatProgressBar(
                        icon = Icons.Default.Bed,
                        label = stringResource(R.string.stat_energy),
                        value = stats.energy,
                        barColor = EnergyCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("energy_bar")
                    )
                    StatProgressBar(
                        icon = Icons.Default.Spa,
                        label = stringResource(R.string.stat_hygiene),
                        value = stats.hygiene,
                        barColor = HygieneAmber,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hygiene_bar")
                    )
                    StatProgressBar(
                        icon = Icons.Default.SentimentSatisfiedAlt,
                        label = stringResource(R.string.stat_mood),
                        value = stats.mood,
                        barColor = MoodBlue,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mood_bar")
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatProgressBar(
                            icon = Icons.Default.Restaurant,
                            label = stringResource(R.string.stat_food),
                            value = stats.food,
                            barColor = FoodGreen,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("food_bar")
                        )
                        StatProgressBar(
                            icon = Icons.Default.Bed,
                            label = stringResource(R.string.stat_energy),
                            value = stats.energy,
                            barColor = EnergyCyan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("energy_bar")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatProgressBar(
                            icon = Icons.Default.Spa,
                            label = stringResource(R.string.stat_hygiene),
                            value = stats.hygiene,
                            barColor = HygieneAmber,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hygiene_bar")
                        )
                        StatProgressBar(
                            icon = Icons.Default.SentimentSatisfiedAlt,
                            label = stringResource(R.string.stat_mood),
                            value = stats.mood,
                            barColor = MoodBlue,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mood_bar")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatProgressBar(
    icon: ImageVector,
    label: String,
    value: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        label = "stat_$label"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = barColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE9ECEF))
                .border(1.dp, Color(0xFFCED4DA), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(barColor)
            )
        }
    }
}
