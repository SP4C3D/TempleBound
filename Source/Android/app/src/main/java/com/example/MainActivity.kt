package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.StartScreen
import com.example.ui.theme.TempleBoundTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TempleBoundTheme {
                val gameViewModel: GameViewModel = viewModel()
                val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

                if (!uiState.started) {
                    StartScreen(
                        onStart = { name, character ->
                            gameViewModel.startGame(name, character)
                        }
                    )
                } else {
                    GameScreen(
                        state = uiState,
                        onDirectionChanged = { dir, active ->
                            gameViewModel.setDirectionActive(dir, active)
                        },
                        onActivityClick = { activityId ->
                            gameViewModel.triggerActivity(activityId)
                        },
                        onOpenBackpack = {
                            gameViewModel.setBackpackOpen(true)
                        },
                        onCloseBackpack = {
                            gameViewModel.setBackpackOpen(false)
                        },
                        onUseItem = { item ->
                            gameViewModel.useBackpackItem(item)
                        },
                        onRetry = {
                            gameViewModel.retry()
                        }
                    )
                }
            }
        }
    }
}
