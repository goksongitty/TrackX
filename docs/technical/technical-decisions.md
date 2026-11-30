# Technical Decisions

This document distinguishes planning decisions from recommendations and unresolved choices. Material changes should be recorded here with date, context, decision, and consequences.

## Confirmed planning decisions

| Decision | Rationale |
|---|---|
| Android application | The target product is a student-focused Android app. |
| Kotlin and Jetpack Compose | Selected as the planned language and UI framework for a new Android project. |
| MVVM with a repository layer | Provides separation while limiting architecture overhead. |
| Room for local persistence | Fits the local-first MVP and provides type-safe database access. |
| Local-first MVP; no backend | Avoids unnecessary infrastructure and reduces privacy exposure. |
| Notification detection is optional and best-effort | Android permissions and source-specific notification formats limit coverage. |
| Detected transactions require review in the MVP | Avoids incorrect automatic ledger entries. |
| No SMS or call-log permission for the MVP | Reduces permission and distribution-policy risk. |
| One local user and one currency initially | Keeps the data model focused; broader support is not planned for the MVP. |
| Behavioural messages should be limited and non-shaming | Reduces notification fatigue and supports user control. |
| Android namespace is `com.goksongitty.trackx`; app targets API 36 with minimum API 26 | Matches the confirmed application identity and the currently installed SDK baseline. |

## Recommendations, not yet implementation choices

- Introduce WorkManager and DataStore in the reminder milestone.
- Defer Hilt until object wiring becomes difficult to manage manually.
- Store amounts as integer minor units to avoid floating-point rounding.
- Avoid retaining raw notification content and exclude sensitive data from logs.

## Open decisions (TBD)

- Android application ID / Kotlin namespace and package name
- Minimum and target Android SDK levels
- Initial supported UPI/bank notification sources
- Currency and locale
- Exact reminder thresholds, cooldowns, quiet hours, and daily caps
- Data export format and whether backup should be included
- Whether database encryption at rest is needed after evaluating Android Keystore and backups
- Gradle, Kotlin plugin, Compose, Room, and testing-library versions at project generation

## Decision record format

For future decisions, add:

- Date
- Status (proposed, accepted, superseded)
- Context and constraints
- Decision
- Alternatives considered
- Consequences and follow-up
