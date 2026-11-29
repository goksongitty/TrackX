# Planned Project Structure

The Android source tree will be created when the Android application module is generated. This document records the intended layout without adding empty directories, placeholder source files, or a hand-built Gradle project.

```text
expense_tracker/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/<namespace>/
│       │   │   ├── ui/                 # Compose screens, reusable UI, navigation, theme
│       │   │   ├── domain/             # Core models and spending rules
│       │   │   ├── data/
│       │   │   │   ├── local/          # Room database, entities, and DAOs
│       │   │   │   └── repository/     # Repository implementations
│       │   │   ├── detection/          # Notification listener and transaction parsers
│       │   │   ├── notifications/      # User-facing reminders and channels
│       │   │   └── util/               # Small, shared helpers only
│       │   └── res/                    # Android resources
│       ├── test/                       # Local unit and parser tests
│       └── androidTest/                # Android/database/UI integration tests
├── docs/
│   ├── product/
│   ├── technical/
│   └── project/
└── README.md
```

The namespace is **TBD** and must be selected when creating the app module. Keep one app module for the MVP; split Gradle modules only if a concrete build or ownership need emerges.

## Resource and demo materials

- Android resources (icons, strings, themes) belong under `app/src/main/res/`.
- Test fixtures belong alongside tests or in test resources; never use real financial or notification data without sanitization and permission.
- Add `docs/assets/screenshots/` or demo directories only when there are actual artifacts to store, rather than committing empty folders.

## Package boundaries

- `ui` depends on ViewModels and application-facing state, not directly on DAOs.
- `data` owns database and repository implementations.
- `domain` contains only stable domain concepts and calculations; avoid unnecessary use-case classes.
- `detection` turns eligible notifications into candidates; it does not silently write confirmed expenses.
- `notifications` contains app-authored reminder delivery and preference-aware behavior.
