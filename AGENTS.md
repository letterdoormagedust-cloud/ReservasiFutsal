# Repository Guidelines

## Project Structure & Module Organization
- Single-module Android app (`:app`) using Gradle Kotlin DSL.
- Root config: `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`.
- App code: `app/src/main/java/com/example/reservasifutsal/`.
- Feature UI packages live under `ui/` (`home`, `jadwal`, `riwayat`, `profil`, `admin`).
- Admin flow:
  - `AdminFragment` = entry menu.
  - `FieldListFragment` = fields list screen.
  - `CrudMenuFragment` = CRUD action menu for `timeslots`, `payments`, `reviews`, including direct HTTP calls to PHP endpoints.
- Resources: `app/src/main/res/` (`layout/`, `navigation/`, `menu/`, `values/`).
- Tests: `app/src/test` (unit), `app/src/androidTest` (instrumented).
- API reference used by app contributors: `app/src/main/java/com/example/reservasifutsal/API_DOKUMENTASI.md`.

## Build, Test, and Development Commands
Run from repo root:
- `gradlew.bat assembleDebug` build debug APK.
- `gradlew.bat testDebugUnitTest` run unit tests.
- `gradlew.bat connectedDebugAndroidTest` run instrumentation tests on device/emulator.
- `gradlew.bat lintDebug` run lint checks.
- `gradlew.bat clean` remove build outputs.

## Coding Style & Naming Conventions
- Kotlin + XML, JVM target 11, 4-space indentation.
- `PascalCase` for classes/fragments/viewmodels (`CrudMenuFragment`).
- `camelCase` for methods/variables.
- `snake_case` for layouts and view IDs (`fragment_crud_menu.xml`, `btn_manage_reviews`).
- Keep navigation actions declared in `res/navigation/mobile_navigation.xml` whenever adding new fragment flows.
- For admin API calls, centralize endpoint mapping and payload templates in `CrudMenuFragment` until a dedicated repository/network layer is introduced.

## Testing Guidelines
- Frameworks: JUnit4 (`test`) and AndroidX Espresso (`androidTest`).
- Test names should describe behavior, e.g. `fun loadFields_showsData()`.
- Add or update tests for logic changes; for UI-only changes, include manual verification steps in PR notes.

## Commit & Pull Request Guidelines
- Use short imperative commit titles (e.g., `Add admin CRUD menu for payments`).
- Keep each commit focused on one logical change.
- PR checklist: summary, changed screens/files, test evidence (`testDebugUnitTest` or manual steps), and screenshots for UI changes.

## Security & Configuration Tips
- Never commit secrets, keys, or local SDK paths.
- Keep `local.properties` local.
- When integrating API calls, keep base URL and credentials configurable (not hardcoded in fragments).
