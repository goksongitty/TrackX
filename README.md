# Expense Tracker 2.0

An Android expense tracker planned to help college students understand and improve their spending through low-friction recording, budgets, and immediate financial context.

## Problem

Frequent small digital purchases can be easy to overlook and add up. Manual expense trackers depend on users remembering to record spending, while payment notifications do not usually show how a purchase affects the user's budget. See the [problem statement](docs/product/problem-statement.md).

## Product objectives

- Make it easier to understand where money goes.
- Show the budget impact of a purchase.
- Reduce data entry where safe, while retaining manual entry and user review.
- Encourage sustainable spending habits without excessive or shaming notifications.
- Keep MVP financial data on the device.

## Planned features

- Manual expense entry and editing
- Categories, monthly and category budgets
- Spending summaries, comparisons, and recurring-pattern insights
- Optional transaction-notification detection with review and correction
- Local, configurable budget and habit reminders

See the [MVP scope](docs/product/mvp-scope.md) for the planned first-release boundary and exclusions.

## Technology

The planned stack is Kotlin, Jetpack Compose, MVVM with a repository layer, Room, and Android platform notification APIs. WorkManager and DataStore are planned for later reminder and preference work. No backend is planned for the MVP. Details and undecided choices are in the [technology stack](docs/technical/technology-stack.md) and [technical decisions](docs/technical/technical-decisions.md).

## Project status

**Foundation and environment setup.** Product planning and core Android SDK setup are complete. The Android application module and source code have not yet been created.

## Repository map

- [Product documentation](docs/product/)
- [Technical documentation](docs/technical/)
- [Project plan and testing](docs/project/)
- [Planned source and resource layout](docs/technical/project-structure.md)
- [Contribution guide](CONTRIBUTING.md)
- [MIT license](LICENSE)
- [Combined project plan](docs/Expense-Tracker-2.0-Project-Plan.docx)

## Setup

### Prerequisites

- Android Studio (installed locally; use its bundled JDK when building)
- Android SDK Platform 36 and Build-Tools 36.0.0
- Android SDK Platform-Tools 37.0.3
- Git

### Application setup

The Android project and Gradle wrapper have not been generated yet. This section will be updated with project-specific import, build, and test instructions when the first application milestone begins. Do not copy machine-specific SDK paths into the repository.

## Development

Read [CONTRIBUTING.md](CONTRIBUTING.md) before proposing changes. Use focused branches and Conventional Commit messages. Keep product and architecture decisions documented; do not add backend services, analytics, or extra permissions without review.

## Privacy and platform limitations

Notification access is optional and user-granted. Android notifications vary by payment app and bank, so complete automatic detection cannot be guaranteed. The MVP will not request SMS or call-log access and will not upload raw notification or transaction content.
