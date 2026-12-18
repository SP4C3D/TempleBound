package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityId
import com.example.model.Direction
import com.example.model.GameUiState
import com.example.model.InventoryItemType
import com.example.model.MapMode
import com.example.ui.components.AssetImage
import com.example.ui.components.BackpackDialog
import com.example.ui.components.ControlActivityPanel
import com.example.ui.components.GameArenaView
import com.example.ui.components.GameOverOverlay
import com.example.ui.components.StatusBarCard
import com.example.ui.theme.ScrimDark

@Composable
fun GameScreen(
    state: GameUiState,
    onDirectionChanged: (Direction, Boolean) -> Unit,
    onActivityClick: (ActivityId) -> Unit,
    onOpenBackpack: () -> Unit,
    onCloseBackpack: () -> Unit,
    onUseItem: (InventoryItemType) -> Unit,
    onRetry: () -> Unit
) {
    // Handle Android system back button cleanly
    BackHandler(enabled = state.isBackpackOpen || state.mapMode != MapMode.WORLD) {
        when {
            state.isBackpackOpen -> onCloseBackpack()
            state.mapMode == MapMode.HOME -> onActivityClick(ActivityId.LEAVE_HOME)
            state.mapMode == MapMode.HALL -> onActivityClick(ActivityId.LEAVE_HALL)
            state.mapMode == MapMode.RIVER_POST -> onActivityClick(ActivityId.LEAVE_RIVER_POST)
            state.mapMode == MapMode.GATE -> onActivityClick(ActivityId.LEAVE_GATE)
            state.mapMode == MapMode.TEMPLE -> onActivityClick(ActivityId.LEAVE_TEMPLE)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                val dir = when (keyEvent.key) {
                    Key.W, Key.DirectionUp -> Direction.UP
                    Key.S, Key.DirectionDown -> Direction.DOWN
                    Key.A, Key.DirectionLeft -> Direction.LEFT
                    Key.D, Key.DirectionRight -> Direction.RIGHT
                    else -> null
                } ?: return@onPreviewKeyEvent false

                when (keyEvent.type) {
                    KeyEventType.KeyDown -> {
                        onDirectionChanged(dir, true)
                        true
                    }
                    KeyEventType.KeyUp -> {
                        onDirectionChanged(dir, false)
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Animated world background
        AssetImage(
            assetPath = "Background2.gif",
            contentDescription = stringResource(R.string.cd_world_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(8.dp)
        ) {
            val availableWidth = maxWidth
            val availableHeight = maxHeight
            val isSideBySide = availableWidth > availableHeight
            val isCompactHeight = availableHeight < 520.dp

            if (isSideBySide) {
                val dpadSize = (availableHeight * 0.38f).coerceIn(116.dp, 185.dp)
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBarCard(
                            username = state.username,
                            money = state.money,
                            stats = state.stats,
                            inventory = state.inventory,
                            startTimeMillis = state.startTimeMillis,
                            virtualTimeMillis = state.virtualTimeMillis,
                            compact = isCompactHeight,
                            useFourColumnBars = availableWidth >= 600.dp,
                            onOpenBackpack = onOpenBackpack
                        )
                        GameArenaView(
                            mapMode = state.mapMode,
                            characterSpriteAsset = state.characterSpriteAsset,
                            charXRatio = state.charXRatio,
                            charYRatio = state.charYRatio,
                            crates = state.crates,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    ControlActivityPanel(
                        mapMode = state.mapMode,
                        currentLocation = state.currentLocation,
                        isTransitioning = state.isTransitioning,
                        feedbackNoticeRes = state.controlNoticeRes,
                        horizontalLayout = false,
                        dpadSize = dpadSize,
                        onActivityClick = onActivityClick,
                        onDirectionChanged = onDirectionChanged,
                        modifier = Modifier
                            .weight(0.32f)
                            .fillMaxHeight()
                    )
                }
            } else {
                val dpadSize = minOf(availableWidth * 0.34f, availableHeight * 0.21f).coerceIn(114.dp, 164.dp)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBarCard(
                        username = state.username,
                        money = state.money,
                        stats = state.stats,
                        inventory = state.inventory,
                        startTimeMillis = state.startTimeMillis,
                        virtualTimeMillis = state.virtualTimeMillis,
                        compact = true,
                        useFourColumnBars = availableWidth >= 600.dp,
                        onOpenBackpack = onOpenBackpack
                    )
                    GameArenaView(
                        mapMode = state.mapMode,
                        characterSpriteAsset = state.characterSpriteAsset,
                        charXRatio = state.charXRatio,
                        charYRatio = state.charYRatio,
                        crates = state.crates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    ControlActivityPanel(
                        mapMode = state.mapMode,
                        currentLocation = state.currentLocation,
                        isTransitioning = state.isTransitioning,
                        feedbackNoticeRes = state.controlNoticeRes,
                        horizontalLayout = true,
                        dpadSize = dpadSize,
                        onActivityClick = onActivityClick,
                        onDirectionChanged = onDirectionChanged,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (state.isBackpackOpen && !state.gameOver) {
            BackpackDialog(
                inventory = state.inventory,
                noticeRes = state.backpackNoticeRes,
                onUseItem = onUseItem,
                onDismiss = onCloseBackpack
            )
        }

        if (state.isTransitioning && state.transitionGifAsset != null) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScrimDark)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {}
                    )
                    .testTag("transition_overlay"),
                contentAlignment = Alignment.Center
            ) {
                AssetImage(
                    assetPath = state.transitionGifAsset,
                    contentDescription = stringResource(R.string.cd_activity_transition),
                    modifier = Modifier.fillMaxSize(0.78f),
                    contentScale = ContentScale.Fit,
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                )
            }
        }

        if (state.gameOver) {
            GameOverOverlay(
                money = state.money,
                playTimeSeconds = state.playTimeSeconds,
                finalScore = state.finalScore,
                onRetry = onRetry
            )
        }
    }
}
