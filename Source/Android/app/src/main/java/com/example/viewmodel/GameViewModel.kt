package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.ActivityId
import com.example.model.CrateDrop
import com.example.model.Direction
import com.example.model.GameUiState
import com.example.model.Inventory
import com.example.model.InventoryItemType
import com.example.model.MapMode
import com.example.model.MapWorldData
import com.example.model.NormalizedRect
import com.example.model.PlayableCharacter
import com.example.model.PlayerStats
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val activeDirections = mutableSetOf<Direction>()
    private var gameTickJob: Job? = null
    private var movementJob: Job? = null
    private var crateJob: Job? = null
    private var transitionJob: Job? = null
    private var backpackNoticeJob: Job? = null
    private var controlNoticeJob: Job? = null
    private var nextCrateId = 1L

    fun startGame(playerName: String, character: PlayableCharacter) {
        val cleanName = playerName.trim().ifEmpty { "Traveler" }
        val now = System.currentTimeMillis()
        activeDirections.clear()
        _uiState.value = GameUiState(
            started = true,
            username = cleanName,
            character = character,
            startTimeMillis = now,
            virtualTimeMillis = now
        )
        startGameLoops()
    }

    fun retry() {
        stopGameLoops()
        transitionJob?.cancel()
        activeDirections.clear()
        val now = System.currentTimeMillis()
        _uiState.value = GameUiState(
            started = false,
            startTimeMillis = now,
            virtualTimeMillis = now
        )
    }

    fun setDirectionActive(direction: Direction, active: Boolean) {
        val state = _uiState.value
        if (!state.started || state.gameOver || state.isTransitioning) {
            activeDirections.clear()
            _uiState.update { it.copy(isMoving = false) }
            return
        }
        if (active) {
            activeDirections.add(direction)
        } else {
            activeDirections.remove(direction)
        }
        _uiState.update { current ->
            val nextDir = if (active) direction else current.direction
            current.copy(
                direction = nextDir,
                isMoving = activeDirections.isNotEmpty()
            )
        }
    }

    fun clearAllDirections() {
        activeDirections.clear()
        _uiState.update { it.copy(isMoving = false) }
    }

    fun setBackpackOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isBackpackOpen = open,
                backpackNoticeRes = if (open) it.backpackNoticeRes else null
            )
        }
    }

    fun useBackpackItem(itemType: InventoryItemType) {
        val current = _uiState.value
        if (current.inventory.countOf(itemType) <= 0) return

        if (itemType == InventoryItemType.FISH) {
            showBackpackNotice(R.string.notice_fish_sell_hint)
            return
        }

        val (updatedStats, noticeRes) = when (itemType) {
            InventoryItemType.APPLE -> current.stats.adjust(foodDelta = 10f) to R.string.notice_used_apple
            InventoryItemType.MUSIC -> current.stats.adjust(moodDelta = 15f) to R.string.notice_used_music
            InventoryItemType.DRINK -> current.stats.adjust(energyDelta = 20f) to R.string.notice_used_drink
            InventoryItemType.FISH -> return
        }

        _uiState.update {
            it.copy(
                stats = updatedStats,
                inventory = it.inventory.add(itemType, -1),
                gameOver = updatedStats.isDepleted
            )
        }
        showBackpackNotice(noticeRes)
    }

    fun triggerActivity(activityId: ActivityId) {
        val current = _uiState.value
        if (!current.started || current.gameOver || current.isTransitioning) return

        when (activityId) {
            ActivityId.ENTER_HOME -> switchMap(MapMode.HOME)
            ActivityId.ENTER_TEMPLE -> switchMap(MapMode.TEMPLE)
            ActivityId.ENTER_RIVER_POST -> switchMap(MapMode.RIVER_POST)
            ActivityId.ENTER_GATE -> switchMap(MapMode.GATE)
            ActivityId.ENTER_HALL -> switchMap(MapMode.HALL)
            ActivityId.LEAVE_HOME,
            ActivityId.LEAVE_HALL,
            ActivityId.LEAVE_RIVER_POST,
            ActivityId.LEAVE_GATE,
            ActivityId.LEAVE_TEMPLE -> switchMap(MapMode.WORLD)

            ActivityId.SLEEP -> runTransition("tidur.gif") {
                adjustStatsAndCheck(energyDelta = 50f, moodDelta = 10f, hygieneDelta = -10f)
            }
            ActivityId.ADMIRE_SWORD -> runTransition("Sword.gif") {
                adjustStatsAndCheck(moodDelta = 5f)
            }
            ActivityId.SWEEP_PILLAR -> runTransition("Sweep.gif") {
                adjustStatsAndCheck(hygieneDelta = -5f, energyDelta = -5f, moodDelta = 10f, moneyDelta = 100)
            }
            ActivityId.SIT_BENCH -> runTransition("Chair.gif") {
                adjustStatsAndCheck(moodDelta = 5f, energyDelta = 10f, hygieneDelta = -5f)
            }
            ActivityId.DUST_DRAWER, ActivityId.CLEAN_TABLE -> runTransition("Sweep.gif") {
                adjustStatsAndCheck(moodDelta = -5f, energyDelta = -20f, hygieneDelta = -10f, moneyDelta = 200)
            }
            ActivityId.PRAY -> runTransition("pray.gif") {
                adjustStatsAndCheck(moodDelta = 20f, energyDelta = -5f)
            }
            ActivityId.COOK_EAT -> runTransition("cook.gif") {
                adjustStatsAndCheck(foodDelta = 20f, energyDelta = -10f, hygieneDelta = -5f)
            }
            ActivityId.TAKE_NAP -> runTransition("tidur.gif") {
                adjustStatsAndCheck(moodDelta = 10f, energyDelta = 10f)
            }
            ActivityId.FISH -> runTransition("pancing.gif") {
                _uiState.update { it.copy(inventory = it.inventory.add(InventoryItemType.FISH, 1)) }
            }
            ActivityId.BUY_ITEMS -> {
                if (current.money >= 500) {
                    runTransition("trade.gif") {
                        _uiState.update {
                            it.copy(
                                money = it.money - 500,
                                inventory = it.inventory
                                    .add(InventoryItemType.DRINK, 1)
                                    .add(InventoryItemType.APPLE, 1)
                            )
                        }
                    }
                } else {
                    showControlNotice(R.string.notice_not_enough_money)
                }
            }
            ActivityId.SELL_FISH -> {
                if (current.inventory.fish > 0) {
                    runTransition("trade.gif") {
                        _uiState.update {
                            it.copy(
                                inventory = it.inventory.add(InventoryItemType.FISH, -1),
                                money = it.money + 100
                            )
                        }
                    }
                } else {
                    showControlNotice(R.string.notice_no_fish_to_sell)
                }
            }
            ActivityId.READ -> runTransition("Read.gif") {
                adjustStatsAndCheck(moodDelta = 10f, energyDelta = -5f)
            }
            ActivityId.QUICK_RINSE -> runTransition("shower.gif") {
                adjustStatsAndCheck(hygieneDelta = 20f, energyDelta = -5f, moodDelta = 5f)
            }
        }
    }

    private fun switchMap(targetMode: MapMode) {
        activeDirections.clear()
        val previousMode = _uiState.value.mapMode
        val (spawnX, spawnY) = if (targetMode == MapMode.WORLD) {
            MapWorldData.worldSpawnFromSubMap(previousMode)
        } else {
            MapWorldData.initialSpawnFor(targetMode)
        }

        val spawnRect = NormalizedRect(
            left = spawnX,
            top = spawnY,
            right = spawnX + MapWorldData.CHAR_WIDTH_RATIO,
            bottom = spawnY + MapWorldData.CHAR_HEIGHT_RATIO
        )
        val initialLocation = MapWorldData.zonesFor(targetMode)
            .lastOrNull { it.rect.overlaps(spawnRect) }
            ?.locationName

        _uiState.update {
            it.copy(
                mapMode = targetMode,
                charXRatio = spawnX,
                charYRatio = spawnY,
                isMoving = false,
                currentLocation = initialLocation,
                crates = if (targetMode == MapMode.WORLD) it.crates else emptyList(),
                controlNoticeRes = null
            )
        }
    }

    private fun runTransition(gifAsset: String, onComplete: () -> Unit) {
        activeDirections.clear()
        _uiState.update {
            it.copy(
                isTransitioning = true,
                transitionGifAsset = gifAsset,
                isMoving = false
            )
        }
        transitionJob?.cancel()
        transitionJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update {
                it.copy(
                    isTransitioning = false,
                    transitionGifAsset = null
                )
            }
            onComplete()
        }
    }

    private fun adjustStatsAndCheck(
        foodDelta: Float = 0f,
        energyDelta: Float = 0f,
        hygieneDelta: Float = 0f,
        moodDelta: Float = 0f,
        moneyDelta: Int = 0
    ) {
        _uiState.update { current ->
            val updated = current.stats.adjust(
                foodDelta = foodDelta,
                energyDelta = energyDelta,
                hygieneDelta = hygieneDelta,
                moodDelta = moodDelta
            )
            current.copy(
                stats = updated,
                money = current.money + moneyDelta,
                gameOver = updated.isDepleted
            )
        }
    }

    private fun startGameLoops() {
        stopGameLoops()

        // 1-second timer: play time, virtual clock (+1 min/sec), and stat decay
        gameTickJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { current ->
                    if (!current.started || current.gameOver) return@update current
                    val nextPlayTime = current.playTimeSeconds + 1
                    if (current.isTransitioning) {
                        return@update current.copy(playTimeSeconds = nextPlayTime)
                    }
                    val nextStats = current.stats.adjust(
                        foodDelta = -0.5f,
                        energyDelta = -0.3f,
                        hygieneDelta = -0.15f,
                        moodDelta = -0.2f
                    )
                    current.copy(
                        playTimeSeconds = nextPlayTime,
                        virtualTimeMillis = current.virtualTimeMillis + 60_000L,
                        stats = nextStats,
                        gameOver = nextStats.isDepleted
                    )
                }
            }
        }

        // 10-second crate dropper in WORLD map
        crateJob = viewModelScope.launch {
            val dropPool = listOf(
                InventoryItemType.APPLE,
                InventoryItemType.MUSIC,
                InventoryItemType.DRINK
            )
            while (isActive) {
                delay(10_000L)
                _uiState.update { current ->
                    if (!current.started || current.gameOver || current.mapMode != MapMode.WORLD) {
                        return@update current
                    }
                    val item = dropPool[Random.nextInt(dropPool.size)]
                    val left = Random.nextFloat() * 0.90f + 0.05f
                    val top = Random.nextFloat() * 0.80f + 0.05f
                    val newCrate = CrateDrop(
                        id = nextCrateId++,
                        item = item,
                        leftRatio = left,
                        topRatio = top
                    )
                    current.copy(crates = current.crates + newCrate)
                }
            }
        }

        // 60fps movement, crate collection, and location zone detection
        movementJob = viewModelScope.launch {
            var lastTickNs = System.nanoTime()
            while (isActive) {
                delay(16L)
                val nowNs = System.nanoTime()
                val dtSeconds = ((nowNs - lastTickNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastTickNs = nowNs

                val current = _uiState.value
                if (!current.started || current.gameOver || current.isTransitioning) continue
                if (activeDirections.isEmpty()) continue

                // Faster traversal across maps while keeping hotspot stopping comfortable
                val speedX = 0.15f * dtSeconds
                val speedY = 0.15f * MapWorldData.ARENA_ASPECT_RATIO * dtSeconds

                var dx = 0f
                var dy = 0f
                var nextDir = current.direction

                if (Direction.UP in activeDirections && Direction.DOWN !in activeDirections) {
                    dy -= speedY
                    nextDir = Direction.UP
                } else if (Direction.DOWN in activeDirections && Direction.UP !in activeDirections) {
                    dy += speedY
                    nextDir = Direction.DOWN
                }

                if (Direction.LEFT in activeDirections && Direction.RIGHT !in activeDirections) {
                    dx -= speedX
                    nextDir = Direction.LEFT
                } else if (Direction.RIGHT in activeDirections && Direction.LEFT !in activeDirections) {
                    dx += speedX
                    nextDir = Direction.RIGHT
                }

                val newX = (current.charXRatio + dx).coerceIn(0f, 1f - MapWorldData.CHAR_WIDTH_RATIO)
                val newY = (current.charYRatio + dy).coerceIn(0f, 1f - MapWorldData.CHAR_HEIGHT_RATIO)
                val charRect = NormalizedRect(
                    left = newX,
                    top = newY,
                    right = newX + MapWorldData.CHAR_WIDTH_RATIO,
                    bottom = newY + MapWorldData.CHAR_HEIGHT_RATIO
                )

                // Check crate collisions in WORLD map
                var updatedInventory = current.inventory
                val remainingCrates = if (current.mapMode == MapMode.WORLD && current.crates.isNotEmpty()) {
                    current.crates.filter { crate ->
                        val crateRect = NormalizedRect(
                            left = crate.leftRatio,
                            top = crate.topRatio,
                            right = crate.leftRatio + 0.05f,
                            bottom = crate.topRatio + 0.05f
                        )
                        val hit = charRect.overlaps(crateRect)
                        if (hit) {
                            updatedInventory = updatedInventory.add(crate.item, 1)
                        }
                        !hit
                    }
                } else {
                    current.crates
                }

                // Detect overlapping location zone
                val detectedLocation = MapWorldData.zonesFor(current.mapMode)
                    .lastOrNull { it.rect.overlaps(charRect) }
                    ?.locationName

                _uiState.update { state ->
                    state.copy(
                        charXRatio = newX,
                        charYRatio = newY,
                        direction = nextDir,
                        isMoving = activeDirections.isNotEmpty(),
                        currentLocation = detectedLocation,
                        inventory = updatedInventory,
                        crates = remainingCrates
                    )
                }
            }
        }
    }

    private fun stopGameLoops() {
        gameTickJob?.cancel()
        movementJob?.cancel()
        crateJob?.cancel()
        gameTickJob = null
        movementJob = null
        crateJob = null
    }

    private fun showBackpackNotice(resId: Int) {
        _uiState.update { it.copy(backpackNoticeRes = resId) }
        backpackNoticeJob?.cancel()
        backpackNoticeJob = viewModelScope.launch {
            delay(2000L)
            _uiState.update { it.copy(backpackNoticeRes = null) }
        }
    }

    private fun showControlNotice(resId: Int) {
        _uiState.update { it.copy(controlNoticeRes = resId) }
        controlNoticeJob?.cancel()
        controlNoticeJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { it.copy(controlNoticeRes = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopGameLoops()
    }
}
