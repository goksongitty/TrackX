# System Architecture

**Status:** Planning baseline; implementation details and platform targets remain subject to the open decisions below.

## 1. Goals and boundaries

The MVP is one local-first Android application for one local user. It stores financial records on-device and does not require a backend, account, or network connection for core ledger use.

The architecture uses MVVM (Model-View-ViewModel) with a repository layer. This provides clear separation while remaining understandable for an individual developer. The MVP does not introduce multiple Gradle modules or a full Clean Architecture/use-case layer.

The design must preserve these product boundaries:

- Manual expense entry remains available independently of automatic detection.
- Notification access is optional and user-granted.
- A notification produces, at most, a candidate for review; it does not silently create a confirmed expense.
- Only confirmed expenses contribute to the ledger and normal spending analytics.
- Data and notification content are not uploaded by the MVP.

## 2. Component responsibilities

| Component | Responsibility |
|---|---|
| Compose UI | Renders screens, collects user input, and displays state. It does not call DAOs directly. |
| ViewModels | Handle screen actions and expose lifecycle-aware UI state. |
| Repositories | Provide application-facing operations and coordinate local persistence and platform-facing flows. |
| Room database | Stores categories, confirmed expenses, budgets, detected candidates, and merchant rules as defined in the [database design](database-design.md). |
| Domain calculations | Calculate validated spending and budget results from confirmed data; avoid embedding these rules in UI components. |
| Notification Listener | Receives notifications only when the user has granted Android notification-listener access. |
| Source-specific parser | Interprets an explicitly supported notification format and returns a candidate or an unsupported/invalid result. It does not write confirmed expenses. |
| Reminder scheduling | Uses Android notifications and, if adopted for the reminder milestone, WorkManager and DataStore for scheduling and preferences. |

Keep the initial implementation in a single Android app module with the package boundaries described in [planned project structure](project-structure.md). Add layers only when they solve a demonstrated need.

## 3. Component and data-flow diagram

```mermaid
flowchart LR
    UI[Compose UI] --> VM[ViewModels]
    VM --> REP[Repositories]
    REP --> DB[(Room Database)]
    REP --> CALC[Domain calculations]
    CALC --> REP

    SYS[Android notification system] --> LISTENER[Notification Listener]
    LISTENER --> PARSER[Supported-source parser]
    PARSER --> DETREP[Detection repository]
    DETREP --> DB
    VM --> DETREP

    REP --> REM[Reminder scheduling]
    REM --> OSNOTIF[Android notifications]
```

### Manual expense flow

Compose screen -> ViewModel -> expense repository -> Room -> updated UI state.

After save, the app calculates impact from the confirmed ledger and the applicable budget. Editing or deleting an expense causes affected totals to be recalculated.

### Detected transaction flow

Android notification system -> notification listener -> supported-source parser -> detection repository -> pending candidate in Room -> review UI.

If the user confirms a candidate, the application writes the confirmed expense and updates the candidate's status consistently in one database transaction. A candidate may be corrected or rejected before confirmation. Candidate impact is provisional and is not included in confirmed-ledger analytics.

Detailed source eligibility, parsing, validation, confidence, deduplication, and parser test rules belong in the separate transaction detection workflow, which is not yet finalized.

### Budget and analytics flow

Expense repository -> domain calculations over confirmed expenses and configured budgets -> ViewModel state -> Compose UI.

Candidate impact, when shown, is calculated separately and identified as an estimate; it does not change stored ledger totals or budget history.

### Reminder flow

When behavioural reminders are implemented, reminder rules read permitted local budget and expense summaries, respect user preferences, and schedule an Android notification. WorkManager and DataStore are planned for the later reminder milestone, not required for the initial expense-ledger milestone.

## 4. Persistence and source-of-truth rules

- Room is the source of truth for confirmed expenses, categories, budgets, detection candidates, and merchant rules.
- DataStore is intended for simple preferences such as quiet hours, reminder settings, and cooldown metadata; it is not a financial ledger.
- The database entity and relationship definitions are maintained in [database-design.md](database-design.md).
- A pending candidate is distinct from an expense. It must not be counted in normal totals or budgets until confirmed.
- Confirming a detection must prevent the same candidate from creating multiple expenses.
- Financial values should use integer minor units or another decimal-safe representation, as recorded in the database design and technical decisions.

## 5. Permission and failure behavior

- Ask for notification-listener access only when the user chooses to enable detection, and explain its purpose first.
- If access is missing or revoked, keep manual entry and existing ledger operations available and stop further notification processing.
- Ignore sources and formats not explicitly supported.
- If a notification is malformed, incomplete, or ambiguous, do not create a confirmed expense. Any candidate-handling detail belongs in the detection workflow.
- If local persistence fails, surface an actionable error; do not report a candidate or expense as saved when the write failed.
- Do not log raw notification text, account details, merchant names, or sensitive amounts.

Exact parser failure categories and user messages remain **TBD** for the detection workflow.

## 6. Privacy and security

- Keep MVP financial data and notification parsing on-device.
- Use Android application sandboxing and avoid unnecessary permissions.
- Do not upload raw transaction or notification content.
- Keep lock-screen notification content generic enough to avoid exposing merchant or account details.
- Do not include sensitive transaction data in diagnostics or crash logs.
- Database encryption, Android Keystore use, and backup behavior require evaluation before being selected; they are not established implementation decisions.
- User-requested export, if included, is handled as an explicit local operation; format and included data are **TBD**.

## 7. Technology references

The selected and planned technologies, alternatives, dependency timing, and version compatibility are documented in [technology-stack.md](technology-stack.md). Confirmed choices and unresolved decisions are listed in [technical-decisions.md](technical-decisions.md).

## 8. Scalability boundaries

The initial architecture targets:

- One local user
- One currency
- One primary category per expense, subject to the category requirement decision
- One app process and one Android app module
- Moderate personal transaction volume
- Offline ledger use

Cloud synchronization, multiple users, direct banking APIs, and additional modules require a separate product and architecture review; they are not implicit extension points for the MVP.

## 9. Open decisions

- Android application ID / Kotlin namespace and supported SDK range
- Supported notification sources and exact parsing workflow
- Category-required versus uncategorized expense behavior
- Currency, locale, and reporting time-zone rules
- Exact reminder scheduling and user-preference behavior
- Encryption-at-rest and backup policy

See [technical decisions](technical-decisions.md) for the current decision register and [known limitations](../project/known-limitations.md) for platform constraints.
