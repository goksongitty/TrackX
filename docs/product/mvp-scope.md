# MVP Scope

## Must have

- Manual expense create, edit, and delete
- Categories
- Overall monthly budget and optional category budgets
- Daily and monthly summaries, category breakdown, and remaining-budget calculation
- Local data persistence
- Immediate budget impact after saving an expense

## Should have

- Optional, notification-based transaction detection
- Review, correction, and rejection of detected candidates
- Duplicate detection
- Search and filters
- Weekly and month-over-month summaries
- Low-frequency behavioural notifications, including budget warnings, positive weekly progress, and frequent small-spend alerts
- Repeated-merchant and small-purchase insights
- Category suggestions for repeat merchants
- Local data export

## Could have

- Custom category icons
- Spending targets
- Optional data backup
- Configurable notification preferences

## Won't have in the MVP

- Account login or multi-user support
- Cloud synchronization or a backend
- Direct bank or UPI API integration
- AI spending recommendations
- Social features or advertising

## Guardrails

- Automatic detection is best-effort; manual entry remains available.
- A detected transaction is reviewable and must not silently affect the ledger.
- Notification access is optional; the MVP does not request SMS or call-log access.
- Behavioural nudges should be capped, actionable, respectful, and configurable.
- MVP processing and storage remain on-device.

Priorities are provisional and should be validated with target users. See [product requirements](product-requirements.md) and [known limitations](../project/known-limitations.md).
