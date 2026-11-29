# Database Design

## 1. Entity Summary

### Category

Stores user-visible spending categories.

| Field | Type | Key / Constraint |
|---|---:|---|
| id | Long | Primary key |
| name | String | Required, unique |
| iconKey | String | Optional |
| isArchived | Boolean | Default false |
| createdAt | Timestamp | Required |

### Expense

Stores confirmed transactions.

| Field | Type | Key / Constraint |
|---|---:|---|
| id | Long | Primary key |
| amountMinor | Long | Required, greater than zero |
| currencyCode | String | Required |
| occurredAt | Timestamp | Required |
| categoryId | Long | Foreign key, required |
| merchantName | String | Optional |
| note | String | Optional |
| sourceType | Enum | MANUAL or DETECTED |
| detectionId | Long | Foreign key, optional |
| createdAt | Timestamp | Required |
| updatedAt | Timestamp | Required |

### Budget

Stores a period budget.

| Field | Type | Key / Constraint |
|---|---:|---|
| id | Long | Primary key |
| periodType | Enum | MONTHLY |
| periodStart | Date | Required |
| limitMinor | Long | Required, greater than zero |
| categoryId | Long | Optional category |
| createdAt | Timestamp | Required |
| updatedAt | Timestamp | Required |

Category-specific and monthly budgets should use the same entity. A null `categoryId` represents the overall monthly budget.

### DetectedTransaction

Stores candidate transaction data requiring review.

| Field | Type | Key / Constraint |
|---|---:|---|
| id | Long | Primary key |
| sourcePackage | String | Required |
| amountMinor | Long | Optional |
| currencyCode | String | Optional |
| detectedAt | Timestamp | Required |
| merchantName | String | Optional |
| transactionType | Enum | DEBIT, CREDIT, or UNKNOWN |
| confidence | Enum | HIGH, MEDIUM, or LOW |
| status | Enum | PENDING, APPROVED, REJECTED, DUPLICATE |
| parserVersion | String | Required |
| rawFingerprint | String | Optional hashed fingerprint |
| createdAt | Timestamp | Required |

Raw notification text should not be retained after parsing unless there is a documented, user-approved need.

### MerchantRule

Remembers the user's preferred category for repeat merchants to minimize manual input.

| Field | Type | Key / Constraint |
|---|---:|---|
| id | Long | Primary key |
| normalizedMerchant | String | Required, unique |
| categoryId | Long | Foreign key, required |
| updatedAt | Timestamp | Required |

> **Note on `User` entity:** A `User` table is intentionally omitted because the MVP supports a single local user. User preferences, quiet hours, and notification cooldown timestamps are stored in Jetpack DataStore.

## 2. Relationships

- One category can have many expenses.
- One category can have many category budgets.
- One category can have many merchant rules.
- One detected transaction can produce at most one confirmed expense.
- One expense may reference a detected transaction.
- A monthly budget has no category.

## 3. ER Diagram

```mermaid
erDiagram
    CATEGORY ||--o{ EXPENSE : contains
    CATEGORY ||--o{ BUDGET : limits
    CATEGORY ||--o{ MERCHANT_RULE : maps
    DETECTED_TRANSACTION o|--o| EXPENSE : produces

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
        long detectionId FK
        timestamp createdAt
        timestamp updatedAt
    }

    BUDGET {
        long id PK
        enum periodType
        date periodStart
        long limitMinor
        long categoryId FK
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
        string rawFingerprint
        timestamp createdAt
    }

    MERCHANT_RULE {
        long id PK
        string normalizedMerchant
        long categoryId FK
        timestamp updatedAt
    }
```

## 4. Integrity Rules

- Expense amount must be positive.
- Category names must be unique among active categories.
- A category budget must reference an existing active or archived category.
- One monthly budget exists per month.
- One category budget exists per category per month.
- Detection approval must be transactional: create the expense and update detection status together.
- Database migrations must preserve existing expense and category records.
