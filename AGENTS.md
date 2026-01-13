# Repository Guidelines

## Project Structure & Module Organization
- `app/` is the main Android application module.
- Kotlin sources live in `app/src/main/java/com/example/climbdiary/`.
- UI theme resources are in `app/src/main/java/com/example/climbdiary/ui/theme/`.
- Android resources (layouts, strings, drawables) are in `app/src/main/res/`.
- Unit tests live in `app/src/test/java/` and instrumented tests in `app/src/androidTest/java/`.
- Build configuration is defined in `build.gradle.kts`, `app/build.gradle.kts`, and `gradle/libs.versions.toml`.

## Build, Test, and Development Commands
- `./gradlew assembleDebug`: build a debug APK.
- `./gradlew installDebug`: install the debug APK on a connected device/emulator.
- `./gradlew testDebugUnitTest`: run JVM unit tests (JUnit4).
- `./gradlew connectedDebugAndroidTest`: run instrumented tests (Espresso + Compose UI test).
- `./gradlew lint`: run Android Lint checks.

## Coding Style & Naming Conventions
- Kotlin code uses 4-space indentation and standard Kotlin/Android Studio formatting.
- Package naming follows reverse-DNS (e.g., `com.example.climbdiary`).
- Compose UI functions use `PascalCase` for composables (e.g., `ClimbDiaryScreen`).
- Resource names are lowercase with underscores (e.g., `ic_launcher_background`).
- No repo-specific formatter or linter is configured; rely on IDE formatting and Android Lint.

## Testing Guidelines
- Unit tests use JUnit4 in `app/src/test/java/` and should end with `Test`.
- Instrumented tests use AndroidX test + Espresso + Compose UI test in `app/src/androidTest/java/`.
- Prefer adding tests alongside new logic and keep UI tests focused on critical flows.

## Commit & Pull Request Guidelines
- No Git history is present in this directory, so no commit message convention is established.
- Use clear, imperative commit messages (e.g., "Add climb session model").
- PRs should include a concise description, linked issues when applicable, and screenshots for UI changes.

## Configuration Tips
- `local.properties` is expected for SDK paths and should not be committed.
- Update `gradle/libs.versions.toml` when bumping dependencies.
