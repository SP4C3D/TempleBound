# TempleBound (Android)

> A peaceful journey of survival, exploration, and self-balance.

TempleBound is an Android survival-simulation game built with Kotlin and Jetpack Compose. Players choose between **Frisk** and **Chara**, explore a temple-inspired world across interconnected maps, perform location-based activities, manage items, and balance four core survival needs: **Food**, **Energy**, **Hygiene**, and **Mood**.

## Features

- **Character Selection**: Choose between playable characters **Frisk** and **Chara**, customize your traveler name, and view animated directional sprites.
- **6 Interconnected Maps**: Explore **World**, **Home**, **Temple**, **Hall**, **River Post**, and **Gate**, each with dedicated hotspot zones and return spawn points.
- **Survival Needs & Virtual Clock**: A real-time virtual day/time clock advances each second while gradually depleting Food, Energy, Hygiene, and Mood. If any status reaches 0, the game ends.
- **Location Activities & Transitions**: Perform animated activities (sleeping, cooking, praying, fishing, dusting, cleaning, reading, rinsing, trading at the store, and more) with 2.5-second animated GIF transitions.
- **Inventory & Crate Drops**: Random item crates (**Apple**, **Music**, **Energy Drink**) drop periodically in the world map. Collect and use items from the Backpack dialog, or catch **Fish** at the River Post to sell at the Store.
- **Touch & Keyboard Controls**: Responsive on-screen press-and-hold D-Pad plus hardware keyboard (WASD / Arrow keys) support, adapting smoothly across portrait, landscape, and tablet layouts.
- **Score Summary**: Tracks Money Collected, Time Survived, and Final Score on Game Over with instant retry.

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material Design 3)
- **MVVM** architecture (`ViewModel` + `StateFlow`)
- **Coil** (`coil-compose`, `coil-gif`) for animated GIF sprites, backdrops, and activity transitions
- **Gradle Kotlin DSL** (`AGP 9.1.1`, `compileSdk 36`, `minSdk 26`)

## Building

Run `./gradlew assembleDebug` (or build via Android Studio / AI Studio) to produce `app/build/outputs/apk/debug/app-debug.apk`.