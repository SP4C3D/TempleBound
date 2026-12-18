package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlayableCharacter
import com.example.ui.components.AssetImage
import com.example.ui.theme.PrimaryActionBlue
import com.example.ui.theme.StartTitleBlue
import kotlinx.coroutines.delay

@Composable
fun StartScreen(
    onStart: (String, PlayableCharacter) -> Unit
) {
    val characters = PlayableCharacter.entries
    var selectedIndex by remember { mutableIntStateOf(0) }
    var bgIndex by remember { mutableIntStateOf(0) }
    var isTransitioning by remember { mutableStateOf(false) }
    var pendingStep by remember { mutableIntStateOf(0) }
    var playerName by remember { mutableStateOf("") }

    LaunchedEffect(isTransitioning) {
        if (isTransitioning) {
            delay(300L)
            val next = (selectedIndex + pendingStep + characters.size) % characters.size
            selectedIndex = next
            bgIndex = next
            isTransitioning = false
        }
    }

    val charAlpha by animateFloatAsState(
        targetValue = if (isTransitioning) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "charAlpha"
    )
    val dimAlpha by animateFloatAsState(
        targetValue = if (isTransitioning) 0.35f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "bgDim"
    )

    val selectedCharacter = characters[selectedIndex]
    val defaultName = stringResource(R.string.default_player_name)

    val triggerChange = { step: Int ->
        if (!isTransitioning) {
            pendingStep = step
            isTransitioning = true
        }
    }

    val submitChoice = {
        if (!isTransitioning) {
            onStart(playerName.trim().ifEmpty { defaultName }, selectedCharacter)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = characters[bgIndex].bgAsset,
            animationSpec = tween(durationMillis = 300),
            label = "startBgCrossfade"
        ) { bgAsset ->
            AssetImage(
                assetPath = bgAsset,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            val isCompactHeight = maxHeight < 500.dp

            if (isLandscape) {
                val logoSize = if (isCompactHeight) 64.dp else 96.dp
                val charSize = if (isCompactHeight) 148.dp else 200.dp
                val titleSize = if (isCompactHeight) 22.sp else 28.sp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Left: Character carousel
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = { triggerChange(-1) },
                            enabled = !isTransitioning,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.Black.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .size(width = 56.dp, height = 48.dp)
                                .testTag("prev_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.start_prev_character)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(charSize)
                                .alpha(charAlpha),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetImage(
                                assetPath = selectedCharacter.portraitAsset,
                                contentDescription = selectedCharacter.displayName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = { triggerChange(1) },
                            enabled = !isTransitioning,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.Black.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .size(width = 56.dp, height = 48.dp)
                                .testTag("next_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.start_next_character)
                            )
                        }
                    }

                    // Right: Title, Logo, Name field, Choose button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.start_title),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = titleSize),
                            color = StartTitleBlue,
                            textAlign = TextAlign.Center
                        )

                        AssetImage(
                            assetPath = "Logo.png",
                            contentDescription = stringResource(R.string.cd_app_logo),
                            modifier = Modifier.size(logoSize),
                            contentScale = ContentScale.Fit
                        )

                        OutlinedTextField(
                            value = playerName,
                            onValueChange = { playerName = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.start_name_placeholder),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.94f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.90f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = PrimaryActionBlue,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.7f)
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitChoice() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 340.dp)
                                .testTag("username_input")
                        )

                        Button(
                            onClick = submitChoice,
                            enabled = !isTransitioning,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryActionBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .widthIn(min = 180.dp, max = 260.dp)
                                .fillMaxWidth(0.75f)
                                .height(48.dp)
                                .testTag("choose_character_button")
                        ) {
                            Text(
                                text = stringResource(R.string.start_choose_button),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                val logoSize = if (isCompactHeight) 64.dp else 112.dp
                val charSize = if (isCompactHeight) 110.dp else 180.dp
                val titleSize = if (isCompactHeight) 22.sp else 30.sp
                val verticalGap = if (isCompactHeight) 8.dp else 16.dp

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.start_title),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = titleSize),
                        color = StartTitleBlue,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(verticalGap))

                    AssetImage(
                        assetPath = "Logo.png",
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier.size(logoSize),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(verticalGap))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { triggerChange(-1) },
                            enabled = !isTransitioning,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.Black.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .size(width = 56.dp, height = 48.dp)
                                .testTag("prev_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.start_prev_character)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(charSize)
                                .alpha(charAlpha),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetImage(
                                assetPath = selectedCharacter.portraitAsset,
                                contentDescription = selectedCharacter.displayName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = { triggerChange(1) },
                            enabled = !isTransitioning,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.Black.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .size(width = 56.dp, height = 48.dp)
                                .testTag("next_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.start_next_character)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(verticalGap))

                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { playerName = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.start_name_placeholder),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.94f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.90f),
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = PrimaryActionBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.7f)
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitChoice() }),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .widthIn(max = 350.dp)
                            .testTag("username_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = submitChoice,
                        enabled = !isTransitioning,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryActionBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .widthIn(min = 180.dp, max = 250.dp)
                            .fillMaxWidth(0.65f)
                            .height(48.dp)
                            .testTag("choose_character_button")
                    ) {
                        Text(
                            text = stringResource(R.string.start_choose_button),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
