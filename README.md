# Distriba

Native Android application for **Disaster Management & Relief Distribution**, built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Tech Stack
- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 (Edge-to-edge, Light/Dark themes)
- **Min SDK:** 24 (Android 7.0) | **Target / Compile SDK:** 34 (Android 14)
- **Architecture:** Clean modular packages (`data`, `ui/theme`, `ui/components`, `ui/navigation`, `ui/screens`)

## Project Structure
```
app/src/main/java/com/distriba/app/
├── DistribaApp.kt
├── MainActivity.kt
├── data/
│   ├── model/DisasterModels.kt
│   └── repository/SampleData.kt
└── ui/
    ├── components/DistribaComponents.kt
    ├── navigation/DistribaDestination.kt
    ├── screens/HomeScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Build
Open in Android Studio (JDK 17, Android SDK 34) and sync Gradle.
