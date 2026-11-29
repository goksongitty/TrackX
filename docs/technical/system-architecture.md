# System Architecture

## 1. Architectural Style

The MVP uses MVVM (Model-View-ViewModel) with a repository layer.

- **Compose UI:** Renders screens and captures user input.
- **ViewModels:** Prepare UI state and handle user actions.
- **Repositories:** Coordinate database and device integrations.
- **Room:** Persists expenses, categories, budgets, and detection records.
- **Platform services:** Process notifications and schedule local reminders.

This is preferable to Clean Architecture for the first release because it provides separation without a large number of boilerplate classes.

## 2. Component Diagram

```mermaid
flowchart LR
    UI[Compose Screens] --> VM[ViewModels]
    VM --> REP[Repositories]
    REP --> ROOM[(Room Database)]
    REP --> DET[Transaction Detection Service]
    DET --> NLP[Notification Listener]
    NLP --> PAR[UPI Notification Parser]
    PAR --> DET
    DET --> REVIEW[Detection Review UI]
    REP --> ANAL[Analytics Service]
    REP --> NOTIF[Notification Scheduler]
```

## 3. Transaction Detection Pipeline

```mermaid
flowchart TD
    N[Eligible Android Notification] --> V[Source and Content Validation]
    V --> P[Source-Specific Parser]
    P --> C{Required fields found?}
    C -->|No| I[Ignore or mark unsupported]
    C -->|Yes| D[Duplicate Check]
    D -->|Duplicate candidate| R[Flag for Review]
    D -->|No duplicate| S[Store Pending Detection]
    S --> U[User Reviews and Confirms]
    U --> E[Create Expense]
```

## 4. Technology choices

See [technology stack](technology-stack.md) for selected technologies, alternatives, dependency timing, and version compatibility. See [technical decisions](technical-decisions.md) for confirmed choices and unresolved items.

## 5. Data Flow

### Manual entry

Compose screen -> ViewModel -> Expense repository -> Room transaction -> updated UI state.

### Detected entry

Notification listener -> parser -> pending detection repository -> Room -> review screen -> confirmed expense -> analytics recalculation.

### Budget calculation

Expense repository -> date/category filtering -> analytics calculation -> ViewModel state -> Compose UI.

## 6. Notification Handling

Notification access is optional and must be treated as a separate, explicit feature. The application should:

- Request access only when the user selects detection setup
- Explain why access is needed
- Ignore packages without a known supported format
- Store parser outcomes, not raw notification content
- Permit immediate disablement
- Keep impact and reminder notifications generic enough on lock screens to avoid exposing sensitive merchant or account details

## 7. Security and Privacy

- Store local financial data in the application database
- Use Android app sandboxing
- Avoid logging amounts, merchant names, account details, or notification text
- Encrypting at rest should be considered once Android Keystore (hardware-backed key storage) and backup behaviour are evaluated.
- Prevent database export of sensitive data unless the user requests it
- Include a clear privacy and permission explanation

## 8. Scalability Boundaries

The architecture may initially support:

- One local user
- One currency
- One primary category per expense
- One app process
- Moderate transaction volume

Cloud synchronization or multi-device support should require a separate architecture revision rather than being added as an MVP flag.
