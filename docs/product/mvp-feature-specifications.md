# MVP Feature Specifications

**Status:** Draft for review  
**Source of priorities:** [MVP scope](mvp-scope.md)  
**Related formal requirements:** [Software Requirements Specification](../technical/software-requirements-specification.md)

This document defines user-visible behavior and acceptance checks for the currently scoped features. It does not change their priority or introduce an implementation architecture. Exact choices not established in the planning documents are marked **TBD**.

## 1. Terms

- **Expense:** A confirmed ledger record that contributes to spending totals and budgets.
- **Detected candidate:** A transaction parsed from an eligible notification, awaiting user review. It is not an expense until confirmed.
- **Period:** A user-visible reporting interval. Calendar boundary and time-zone handling require confirmation; see [Open behavior](#10-open-behavior).

## 2. Must have

### 2.1 Manual expense ledger

The user can create, view, edit, and delete an expense. Amount and date are required. Merchant and note are optional. An expense can be assigned a category according to the agreed database model.

**Acceptance checks**

- A valid expense can be saved and appears in the ledger.
- Saved expenses remain available after the app is closed and reopened.
- The user can edit and delete an expense, and the ledger reflects the change.
- Zero, negative, missing, or otherwise invalid amounts are rejected with a clear validation message.
- Changing or deleting an expense updates any affected spending totals.
- The expense amount is represented without binary floating-point rounding error.

Category requirement and deletion behavior remain subject to the open items in Section 10.

### 2.2 Categories

The user can organize expenses into categories. Category-management operations are listed in the SRS; whether categories are user-created, predefined, editable, or archivable must follow the final category lifecycle decision.

**Acceptance checks**

- The user can associate an expense with a category.
- Category names cannot create ambiguous duplicate active categories.
- Existing expenses remain valid when a category is no longer available for new expenses.
- Category changes are reflected in category totals.

Exact default categories and rename/archive/delete behavior are **TBD**.

### 2.3 Monthly and category budgets

The user can set an overall monthly budget and may set a budget for a category. The app calculates spending against the relevant confirmed expenses and shows the remaining amount.

**Acceptance checks**

- The user can save a positive overall monthly budget.
- The user can save a positive category budget for a category and month.
- A budget summary distinguishes the configured limit, spending counted toward it, and remaining amount.
- Editing or deleting a confirmed expense recalculates affected budget summaries.
- A missing budget is represented as not configured, not as a zero limit.
- A budget overrun is not hidden; exact display semantics for negative remaining amounts are **TBD**.

### 2.4 Spending summaries

The user can view the daily and monthly totals, category breakdown, and remaining-budget calculation required for the Must-have scope.

**Acceptance checks**

- Totals include confirmed expenses in the selected reporting interval.
- Category totals reconcile to the expenses counted in the same interval.
- Empty intervals show an explicit empty or zero-spend state.
- Editing or deleting an expense updates affected summaries.

Weekly totals and month-over-month comparisons are Should-have features; see Section 3.

### 2.5 Immediate impact after confirmed expense

After a manual expense is saved, the user sees the updated spending and budget context for the affected period and category.

**Acceptance checks**

- The displayed impact reflects the saved expense and current confirmed ledger.
- If no relevant budget is configured, the app does not imply a remaining budget.
- Correcting or deleting the expense refreshes the displayed impact.

The exact set and presentation of impact metrics are **TBD**; candidate-debit metrics are addressed separately in Section 3.1.

### 2.6 Local persistence and privacy

Expense and budget data are stored on-device in the MVP. Core ledger use must not require a network connection.

**Acceptance checks**

- The ledger can be viewed and edited while offline.
- The app does not upload raw notification or transaction content.
- Sensitive amounts, merchant details, account details, and notification text are not written to diagnostic logs.

## 3. Should have

### 3.1 Optional notification-based detection and review

With explicit user-granted notification-listener access, the app may process eligible notifications from supported sources. A parsed result is a detected candidate, not a confirmed expense. The user can review, correct, confirm, or reject it.

For a candidate debit, a concise local impact notification may show the candidate's estimated monthly and category impact and a tap-to-confirm action. Candidate calculations are provisional and must not silently change the confirmed ledger. Unavailable or uncertain fields must not be represented as known values.

**Acceptance checks**

- Detection is disabled unless notification access is explicitly granted.
- The app processes only sources and formats it has chosen to support.
- Unsupported or insufficiently understood notifications do not become expenses.
- A candidate is visibly distinguishable from a confirmed expense.
- Confirming a candidate creates no more than one linked expense.
- Editing or rejecting a candidate does not create a confirmed expense.
- Revoking notification access stops further detection and does not corrupt existing local data.
- Candidate-impact notifications, when used, are clearly provisional and do not claim ledger confirmation.

Supported sources, parser rules, confidence handling, and deduplication behavior belong in a separate transaction detection and parsing workflow, which is not yet created or finalized.

### 3.2 Duplicate candidate handling

The app flags a candidate that may represent a transaction already detected or recorded, and gives the user a review path rather than silently discarding or duplicating it.

**Acceptance checks**

- A candidate identified as a possible duplicate is visibly flagged.
- The user can distinguish a possible duplicate from a confirmed duplicate.
- A duplicate candidate cannot create a second expense without an explicit user decision.

Matching fields, time windows, and false-positive handling are **TBD** in the detection workflow.

### 3.3 Search and filters

The user can search expenses by merchant or note and filter by date range and category.

**Acceptance checks**

- Search results match the supported searchable fields.
- Date and category filters can be applied and cleared.
- An empty result state is shown when no expense matches.
- Search and filters do not alter the underlying expense records.

Case, accent, and partial-match semantics are **TBD**.

### 3.4 Weekly and month-over-month summaries

The user can review weekly totals and compare spending between months.

**Acceptance checks**

- Compared values use clearly identified and equivalent reporting periods.
- Empty periods are represented explicitly.
- A comparison does not imply a trend when there is insufficient data.

Week start day, incomplete-current-period comparison, and exact comparison presentation are **TBD**.

### 3.5 Behavioural reminders and spending-pattern insights

The app may provide budget warnings, positive weekly progress, frequent-small-spend alerts, and repeated-merchant or small-purchase insights. Reminders must be actionable, respectful, configurable, and low-frequency. A proposed cap of 1-2 non-critical nudges per day is a planning suggestion, not a finalized threshold.

**Acceptance checks**

- A reminder is based on available, confirmed data and a user-relevant rule.
- Reminder wording is non-shaming and does not expose sensitive details on the lock screen.
- The user can dismiss or disable reminders.
- The system respects quiet hours and cooldowns when those preferences are implemented.
- Repeated-spending insights describe observed patterns and do not claim causation.

Thresholds, time windows, quiet hours, daily cap, per-category opt-out, and pattern definitions remain **TBD**.

### 3.6 Repeat-merchant category suggestion

When a merchant has a category associated with prior confirmed expenses, the app may suggest that category for a new manual or reviewed expense.

**Acceptance checks**

- A suggestion is visibly a suggestion, not an automatic category change.
- The user can accept or change the suggested category.
- Suggestions are based on confirmed user records, not unreviewed candidates.

Merchant normalization and behavior when prior records disagree are **TBD**.

### 3.7 Local data export

The user may export expense data in a simple local format.

**Acceptance checks**

- Export is initiated by the user.
- The app identifies the exported content and destination using the platform's user-facing file-sharing/save flow.
- Export does not transmit data to an app-operated backend.

Format, included fields, and whether notes or detected-source metadata are included are **TBD**.

## 4. Could have

The following are optional and should not block the core MVP:

- Custom category icons
- Spending targets
- Optional data backup
- Configurable notification preferences

Backup must not imply cloud synchronization unless separately approved.

## 5. Won't have in the MVP

- Account login or multiple-user support
- Cloud synchronization or a backend
- Direct bank or UPI API integration
- SMS or call-log permission-based detection
- AI spending recommendations
- Social features or advertising

## 6. Shared behavior and data rules

- Only confirmed expenses contribute to ledger totals and budgets.
- Pending detections are stored and presented separately from confirmed expenses.
- Amount storage must avoid floating-point rounding errors.
- Data operations must work offline.
- Notification access is optional and revocable.
- Detection and reminders must not expose raw financial or notification content in logs or lock-screen previews.

## 7. Priority and delivery note

Must/Should/Could/Won't priorities above reproduce the current [MVP scope](mvp-scope.md). They remain provisional pending user validation. This document does not move a feature between priorities or make all MVP features part of the first development milestone.

## 8. Related documents

- [Product Requirements Document](product-requirements.md)
- [MVP scope and priority summary](mvp-scope.md)
- [Software Requirements Specification](../technical/software-requirements-specification.md)
- [Database design](../technical/database-design.md)
- [Development roadmap](../project/development-roadmap.md)
- [Testing strategy](../project/testing-strategy.md)
- Transaction detection workflow: **not yet created**

## 9. Future changes

If a requirement changes, update its priority and acceptance checks here, then align the SRS, database design, roadmap, and testing strategy. Do not silently convert a TBD into a product decision.

## 10. Open behavior

The following details are intentionally unresolved; they must not be inferred from this specification:

- Whether every expense must have a category or an uncategorized state is allowed
- Initial/default category set and category create, rename, archive, or delete behavior
- Exact time-zone and calendar-boundary rules for day, week, and month
- Exact manual-entry impact metrics and how spending frequency is defined
- Whether and how to show a negative remaining-budget amount after overspending
- Candidate transaction confidence levels, required fields, and ambiguous-candidate policy
- Duplicate matching fields, thresholds, and time window
- Supported notification sources and initial parser formats
- Reminder thresholds, cooldowns, quiet hours, daily cap, and user controls
- Repeat-merchant normalization and suggestion behavior when evidence conflicts
- Export format and included data
- Currency and locale
