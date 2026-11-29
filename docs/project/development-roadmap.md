# Development Roadmap

## Milestone 1: Local Foundation

**Objective:** Create the core domain model and a usable expense ledger.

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

- Category management
- Monthly budget
- Optional category budgets
- Remaining budget calculation

**Technical concepts:**

- SQL filtering and aggregation
- Date boundaries
- StateFlow and UI state

**Testing:** Month rollover, category totals, zero-budget and missing-budget cases

**Completion:** Budgets calculate correctly and update after expense changes.

## Milestone 3: Summaries and Navigation

**Objective:** Give the user an understandable overview.

**Features:**

- Dashboard
- Daily, weekly, and monthly totals
- Category breakdown
- Month-over-month comparison
- Search and filters

**Technical concepts:**

- Compose navigation
- Chart or custom progress UI
- Derived and cached data

**Testing:** Date filtering, empty data, currency formatting

**Completion:** Core dashboard and expense list produce correct results.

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
