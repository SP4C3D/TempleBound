package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class PlayableCharacter(
    val assetFolder: String,
    val displayName: String,
    val bgAsset: String,
    val portraitAsset: String
) {
    FRISK(
        assetFolder = "Frisk",
        displayName = "Frisk",
        bgAsset = "Frisk bg.jpg",
        portraitAsset = "Frisk no bg.png"
    ),
    CHARA(
        assetFolder = "Chara",
        displayName = "Chara",
        bgAsset = "Chara bg.jpg",
        portraitAsset = "Chara no bg.png"
    )
}

enum class Direction(val suffix: String) {
    UP("Up"),
    DOWN("Down"),
    LEFT("Left"),
    RIGHT("Right")
}

enum class MapMode(val backgroundAsset: String) {
    WORLD("bgGame.jpg"),
    HOME("MapAssets/HomePD.jpg"),
    TEMPLE("MapAssets/Temple.jpg"),
    RIVER_POST("MapAssets/RiverPost.jpg"),
    GATE("MapAssets/Gate.jpg"),
    HALL("MapAssets/Hall.jpg")
}

enum class InventoryItemType(
    @StringRes val labelRes: Int,
    @StringRes val effectRes: Int,
    val imageAsset: String,
    val usableFromBackpack: Boolean
) {
    APPLE(R.string.item_apple, R.string.item_apple_effect, "itemApple.png", true),
    MUSIC(R.string.item_music, R.string.item_music_effect, "itemMusic.png", true),
    DRINK(R.string.item_drink, R.string.item_drink_effect, "itemDrink.png", true),
    FISH(R.string.item_fish, R.string.item_fish_effect, "itemFish.png", false)
}

data class PlayerStats(
    val food: Float = 50f,
    val energy: Float = 50f,
    val hygiene: Float = 50f,
    val mood: Float = 50f
) {
    val isDepleted: Boolean
        get() = food <= 0f || energy <= 0f || hygiene <= 0f || mood <= 0f

    fun adjust(
        foodDelta: Float = 0f,
        energyDelta: Float = 0f,
        hygieneDelta: Float = 0f,
        moodDelta: Float = 0f
    ): PlayerStats = PlayerStats(
        food = (food + foodDelta).coerceIn(0f, 100f),
        energy = (energy + energyDelta).coerceIn(0f, 100f),
        hygiene = (hygiene + hygieneDelta).coerceIn(0f, 100f),
        mood = (mood + moodDelta).coerceIn(0f, 100f)
    )
}

data class Inventory(
    val apple: Int = 1,
    val music: Int = 2,
    val drink: Int = 2,
    val fish: Int = 1
) {
    fun countOf(type: InventoryItemType): Int = when (type) {
        InventoryItemType.APPLE -> apple
        InventoryItemType.MUSIC -> music
        InventoryItemType.DRINK -> drink
        InventoryItemType.FISH -> fish
    }

    val totalCount: Int
        get() = apple + music + drink + fish

    fun add(type: InventoryItemType, delta: Int): Inventory = when (type) {
        InventoryItemType.APPLE -> copy(apple = (apple + delta).coerceAtLeast(0))
        InventoryItemType.MUSIC -> copy(music = (music + delta).coerceAtLeast(0))
        InventoryItemType.DRINK -> copy(drink = (drink + delta).coerceAtLeast(0))
        InventoryItemType.FISH -> copy(fish = (fish + delta).coerceAtLeast(0))
    }
}

data class CrateDrop(
    val id: Long,
    val item: InventoryItemType,
    val leftRatio: Float,
    val topRatio: Float
)

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    fun overlaps(other: NormalizedRect): Boolean {
        return left < other.right &&
            right > other.left &&
            top < other.bottom &&
            bottom > other.top
    }

    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class LocationZone(
    val locationName: String,
    val rect: NormalizedRect
)

enum class ActivityId(
    @StringRes val labelRes: Int,
    val isExitAction: Boolean = false
) {
    ENTER_HOME(R.string.act_enter_home),
    LEAVE_HOME(R.string.act_leave_home, isExitAction = true),
    SLEEP(R.string.act_sleep),
    PRAY(R.string.act_pray),
    DUST_DRAWER(R.string.act_dust_drawer),
    COOK_EAT(R.string.act_cook_eat),

    ENTER_HALL(R.string.act_enter_hall),
    LEAVE_HALL(R.string.act_leave_hall, isExitAction = true),
    ADMIRE_SWORD(R.string.act_admire_sword),
    TAKE_NAP(R.string.act_take_nap),

    ENTER_RIVER_POST(R.string.act_enter_river_post),
    LEAVE_RIVER_POST(R.string.act_leave_river_post, isExitAction = true),
    FISH(R.string.act_fish),
    BUY_ITEMS(R.string.act_buy_items),
    SELL_FISH(R.string.act_sell_fish),

    ENTER_GATE(R.string.act_enter_gate),
    LEAVE_GATE(R.string.act_leave_gate, isExitAction = true),
    SWEEP_PILLAR(R.string.act_sweep_pillar),
    SIT_BENCH(R.string.act_sit_bench),
    QUICK_RINSE(R.string.act_quick_rinse),

    ENTER_TEMPLE(R.string.act_enter_temple),
    LEAVE_TEMPLE(R.string.act_leave_temple, isExitAction = true),
    CLEAN_TABLE(R.string.act_clean_table),
    READ(R.string.act_read)
}

data class GameUiState(
    val started: Boolean = false,
    val username: String = "Traveler",
    val character: PlayableCharacter = PlayableCharacter.FRISK,
    val gameOver: Boolean = false,
    val isTransitioning: Boolean = false,
    val transitionGifAsset: String? = null,
    val stats: PlayerStats = PlayerStats(),
    val inventory: Inventory = Inventory(),
    val money: Int = 1000,
    val mapMode: MapMode = MapMode.WORLD,
    val currentLocation: String? = null,
    val charXRatio: Float = 0f,
    val charYRatio: Float = 0f,
    val direction: Direction = Direction.DOWN,
    val isMoving: Boolean = false,
    val crates: List<CrateDrop> = emptyList(),
    val startTimeMillis: Long = System.currentTimeMillis(),
    val virtualTimeMillis: Long = System.currentTimeMillis(),
    val playTimeSeconds: Int = 0,
    val isBackpackOpen: Boolean = false,
    @StringRes val backpackNoticeRes: Int? = null,
    @StringRes val controlNoticeRes: Int? = null
) {
    val characterSpriteAsset: String
        get() {
            val standPrefix = if (isMoving) "" else "Stand"
            return "${character.assetFolder}/$standPrefix${direction.suffix}.gif"
        }

    val finalScore: Int
        get() {
            val moneyScore = money / 10.0
            val timeScore = playTimeSeconds / 10.0
            return ((moneyScore * 0.6) + (timeScore * 0.4)).toInt()
        }
}

object MapWorldData {
    // Aspect ratio 1280 / 853 from CSS #game-box
    const val ARENA_ASPECT_RATIO = 1280f / 853f
    const val CHAR_WIDTH_RATIO = 0.05f
    const val CHAR_HEIGHT_RATIO = 0.12f

    private fun squareZone(left: Float, top: Float, width: Float): NormalizedRect {
        val height = width * ARENA_ASPECT_RATIO
        return NormalizedRect(left, top, left + width, top + height)
    }

    private fun squareZoneBottom(left: Float, bottomMargin: Float, width: Float): NormalizedRect {
        val height = width * ARENA_ASPECT_RATIO
        val top = 1f - bottomMargin - height
        return NormalizedRect(left, top, left + width, top + height)
    }

    private fun squareZoneRight(rightMargin: Float, top: Float, width: Float): NormalizedRect {
        val left = 1f - rightMargin - width
        val height = width * ARENA_ASPECT_RATIO
        return NormalizedRect(left, top, left + width, top + height)
    }

    private fun squareZoneBottomRight(rightMargin: Float, bottomMargin: Float, width: Float): NormalizedRect {
        val left = 1f - rightMargin - width
        val height = width * ARENA_ASPECT_RATIO
        val top = 1f - bottomMargin - height
        return NormalizedRect(left, top, left + width, top + height)
    }

    val worldZones = listOf(
        LocationZone("Home", squareZone(left = 0.07f, top = 0.13f, width = 0.06f)),
        LocationZone("Hall", squareZoneBottom(left = 0.16f, bottomMargin = 0.28f, width = 0.07f)),
        LocationZone("River Post", squareZoneRight(rightMargin = 0.12f, top = 0.42f, width = 0.08f)),
        LocationZone("Gate", squareZoneBottom(left = 0.42f, bottomMargin = 0.13f, width = 0.07f)),
        LocationZone("Temple", squareZone(left = 0.42f, top = 0.24f, width = 0.11f))
    )

    val homeZones = listOf(
        LocationZone("Bed", NormalizedRect(1f - 0.11f - 0.28f, 1f - 0.10f - 0.11f, 1f - 0.11f, 1f - 0.10f)),
        LocationZone("Drawer", NormalizedRect(0.84f, 0.12f, 0.84f + 0.07f, 0.12f + 0.18f)),
        LocationZone("Kitchen", NormalizedRect(1f - 0.62f - 0.30f, 0.15f, 1f - 0.62f, 0.15f + 0.30f)),
        LocationZone("Exit Home", NormalizedRect(1f - 0.26f - 0.11f, 0.10f, 1f - 0.26f, 0.10f + 0.13f))
    )

    val templeZones = listOf(
        LocationZone("Statue", NormalizedRect(0.47f, 0.20f, 0.47f + 0.06f, 0.20f + 0.15f)),
        LocationZone("OldTable", NormalizedRect(1f - 0.10f - 0.07f, 1f - 0.28f - 0.30f, 1f - 0.10f, 1f - 0.28f)),
        LocationZone("Lectern", NormalizedRect(0.45f, 1f - 0.35f - 0.07f, 0.45f + 0.09f, 1f - 0.35f)),
        LocationZone("ExitTemp", NormalizedRect(0.45f, 1f - 0.16f - 0.08f, 0.45f + 0.10f, 1f - 0.16f))
    )

    val riverPostZones = listOf(
        LocationZone("Store", squareZone(left = 0.20f, top = 0.18f, width = 0.13f)),
        LocationZone("Fishing Spot", squareZoneBottomRight(rightMargin = 0.28f, bottomMargin = 0.13f, width = 0.12f)),
        LocationZone("Exit River Post", squareZoneBottom(left = 0.03f, bottomMargin = 0.05f, width = 0.17f))
    )

    val gateZones = listOf(
        LocationZone("Pillar", NormalizedRect(0.35f, 0.29f, 0.35f + 0.08f, 0.29f + 0.32f)),
        LocationZone("Pillar", NormalizedRect(0.58f, 0.29f, 0.58f + 0.08f, 0.29f + 0.32f)),
        LocationZone("Bench", squareZoneBottom(left = 0.69f, bottomMargin = 0.18f, width = 0.07f)),
        LocationZone("ExitGate", squareZoneBottom(left = 0.46f, bottomMargin = 0.03f, width = 0.09f)),
        LocationZone("ExitGate", squareZone(left = 0.46f, top = 0.03f, width = 0.09f)),
        LocationZone("Bucket", squareZone(left = 0.26f, top = 0.35f, width = 0.05f)),
        LocationZone("Bucket", squareZoneBottom(left = 0.30f, bottomMargin = 0.22f, width = 0.05f))
    )

    val hallZones = listOf(
        LocationZone("Sofa", squareZone(left = 0.10f, top = 0.30f, width = 0.09f)),
        LocationZone("Sword", squareZoneRight(rightMargin = 0.46f, top = 0.45f, width = 0.09f)),
        LocationZone("ExitHall", NormalizedRect(0.42f, 0.06f, 0.42f + 0.15f, 0.06f + 0.20f))
    )

    fun zonesFor(mode: MapMode): List<LocationZone> = when (mode) {
        MapMode.WORLD -> worldZones
        MapMode.HOME -> homeZones
        MapMode.TEMPLE -> templeZones
        MapMode.RIVER_POST -> riverPostZones
        MapMode.GATE -> gateZones
        MapMode.HALL -> hallZones
    }

    fun initialSpawnFor(mode: MapMode): Pair<Float, Float> = when (mode) {
        MapMode.WORLD -> 0f to 0f
        MapMode.HOME -> 0.66f to 0.19f
        MapMode.TEMPLE -> 0.47f to 0.72f
        MapMode.RIVER_POST -> 0.05f to 0.80f
        MapMode.GATE -> 0.47f to 0.85f
        MapMode.HALL -> 0.47f to 0.12f
    }

    private val worldEntryOffsets = mapOf(
        "Temple" to (-0.03f to -0.05f),
        "Home" to (-0.02f to -0.07f),
        "River Post" to (-0.05f to -0.04f),
        "Gate" to (-0.02f to -0.06f),
        "Hall" to (-0.04f to -0.06f)
    )

    fun worldSpawnFromSubMap(previousMode: MapMode): Pair<Float, Float> {
        val entryName = when (previousMode) {
            MapMode.TEMPLE -> "Temple"
            MapMode.HOME -> "Home"
            MapMode.RIVER_POST -> "River Post"
            MapMode.GATE -> "Gate"
            MapMode.HALL -> "Hall"
            MapMode.WORLD -> return 0f to 0f
        }
        val zone = worldZones.firstOrNull { it.locationName == entryName } ?: return 0f to 0f
        val offset = worldEntryOffsets[entryName] ?: (0f to 0f)
        val x = (zone.rect.centerX + offset.first).coerceIn(0f, 1f - CHAR_WIDTH_RATIO)
        val y = (zone.rect.centerY + offset.second).coerceIn(0f, 1f - CHAR_HEIGHT_RATIO)
        return x to y
    }

    fun activitiesFor(mode: MapMode, location: String?): List<ActivityId> = when (mode) {
        MapMode.WORLD -> when (location) {
            "Home" -> listOf(ActivityId.ENTER_HOME)
            "Hall" -> listOf(ActivityId.ENTER_HALL)
            "River Post" -> listOf(ActivityId.ENTER_RIVER_POST)
            "Gate" -> listOf(ActivityId.ENTER_GATE)
            "Temple" -> listOf(ActivityId.ENTER_TEMPLE)
            else -> emptyList()
        }
        MapMode.HOME -> when (location) {
            "Exit Home" -> listOf(ActivityId.LEAVE_HOME)
            "Bed" -> listOf(ActivityId.SLEEP, ActivityId.PRAY)
            "Drawer" -> listOf(ActivityId.DUST_DRAWER)
            "Kitchen" -> listOf(ActivityId.COOK_EAT)
            else -> emptyList()
        }
        MapMode.HALL -> when (location) {
            "ExitHall" -> listOf(ActivityId.LEAVE_HALL)
            "Sword" -> listOf(ActivityId.ADMIRE_SWORD)
            "Sofa" -> listOf(ActivityId.TAKE_NAP)
            else -> emptyList()
        }
        MapMode.RIVER_POST -> when (location) {
            "Exit River Post" -> listOf(ActivityId.LEAVE_RIVER_POST)
            "Fishing Spot" -> listOf(ActivityId.FISH)
            "Store" -> listOf(ActivityId.BUY_ITEMS, ActivityId.SELL_FISH)
            else -> emptyList()
        }
        MapMode.GATE -> when (location) {
            "ExitGate" -> listOf(ActivityId.LEAVE_GATE)
            "Pillar" -> listOf(ActivityId.SWEEP_PILLAR)
            "Bench" -> listOf(ActivityId.SIT_BENCH)
            "Bucket" -> listOf(ActivityId.QUICK_RINSE)
            else -> emptyList()
        }
        MapMode.TEMPLE -> when (location) {
            "ExitTemp" -> listOf(ActivityId.LEAVE_TEMPLE)
            "Statue" -> listOf(ActivityId.PRAY)
            "OldTable" -> listOf(ActivityId.CLEAN_TABLE)
            "Lectern" -> listOf(ActivityId.READ)
            else -> emptyList()
        }
    }
}
