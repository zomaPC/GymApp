# GymProgress

GymProgress is an Android fitness tracking app focused on workout logging, progress analysis, and a set of practical training tools. The app is built with Jetpack Compose and stores its core data locally with Room.

## What the project does

The app centers on training session management:

- Create and save workout sessions
- Add exercises and sets with weight, reps, notes, and optional photos
- Review recent sessions and session details
- Track weekly training volume
- Manage fitness goals and update progress from logged sets
- Store profile information and body measurements

It also includes several supporting tools:

- 1RM calculator
- Personal records screens
- Rest timer
- Unit converter
- Step counter
- Basic routine references
- AI routine generator
- AI food scanner with calorie estimation

## Main features

### Workout sessions

Users can create sessions with:

- training day
- date
- session notes
- optional session image
- exercises
- sets per exercise

Each session is persisted locally and represented as a domain model with a computed total volume.

### Dashboard

The dashboard is the entry screen. It shows:

- user name and profile image
- recent sessions
- current week volume
- last week volume
- weekly volume comparison

### Goals

The app supports fitness goals, including exercise-specific strength goals. When a user logs a heavier set, the app can update goal progress and trigger a notification when the goal is achieved.

### Profile and measurements

Users can maintain:

- profile photo
- name
- weight
- height
- age
- gender
- body measurements history

There is also BMI calculation logic in the profile flow.

### AI-assisted tools

The app integrates Gemini for two features:

- `GenerateRoutineScreen`: generates a structured gym routine based on split and weekly frequency
- `FoodScannerScreen`: uses the camera to identify food and estimate calories

## Architecture

The project follows a practical layered structure with clear separation between UI, domain logic, and persistence.

### High-level layers

#### 1. UI layer

Located mainly under:

- `app/src/main/java/com/example/gymprogress/ui/screens`
- `app/src/main/java/com/example/gymprogress/ui/components`
- `app/src/main/java/com/example/gymprogress/ui/viewModel`
- `app/src/main/java/com/example/gymprogress/navigation`

Responsibilities:

- Compose screens and components
- screen state handling
- user interaction
- navigation
- binding view state to domain/repository operations

The app uses Jetpack Compose and Navigation Compose for the UI.

#### 2. Domain layer

Located under:

- `app/src/main/java/com/example/gymprogress/domain/model`
- `app/src/main/java/com/example/gymprogress/domain/usecase`
- `app/src/main/java/com/example/gymprogress/domain/repository`

Responsibilities:

- app business models such as sessions, exercises, records, goals, and training calculations
- use cases for training-related logic such as 1RM and intensity calculations
- repository contracts used by the UI layer

This layer holds the core logic independent of screen rendering.

#### 3. Data layer

Located under:

- `app/src/main/java/com/example/gymprogress/data`
- `app/src/main/java/com/example/gymprogress/data/dao`
- `app/src/main/java/com/example/gymprogress/data/entities`
- `app/src/main/java/com/example/gymprogress/data/repository`

Responsibilities:

- Room database configuration
- DAOs
- database entities
- conversions between persistence models and domain models
- repository implementations for local storage access

### Dependency injection

The project uses Hilt for dependency injection.

Key DI modules:

- `di/DiModule.kt`: provides Room database, DAOs, repositories, and preferences
- `di/RepositoryModule.kt`: binds repository interfaces to implementations
- `di/ViewModelScopedModule.kt`: provides use cases with ViewModel scope where needed

### Data flow

Typical flow for a feature looks like this:

1. A Compose screen sends events to a ViewModel.
2. The ViewModel updates UI state and calls repository methods.
3. Repository implementations read or write through DAOs.
4. Room persists or streams data.
5. The ViewModel collects flows and exposes updated state back to the UI.

### Persistence model

The local database is `gym_progress_db` and is defined in `AppDatabase.kt`.

Core entities include:

- `SessionEntity`
- `ExerciseEntity`
- `ExerciseSetEntity`
- `ProfileEntity`
- `Goal`
- `BodyMeasurement`

The main relationship is:

`Session -> Exercise -> ExerciseSet`

## Project structure

Main source roots:

```text
app/
  src/main/java/com/example/gymprogress/
    data/
    di/
    domain/
    navigation/
    ui/
  src/main/res/
```

Important entry points:

- `MainActivity.kt`: app entry point, splash screen, notification setup, Compose content
- `App.kt`: application class with Hilt initialization
- `navigation/Navigation.kt`: screen graph
- `navigation/Screen.kt`: route definitions

## How the project is built

### Platform and module setup

- Single-module Android app: `:app`
- Gradle build system
- Kotlin-based Android project
- Target package: `com.example.gymprogress`

### Android configuration

From `app/build.gradle`:

- `compileSdk 35`
- `targetSdk 35`
- `minSdk 24`
- Java 11 compatibility
- Compose enabled
- `buildConfig = true`

### Build system and plugins

Main plugins and build tooling:

- Android Gradle Plugin
- Kotlin Android plugin
- Kotlin Compose plugin
- KSP
- Hilt Android Gradle plugin
- Kotlin Kapt

### Build requirements

To build the project you need:

- Android Studio
- Android SDK for API 35
- JDK 11
- Gradle wrapper included in the repo

### Local configuration

The project expects an API key in `local.properties` for Gemini-powered features.

Example:

```properties
apiKey=YOUR_GEMINI_API_KEY
```

This value is exposed through `BuildConfig.API_KEY`.

Without that key, the AI routine generation and food scanning flows will not work correctly.

### Build commands

Common Gradle commands:

```bash
./gradlew assembleDebug
./gradlew test
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

## Dependencies

The project mixes version-catalog dependencies with a few direct declarations in `app/build.gradle`.

### Core Android and UI

- AndroidX Core KTX
- AndroidX Lifecycle Runtime KTX
- Jetpack Compose BOM
- Compose UI
- Compose Foundation
- Compose Material and Material 3
- Activity Compose
- Navigation Compose
- Compose LiveData/runtime support

### Image loading and animation

- Coil Compose
- Lottie Compose

### Dependency injection

- Dagger Hilt
- Hilt Navigation Compose

### Local persistence

- Room Runtime
- Room KTX
- Room Compiler

### Preferences and utilities

- DataStore Preferences
- ThreeTenABP for date/time backport support

### Google and device integrations

- Play Services Fitness
- CameraX
- Android splash screen API

### AI

- Google Generative AI client for Gemini

### Serialization and parsing

- Moshi
- Moshi Kotlin

### Testing

- JUnit 4
- AndroidX JUnit
- Espresso
- Compose UI testing
- MockK
- Kotlin Coroutines Test
- Turbine
- Truth
- Navigation testing

## Permissions used

The manifest declares permissions for:

- internet
- camera
- activity recognition
- notifications
- external storage read/write

These are used by features such as AI requests, food scanning, step counting, and media/file handling.

## Current implementation notes

A few parts of the app are more complete than others:

- Core session logging, dashboard, local persistence, goals, and profile handling are implemented
- AI routine generation and food scanning are wired into the app
- `ExportScreen` is currently a placeholder
- `ProgressScreen` shows summary stats, but its weekly history list is not fully rendered yet

There is also an important persistence detail:

- the database builder uses `fallbackToDestructiveMigration()`

That means schema changes can reset local data if no matching migration is available.

## Summary

GymProgress is a Compose-based Android workout tracker with a local Room database, Hilt-based dependency injection, and a layered UI/domain/data architecture. Its main responsibility is workout session tracking, but it also includes progress metrics, goals, profile and body measurement tracking, step counting, and Gemini-based fitness utilities.
