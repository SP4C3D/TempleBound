package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DangerActionRed
import com.example.ui.theme.ScrimDark
import com.example.ui.theme.StatLabelGray
import com.example.ui.theme.StatsBorderDark
import com.example.ui.theme.StatsCardDark
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GameOverOverlay(
    money: Int,
    playTimeSeconds: Int,
    finalScore: Int,
    onRetry: () -> Unit
) {
    val numberFormatter = NumberFormat.getIntegerInstance(Locale.US)
    val mins = playTimeSeconds / 60
    val secs = playTimeSeconds % 60
    val formattedTime = String.format(Locale.US, "%02d:%02d", mins, secs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
            .testTag("gameover_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AssetImage(
                assetPath = "gameover.png",
                contentDescription = stringResource(R.string.gameover_title),
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .widthIn(max = 360.dp)
                    .height(140.dp),
                contentScale = ContentScale.Fit
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = StatsCardDark,
                border = BorderStroke(1.dp, StatsBorderDark)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.gameover_statistics),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    StatRow(
                        label = stringResource(R.string.gameover_money_collected),
                        value = "$${numberFormatter.format(money)}"
                    )
                    HorizontalDivider(color = StatsBorderDark)
                    StatRow(
                        label = stringResource(R.string.gameover_time_survived),
                        value = formattedTime
                    )
                    HorizontalDivider(color = StatsBorderDark)
                    StatRow(
                        label = stringResource(R.string.gameover_final_score),
                        value = numberFormatter.format(finalScore),
                        boldValue = true
                    )
                }
            }

            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerActionRed,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .widthIn(min = 180.dp)
                    .height(52.dp)
                    .testTag("retry_button")
            ) {
                Text(
                    text = stringResource(R.string.gameover_retry),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = StatLabelGray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium
        )
    }
}
