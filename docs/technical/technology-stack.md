# Technology Stack

## Planned stack

| Area | Planned choice | Purpose |
|---|---|---|
| Language | Kotlin | Android application development |
| UI | Jetpack Compose | Declarative, state-driven user interface |
| Architecture | MVVM + Repository | Separates UI state, data access, and platform integrations |
| Local database | Room | Type-safe access to local SQLite storage |
| Preferences | Jetpack DataStore | Stores settings such as quiet hours and reminder preferences |
| Deferred background work | WorkManager | Schedules bounded, deferrable work such as reminders |
| Notifications | Android notification APIs | Displays local budget and habit reminders |
| Transaction detection | Android Notification Listener plus app-owned parsers | Best-effort processing of eligible notifications |

## Dependency timing

- **Project creation:** Kotlin, Compose, Activity Compose, lifecycle/ViewModel, and navigation when multiple screens are introduced.
- **Local foundation:** Room, its compiler, and Kotlin Coroutines.
- **Reminder milestone:** WorkManager and DataStore.
- **Later if needed:** Hilt for dependency injection; test libraries as features are implemented.

Use Gradle-managed dependencies; do not install Android libraries globally.

## Alternatives and rationale

- Java and XML Views are alternatives, but Kotlin and Compose are preferred for this new Android application.
- SQLite without Room is possible, but Room provides generated access code and compile-time SQL checks.
- Clean Architecture is intentionally not selected for the initial project because MVVM plus repositories is simpler for an individual student.
- A backend and cloud database are not needed for the local-first MVP.

## Versions and compatibility

The project has not yet been generated, so Gradle, Kotlin plugin, Compose BOM/compiler, Room, WorkManager, and DataStore versions are **TBD**. Android Studio's generated template and compatibility guidance should establish the initial version set; do not independently upgrade coupled build plugins.

The local environment currently has Android SDK Platform 36, Build-Tools 36.0.0, Platform-Tools 37.0.3, and Temurin JDK 17. Android Studio is installed. The app's minimum and target SDK choices remain **TBD** pending device coverage and current Play requirements.
