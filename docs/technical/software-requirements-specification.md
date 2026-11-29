# Software Requirements Specification

## 1. Scope

Expense Tracker 2.0 is an Android application for recording personal expenses, setting budgets, reviewing automatically detected transactions, and understanding spending patterns.

The MVP is local-first and does not require a backend, account system, or internet connection.

## 2. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The user can create an expense with amount and date. |
| FR-02 | The user can assign one category to an expense. |
| FR-03 | The user can optionally enter a merchant and note. |
| FR-04 | The user can edit or delete an expense. |
| FR-05 | The user can search expenses by merchant or note. |
| FR-06 | The user can filter expenses by date range and category. |
| FR-07 | The user can create, edit, or delete categories. |
| FR-08 | The user can set a monthly budget. |
| FR-09 | The user can set an optional budget for each category. |
| FR-10 | The application calculates remaining monthly and category budgets. |
| FR-11 | The application displays daily, weekly, and monthly totals. |
| FR-12 | The application displays category-wise totals and percentages. |
| FR-13 | Eligible notifications can create a pending detected transaction. |
| FR-14 | The user can approve, edit, or reject detected transactions. |
| FR-15 | Duplicate candidates are flagged for review. |
| FR-16 | After saving a transaction (or upon detecting a candidate debit), the application shows immediate impact: monthly budget % consumed, category spend this month, remaining budget, and whether spending frequency is higher than usual. |
| FR-17 | The application can schedule local budget reminders. |
| FR-18 | The user can revoke notification access and disable detection. |
| FR-19 | The application displays month-over-month spending comparisons. |
| FR-20 | The application highlights recurring or frequent small-purchase patterns (e.g., repeated daily spend in a category or merchant). |
| FR-21 | The application suggests a category for repeat merchants based on prior confirmed expenses. |

## 3. Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-01 | Normal expense operations must respond in under one second on typical mid-range devices. |
| NFR-02 | The database must remain accessible without internet connectivity. |
| NFR-03 | Financial values must use integer minor units (e.g., paise/cents stored as Long) or decimal-safe database types to avoid floating-point rounding errors. |
| NFR-04 | Detection must not modify the expense ledger without explicit or previously selected confirmation rules. |
| NFR-05 | Notification-listener data must not leave the device in the MVP. |
| NFR-06 | Parsing failures must be logged locally as non-sensitive status information or discarded. |
| NFR-07 | The UI must remain readable at common phone screen sizes and supported accessibility text sizes. |
| NFR-08 | Sensitive notification text must not appear in crash reports or debug logs. |
| NFR-09 | Database operations must support recovery after application restarts. |
| NFR-10 | Background processing must avoid excessive wake-ups and battery use. |

User needs are documented separately in [product user stories](../product/user-stories.md).

## 4. Use Cases

### UC-01: Add Expense

**Precondition:** The application is open.

**Main flow:** Enter amount, date, category, merchant, and note; save; view immediate impact.

**Alternate flow:** Cancel incomplete or invalid entry.
**Postcondition:** A confirmed expense is stored.

### UC-02: Detect and Review Transaction

**Precondition:** Notification-listener access is granted.

**Main flow:** Receive notification, parse candidate fields, store detection record, direct user to review, and save confirmed expense.

**Alternate flow:** Reject ambiguous or duplicate candidate.
**Postcondition:** No detected record affects spending until review or approved automation is provided.

### UC-03: Set Budget

**Precondition:** Categories and expenses may already exist.

**Main flow:** Set monthly and category limits; validate positive values; save.
**Postcondition:** Summary and reminder calculations use the new limits.

## 5. Acceptance Criteria

- Invalid zero or negative expense values are rejected.
- An expense remains associated with exactly one primary category.
- Budget calculations never expose a negative saved database value.
- A detected transaction is not automatically inserted into the expense ledger in the MVP.
- Duplicate candidates require visible disambiguation.
- Notification access can be revoked without corrupting existing local records.
