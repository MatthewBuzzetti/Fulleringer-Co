# Kotlin's Keep

## Project Overview

**Kotlin's Keep** is an Android card-based dungeon-crawler that brings the tactical, turn-by-turn strategy of **Scoundrel** to a mobile experience. It gives players a complete roguelite-style game loop—explore rooms, manage health and equipment, collect relics, visit the shop, and progress through increasingly challenging runs—while also serving as a showcase of collaborative Android app development.

## Purpose and Context

The project was created by a student development team to practice building a complete mobile application with Kotlin and Android Studio. It was developed as a team project in a software/application development context, with Firebase providing account and game-data synchronization. The goal was to turn the familiar card-game experience of Scoundrel into an engaging Android app that the team could play during class while learning modern mobile development practices.

## Other Details

- Built with **Kotlin** and **Jetpack Compose**.
- Runs as a **Kotlin/Wasm** browser game using the shared Compose UI.
- Uses local accounts and game data stored in memory for offline play.
- Combines dungeon-crawling combat, equipment management, progression, relic abilities, and shop upgrades in a single game loop.
- Includes an interactive tutorial and settings/about screen to help new players learn and explore the team behind the app.

## Goal
Our goal is to create a card-based mini-rogue-lite inspired by the classic card game **Scoundrel**. We want to build a tactical dungeon-crawling card game we can play while Alex lectures.

Learn how to play [Scoundrel](https://www.scoundrelcardgame.com/how-to-play).

---

## How to Use & Application Features

### Play in a Browser
- On Windows, run `gradlew.bat wasmJsBrowserDevelopmentRun` from the repository root. On macOS or Linux, run `./gradlew wasmJsBrowserDevelopmentRun`.
- Gradle starts a local web server for the game. Use `gradlew.bat wasmJsBrowserDistribution` (or `./gradlew wasmJsBrowserDistribution`) to create static files for hosting; the distribution is written to `app/build/dist/wasmJs/productionExecutable`.
- Create a local account from the sign-up screen, or sign in with the demo account (`demo` / `password`). Browser game data is currently kept in memory for the session.

### 1. Authentication (Login / Sign Up)
- Upon launching the app, users can sign in with an existing account or create a new one.
- The demo account is `demo` / `password`; newly created account data lasts for the current app session.

### 2. Interactive Tutorial & Settings
- **How to Play**: Access an interactive tutorial overlay explaining Scoundrel mechanics step-by-step.
- **Settings & About Us**: Customize your experience and meet the development team behind Kotlin's Keep.

### 3. Main Gameplay (Dungeon Crawling / Scoundrel Rules)
- **Dungeon Grid**: Navigate through rooms populated by 4 active cards representing Monsters, Weapons, Potions, and Shields.
- **Combat & Health**: Fight monsters by managing your health points (HP). Use equipped weapons to reduce monster attack damage or bare hands when necessary.
- **Potions & Shields**: Drink health potions to restore HP (subject to dungeon rules) and equip shields to absorb damage.
- **Progression**: Clear cards in each room to progress deeper into the dungeon, defeating stronger foes and gathering loot.

### 4. Adventure & Relics
- Discover and equip powerful **Relics** that grant unique passive abilities, combat modifiers, and strategic advantages during your dungeon runs.

### 5. Shop
- Visit the in-game shop between runs to spend earned currency on valuable items, upgrades, and unlocks.


---

## Team Members
- [**Matthew Buzzetti**](https://github.com/MatthewBuzzetti)
- [**Darcy Dilio**](https://github.com/Darcy-Dilio)
- [**Sean LePage**](https://github.com/seanlepage)
- [**Islam Muhammed**](https://github.com/islam-tsay)
