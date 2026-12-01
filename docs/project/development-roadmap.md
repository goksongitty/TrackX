# Development Roadmap

## Milestone 1: Local Foundation

**Objective:** Create the core domain model and a usable expense ledger.

**Implementation status:**

- [x] Android project scaffold and baseline Gradle build
- [x] Expense and Category domain models
- [x] Room entities and DAOs
- [x] Repository and input validation
- [x] Expense ViewModel
- [x] Compose add/edit/delete/history flows

**Change log:**

- **2026-11-29:** Generated the Android Studio Kotlin/Compose project with namespace `com.goksongitty.trackx`.
- **2026-11-29:** Added baseline Expense and Category domain models.
- **2026-11-29:** Added model tests for minor-unit amounts, optional expense details, and category defaults.
- **2026-11-29:** Aligned the app module with minimum SDK 26 and target/compile SDK 36.
- **2026-11-29:** Verified the baseline and domain-model unit-test build successfully.
- **2026-11-29:** Added Room 2.8.5 entities, converters, DAOs, and the `TrackXDatabase` Room database.
- **2026-11-29:** Added an in-memory instrumented database test for expense CRUD and duplicate categories.
- **2026-11-29:** Verified Room and Android test-source compilation and exported schema version 1 successfully.
- **2026-11-29:** Runtime database-test execution passed on a connected Moto g57 power device.
- **2026-11-29:** Added Expense and Category repository interfaces and Room-backed implementations.
- **2026-11-29:** Added domain validation for amounts, currency codes, categories, timestamps, text limits, and manual/detected source rules.
- **2026-11-29:** Added entity/domain mappers and repository success/error results.
- **2026-11-29:** Added local unit tests for expense and category validation; repository build and Android test assembly pass.
- **2026-11-29:** Added ExpenseUiState and ExpenseViewModel for expense/category observation and add/update/delete actions.
- **2026-11-29:** Added ViewModel unit tests with fake repositories for success and repository-error states.
- **2026-11-29:** Added the Compose expense history, add/edit dialog, delete confirmation, category defaults, and amount/date formatting.
- **2026-11-29:** Wired MainActivity to the Room database, repositories, and ExpenseViewModel.
- **2026-11-29:** Verified the Compose/UI source, unit tests, and Android debug-test assembly successfully.
- **2026-11-29:** Added an on-device file-backed Room close/reopen persistence test.
- **2026-11-29:** Passed 4 on-device instrumented tests: app context, category uniqueness, expense CRUD, and database close/reopen persistence.
- **2026-11-29:** Confirmed the TrackX database file exists on the connected phone.
- **2026-11-29:** Milestone 1 implementation and verification are complete.

**Features:**

- Room database
- Category entity
- Expense entity
- Add, edit, delete expense
- Basic list screen

**Technical concepts:**

- Kotlin classes
- Compose state
- Room entities and DAO
- ViewModel and repository separation

**Dependencies:** Android Studio, Kotlin, Compose, Room

**Testing:** DAO tests, repository tests, invalid-input tests

**Completion:** A user can persist and retrieve manually entered expenses after app restarts.

## Milestone 2: Categories and Budgets

**Objective:** Establish meaningful financial context.

**Features:**

- [x] Category creation and renaming
- [x] Category archival and hard-delete protection
- [x] Monthly overall budget
- [x] Optional category budgets
- [x] Remaining budget and progress calculation

**Implementation status:**

- [x] Room budget entity and migration from version 1 to 2
- [x] Overall/category expense aggregation queries
- [x] Budget and category domain validation/repositories
- [x] Budget UI on the expense screen
- [x] Unit tests for validator and month calculations
- [x] Instrumented database tests for migration, constraints, and aggregation

**Change log:**

- **2026-11-30:** Added the Room `budgets` entity, DAO, migration, schema export, and expense aggregation queries.
- **2026-11-30:** Added budget domain models, validation, pure month/calculation logic, repository mappings, and category delete/archive operations.
- **2026-11-30:** Added budget and category management dialogs to the existing Compose expense screen.
- **2026-11-30:** Added validator, calculator, migration, constraint, and aggregation tests.
- **2026-11-30:** Exported database schemas for migration-test assets and aligned Room test serialization dependencies.
- **2026-11-30:** Verified the unit suite and 6 connected Android instrumented tests on the Moto g57 power device.

**Technical concepts:**

- SQL filtering and aggregation
- Date boundaries
- StateFlow and UI state

**Testing:** Month rollover, category totals, zero-budget and missing-budget cases

**Completion:** Budgets calculate correctly and update after expense changes.

## Milestone 3: Summaries and Navigation

**Objective:** Give the user an understandable overview while keeping screens, ViewModels, and date math clean for future milestones.

**Features:**

- 3-tab bottom navigation (Dashboard, Expenses, Budgets & Categories)
- Dashboard with daily, weekly, and monthly totals
- Category breakdown with visual progress bars
- Month-over-month comparison
- Search and filters (merchant/note query, category, and date presets)
- Improved expense form inputs (`DatePickerDialog`, numeric decimal keypad, Material icons)
- Local timezone (`ZoneId.systemDefault()`) support in `BudgetCalculator` and period summaries
- Feature-level ViewModels (splitting `ExpenseViewModel`) wired via a lightweight `AppContainer`

**Technical concepts:**

- Compose navigation (`NavigationBar` + screen routes)
- Custom progress UI & Material 3 typography hierarchy
- Derived and cached data (`AnalyticsCalculator` + `StateFlow`)
- Per-screen ViewModels & simple manual DI (`AppContainer`)
- Timezone-aware date boundaries (`ZoneId`)

**Testing:** Date filtering, timezone/midnight boundaries, empty data, currency formatting, search/filter state

**Implementation status:**

- [x] Pure analytics models and calculator
- [x] Configurable timezone support in budget month calculations
- [x] Dashboard, expense list, and manage ViewModels
- [x] Shared Compose navigation with bottom navigation
- [x] Dashboard summaries and category breakdown
- [x] Expense search and date/category filters
- [x] Material 3 expense date picker and decimal amount input
- [x] Dedicated manage screen for categories and budgets
- [x] Lightweight AppContainer dependency wiring
- [x] Analytics, timezone, Dashboard, and ExpenseList unit tests

**Change log:**

- **2026-11-30:** Added Jetpack Compose navigation and Material Icons, the shared TrackX navigation shell, and three feature destinations.
- **2026-11-30:** Added timezone-aware budget boundaries and pure analytics calculations for daily, weekly, monthly, category, comparison, and filtering operations.
- **2026-11-30:** Added AppContainer centralization and separate Dashboard, ExpenseList, and Manage ViewModels.
- **2026-11-30:** Replaced the combined expense screen responsibilities with a dashboard, filtered expense list, and dedicated manage screen.
- **2026-11-30:** Verified 29 unit tests, connected device instrumented tests, and the debug APK build.

**Completion:** Core dashboard, search/filters, and 3-tab navigation produce accurate results and are cleanly decoupled for Milestone 4.

## Milestone 4: Detection Foundation

**Objective:** Add conservative notification-based detection.

**Features:**

- Notification-listener permission setup
- Source allowlist
- Parser interface
- One initial supported notification format
- Pending detection storage

**Technical concepts:**

- Android notification access
- Notification listener lifecycle
- Parsing and validation
- Stable identifiers and parser versions

**Testing:** Multiple real-format fixtures, malformed input, unsupported notifications

**Completion:** Supported notifications create reviewable pending records without false automatic ledger entries.

## Milestone 5: Review and Immediate Impact

**Objective:** Complete the distinction between detection and confirmation.

**Features:**

- Review screen
- Duplicate flag
- Category correction and repeat-merchant rule memory
- Immediate budget impact (in-app and post-detection notification)

**Technical concepts:**

- Room `@Transaction`
- `NotificationCompat` and `PendingIntent` deep-links
- Confidence scoring and duplicate heuristics

**Testing:** Duplicate candidates, transaction correction, approval/rejection

**Completion:** Users can safely approve or discard detected transactions.

## Milestone 6: Behavioural Support

**Objective:** Add useful reminders without becoming irritating.

**Features:**

- Budget threshold reminders
- Positive weekly progress/streak summary
- Frequent small-spend alert
- Repeated-spending summary
- Reminder preferences and cooldowns
- Quiet hours

**Technical concepts:**

- `WorkManager` `PeriodicWorkRequest`
- Android `NotificationChannel` management
- Jetpack DataStore for preferences and cooldowns

**Testing:** Scheduling, app restart, permission denial, duplicate notifications

**Completion:** Reminders are accurate, dismissible, configurable, and infrequent.

## Milestone 7: Quality and Release

**Objective:** Prepare a polished demonstration and Android release.

**Features:**

- UI refinements
- Accessibility review
- Privacy documentation
- Screenshots and demo
- Signed release build

**Technical concepts:**

- Compose UI testing
- R8 / ProGuard shrinking
- Android APK / AAB release signing

**Testing:** Unit, integration, Compose UI, parser, privacy, and release checks

**Completion:** Stable APK or AAB, public README, and evaluation evidence are available.
