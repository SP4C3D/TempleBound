package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ArrowLeft
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityId
import com.example.model.Direction
import com.example.model.MapMode
import com.example.model.MapWorldData
import com.example.ui.theme.CardSurfaceLight
import com.example.ui.theme.DangerActionRed
import com.example.ui.theme.NoticeWarnBg
import com.example.ui.theme.NoticeWarnText
import com.example.ui.theme.PrimaryActionBlue

@Composable
fun ControlActivityPanel(
    mapMode: MapMode,
    currentLocation: String?,
    isTransitioning: Boolean,
    @StringRes feedbackNoticeRes: Int?,
    horizontalLayout: Boolean,
    dpadSize: Dp,
    onActivityClick: (ActivityId) -> Unit,
    onDirectionChanged: (Direction, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activities = MapWorldData.activitiesFor(mapMode, currentLocation)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CardSurfaceLight,
        shadowElevation = 4.dp
    ) {
        if (horizontalLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActivitiesSection(
                    currentLocation = currentLocation,
                    activities = activities,
                    isTransitioning = isTransitioning,
                    feedbackNoticeRes = feedbackNoticeRes,
                    onActivityClick = onActivityClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(dpadSize.coerceAtLeast(116.dp))
                )
                DPadController(
                    size = dpadSize,
                    enabled = !isTransitioning,
                    onDirectionChanged = onDirectionChanged
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ActivitiesSection(
                    currentLocation = currentLocation,
                    activities = activities,
                    isTransitioning = isTransitioning,
                    feedbackNoticeRes = feedbackNoticeRes,
                    onActivityClick = onActivityClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                DPadController(
                    size = dpadSize,
                    enabled = !isTransitioning,
                    onDirectionChanged = onDirectionChanged
                )
            }
        }
    }
}

@Composable
private fun ActivitiesSection(
    currentLocation: String?,
    activities: List<ActivityId>,
    isTransitioning: Boolean,
    @StringRes feedbackNoticeRes: Int?,
    onActivityClick: (ActivityId) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.available_activities),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (currentLocation != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("location_badge")
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = DangerActionRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = currentLocation,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (feedbackNoticeRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NoticeWarnBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(feedbackNoticeRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = NoticeWarnText
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (activities.isEmpty()) {
                Text(
                    text = stringResource(R.string.explore_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                activities.forEach { activity ->
                    Button(
                        onClick = { onActivityClick(activity) },
                        enabled = !isTransitioning,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activity.isExitAction) DangerActionRed else PrimaryActionBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("activity_${activity.name.lowercase()}")
                    ) {
                        Text(
                            text = stringResource(activity.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DPadController(
    size: Dp,
    enabled: Boolean,
    onDirectionChanged: (Direction, Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .testTag("dpad_controller"),
        contentAlignment = Alignment.Center
    ) {
        AssetImage(
            assetPath = "dpad.png",
            contentDescription = stringResource(R.string.cd_dpad_background),
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f),
            contentScale = ContentScale.Fit
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Row 1: Up
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(1f))
                DPadDirectionButton(
                    direction = Direction.UP,
                    icon = Icons.Default.ArrowDropUp,
                    contentDesc = stringResource(R.string.dpad_up),
                    enabled = enabled,
                    onDirectionChanged = onDirectionChanged,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("dpad_up")
                )
                Spacer(modifier = Modifier.weight(1f))
            }
            // Row 2: Left, Center, Right
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                DPadDirectionButton(
                    direction = Direction.LEFT,
                    icon = Icons.Default.ArrowLeft,
                    contentDesc = stringResource(R.string.dpad_left),
                    enabled = enabled,
                    onDirectionChanged = onDirectionChanged,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("dpad_left")
                )
                Spacer(modifier = Modifier.weight(1f))
                DPadDirectionButton(
                    direction = Direction.RIGHT,
                    icon = Icons.Default.ArrowRight,
                    contentDesc = stringResource(R.string.dpad_right),
                    enabled = enabled,
                    onDirectionChanged = onDirectionChanged,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("dpad_right")
                )
            }
            // Row 3: Down
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(1f))
                DPadDirectionButton(
                    direction = Direction.DOWN,
                    icon = Icons.Default.ArrowDropDown,
                    contentDesc = stringResource(R.string.dpad_down),
                    enabled = enabled,
                    onDirectionChanged = onDirectionChanged,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("dpad_down")
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DPadDirectionButton(
    direction: Direction,
    icon: ImageVector,
    contentDesc: String,
    enabled: Boolean,
    onDirectionChanged: (Direction, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val currentOnDirectionChanged by rememberUpdatedState(onDirectionChanged)
    val currentEnabled by rememberUpdatedState(enabled)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                role = Role.Button
                contentDescription = contentDesc
            }
            .pointerInput(direction) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    if (!currentEnabled) return@awaitEachGesture
                    pressed = true
                    currentOnDirectionChanged(direction, true)
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        pressed = false
                        currentOnDirectionChanged(direction, false)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF212529).copy(alpha = if (pressed) 0.7f else 1f),
            modifier = Modifier
                .fillMaxSize(0.85f)
                .scale(if (pressed) 0.88f else 1f)
        )
    }
}
