package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CrateDrop
import com.example.model.MapMode
import com.example.model.MapWorldData

@Composable
fun GameArenaView(
    mapMode: MapMode,
    characterSpriteAsset: String,
    charXRatio: Float,
    charYRatio: Float,
    crates: List<CrateDrop>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val ratio = MapWorldData.ARENA_ASPECT_RATIO
        val arenaWidth = minOf(maxWidth, maxHeight * ratio)
        val arenaHeight = minOf(maxHeight, maxWidth / ratio)

        Box(
            modifier = Modifier
                .size(width = arenaWidth, height = arenaHeight)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFDEE2E6), RoundedCornerShape(8.dp))
                .testTag("game_arena")
        ) {
            AssetImage(
                assetPath = mapMode.backgroundAsset,
                contentDescription = stringResource(R.string.cd_map_background),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                filterQuality = FilterQuality.High
            )

            crates.forEach { crate ->
                val crateSize = arenaWidth * 0.03f
                AssetImage(
                    assetPath = crate.item.imageAsset,
                    contentDescription = stringResource(crate.item.labelRes),
                    modifier = Modifier
                        .offset(
                            x = arenaWidth * crate.leftRatio,
                            y = arenaHeight * crate.topRatio
                        )
                        .size(crateSize),
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High
                )
            }

            AssetImage(
                assetPath = characterSpriteAsset,
                contentDescription = stringResource(R.string.cd_character_sprite),
                modifier = Modifier
                    .offset(
                        x = arenaWidth * charXRatio,
                        y = arenaHeight * charYRatio
                    )
                    .width(arenaWidth * MapWorldData.CHAR_WIDTH_RATIO)
                    .wrapContentHeight()
                    .testTag("character_sprite"),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None
            )
        }
    }
}
