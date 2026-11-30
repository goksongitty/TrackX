# Database Design

**Status:** Planning baseline for the local-first MVP  
**Storage:** Room over SQLite  
**Scope:** One local user and one configured currency; currency code and reporting rules remain TBD.

This design records confirmed product decisions and keeps unresolved data behavior visible. It does not define Room annotations, migrations, or parser implementation.

## 1. Data conventions

- IDs are generated `Long` primary keys unless otherwise noted.
- Monetary amounts are positive integer minor units (for example paise or cents), stored as `Long`; floating-point values are not used for money.
- The app supports one currency at a time in the MVP. Store a currency code with monetary records where specified; the selected currency is **TBD**.
- Date/time fields represent timestamps or calendar dates as indicated. Room converters and reporting time-zone semantics are **TBD**.
- Foreign keys must preserve referential integrity.
- Pending detected candidates are separate from confirmed expenses and do not contribute to expense totals or budgets.

## 2. Entities

### 2.1 Category

Stores categories available for classifying expenses.

| Field | Type | Nullability | Constraint / meaning |
|---|---|---|---|
| `id` | Long | Required | Primary key |
| `name` | String | Required | Unique among active categories |
| `iconKey` | String | Optional | App-defined icon identifier |
| `isArchived` | Boolean | Required | Defaults to `false`; archived categories are unavailable for new selection but remain available for historical references |
| `createdAt` | Timestamp | Required | Creation time |

Category archival preserves historical expense and budget references. Whether and when a category may be physically deleted is **TBD**; do not cascade-delete historical expenses.

### 2.2 Expense

Stores a confirmed expense. The planning decision is that each expense has exactly one category.

| Field | Type | Nullability | Constraint / meaning |
|---|---|---|---|
| `id` | Long | Required | Primary key |
| `amountMinor` | Long | Required | Greater than zero |
| `currencyCode` | String | Required | ISO currency code; selected MVP currency is **TBD** |
| `occurredAt` | Timestamp | Required | Time the expense occurred |
| `categoryId` | Long | Required | Foreign key to `Category.id` |
| `merchantName` | String | Optional | Merchant or payee display name |
| `note` | String | Optional | User-provided note |
| `sourceType` | Enum | Required | `MANUAL` or `DETECTED` |
| `detectionId` | Long | Optional | Foreign key to `DetectedTransaction.id`; present for an expense confirmed from a candidate |
| `createdAt` | Timestamp | Required | Record creation time |
| `updatedAt` | Timestamp | Required | Last edit time |

For a manual expense, `sourceType` is `MANUAL` and `detectionId` is null. For an expense created by confirming a detection, `sourceType` is `DETECTED` and `detectionId` identifies that candidate. These states must remain consistent.

### 2.3 Budget

Stores one overall monthly budget or one monthly budget for a category.

| Field | Type | Nullability | Constraint / meaning |
|---|---|---|---|
| `id` | Long | Required | Primary key |
| `periodType` | Enum | Required | `MONTHLY` for the MVP |
| `periodStart` | Date | Required | Calendar date identifying the month; date/time-zone interpretation is **TBD** |
| `limitMinor` | Long | Required | Greater than zero |
| `categoryId` | Long | Optional | Foreign key to `Category.id`; null means overall monthly budget |
| `createdAt` | Timestamp | Required | Record creation time |
| `updatedAt` | Timestamp | Required | Last edit time |

Logical uniqueness:

- At most one overall monthly budget for a given month (`categoryId` is null).
- At most one category budget for a given category and month.

The database implementation must enforce both cases, including the null-category case; exact Room/SQLite index strategy depends on the selected minimum Android/SQLite compatibility.

### 2.4 DetectedTransaction

Stores a candidate parsed from an eligible notification and awaiting user review.

| Field | Type | Nullability | Constraint / meaning |
|---|---|---|---|
| `id` | Long | Required | Primary key |
| `sourcePackage` | String | Required | Android package identifier of the notification source |
| `amountMinor` | Long | Optional | Parsed positive candidate amount in minor units |
| `currencyCode` | String | Optional | Parsed or configured currency code |
| `detectedAt` | Timestamp | Required | Time the notification was received |
| `merchantName` | String | Optional | Parsed display name |
| `transactionType` | Enum | Required | `DEBIT`, `CREDIT`, or `UNKNOWN` |
| `confidence` | Enum | Required | `HIGH`, `MEDIUM`, or `LOW`; scoring rules are defined in the detection workflow |
| `status` | Enum | Required | `PENDING`, `APPROVED`, `REJECTED`, or `DUPLICATE` |
| `parserVersion` | String | Required | Version identifier for the parser that produced the candidate |
| `deduplicationKey` | String | Optional | Derived from normalized parsed fields only; never raw notification text |
| `createdAt` | Timestamp | Required | Record creation time |

The exact fields used to derive the key, comparison window, and key retention are **TBD** in the transaction detection workflow. No raw notification text or hash of raw notification text is stored by this model.

### 2.5 MerchantRule

Stores a user-approved category preference for a repeat merchant.

| Field | Type | Nullability | Constraint / meaning |
|---|---|---|---|
| `id` | Long | Required | Primary key |
| `normalizedMerchant` | String | Required | Normalized merchant key, unique |
| `categoryId` | Long | Required | Foreign key to `Category.id` |
| `updatedAt` | Timestamp | Required | Last change time |

Merchant rules support suggestions; they do not silently override the user's category selection. Normalization and conflict behavior are **TBD**.

## 3. Relationships and cardinality

- One category can be referenced by many expenses.
- One category can have many category budgets.
- One category can have many merchant rules.
- One detected transaction can produce zero or one confirmed expense.
- A confirmed detected expense references one detected transaction; a manual expense references none.
- An overall monthly budget has no category; a category budget references exactly one category.

## 4. Entity-relationship diagram

```mermaid
erDiagram
    CATEGORY ||--o{ EXPENSE : categorizes
    CATEGORY ||--o{ BUDGET : limits
    CATEGORY ||--o{ MERCHANT_RULE : suggests
    DETECTED_TRANSACTION o|--o| EXPENSE : may_produce

    CATEGORY {
        long id PK
        string name
        string iconKey
        boolean isArchived
        timestamp createdAt
    }

    EXPENSE {
        long id PK
        long amountMinor
        string currencyCode
        timestamp occurredAt
        long categoryId FK
        string merchantName
        string note
        enum sourceType
        long detectionId FK_UQ
        timestamp createdAt
        timestamp updatedAt
    }

    BUDGET {
        long id PK
        enum periodType
        date periodStart
        long limitMinor
        long categoryId FK_NULLABLE
        timestamp createdAt
        timestamp updatedAt
    }

    DETECTED_TRANSACTION {
        long id PK
        string sourcePackage
        long amountMinor
        string currencyCode
        timestamp detectedAt
        string merchantName
        enum transactionType
        enum confidence
        enum status
        string parserVersion
        string deduplicationKey
        timestamp createdAt
    }

    MERCHANT_RULE {
        long id PK
        string normalizedMerchant UK
        long categoryId FK
        timestamp updatedAt
    }
```

`FK_UQ` indicates that the optional expense detection foreign key must be unique, so one detection cannot create multiple expenses. `FK_NULLABLE` indicates that an overall budget has no category.

## 5. Integrity and index requirements

- Reject expense and budget amounts less than or equal to zero.
- Require exactly one valid category for every expense.
- Keep category identity stable for historical expenses; do not cascade-delete referenced categories. The existing `isArchived` field supports archival, while physical deletion policy remains **TBD**.
- Active category names are unique. Whether an archived category's name may be reused is **TBD**.
- Enforce logical uniqueness for overall monthly budgets and category/month budgets.
- Enforce a unique optional `Expense.detectionId`.
- Ensure detected-expense source type and detection reference are consistent.
- Detection approval must atomically create the expense and set the candidate status to `APPROVED`.
- A rejected or pending candidate must not be linked to a confirmed expense.
- Add indexes for common access paths: expenses by occurrence time, expenses by category and occurrence time, pending detections by status/time, and merchant rules by normalized merchant.
- Use schema migrations that preserve existing user data once the app is released.

The active-category uniqueness and monthly-budget uniqueness implementations must be verified against the selected Room, SQLite, and minimum Android versions.

## 6. User and preference storage

There is no `User` entity because the MVP supports one local user. Preferences such as reminder settings, quiet hours, and cooldown metadata are planned for Jetpack DataStore rather than the financial ledger.

## 7. Open decisions and implementation notes

- Selected currency code and locale
- Timestamp storage representation and reporting time zone
- Month boundary and week-start rules
- Exact category archive and physical-delete behavior
- Whether archived category names may be reused
- Candidate retention and deduplication-key algorithm/window
- Credit, refund, reversal, and pending-payment treatment
- Room converters, index definitions, and migrations at project generation
- Database encryption and backup policy

See [technical decisions](technical-decisions.md) for the wider decision register and the future transaction detection workflow for parser and deduplication behavior.
