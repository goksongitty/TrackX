# Product Requirements

**Status:** Planning baseline; assumptions and priorities require validation with target users.

## Audience and value

The primary audience is college students who frequently use UPI for small, repeated everyday purchases and want a simple overview rather than detailed accounting. The product should explain total and category spending, remaining budget, spending patterns, and the correctness of detected transactions.

See the [problem statement](problem-statement.md) for the user problem and intended outcome.

## Core user journeys

### Manual expense entry

The user enters an amount and optional details, saves the expense, and sees its budget impact.

### Detected transaction review

When an eligible notification is available, the app parses a candidate and presents it for review. A concise local impact notification may show estimated monthly and category budget remaining and provide a tap-to-confirm action. The user can confirm, correct, or reject the candidate before it affects the expense ledger.

### Budget review

The user sets an overall monthly budget and optional category budgets, then sees consumed and remaining amounts and relevant warnings.

### Spending analysis

The user reviews daily or monthly totals, category breakdowns, and month-to-month trends.

## Product assumptions

- A local application is sufficient for the initial user segment.
- Notification text is inconsistent and cannot provide complete detection accuracy.
- Students may prefer review over silent automation.
- A small set of categories may cover common student spending; this needs validation.

## Product risks

- Notification format changes or unavailable notifications
- False detections and duplicate transactions
- Restricted Android permissions
- Misleading budget insights
- Excessive or irritating reminders

## Behavioural notification principles

- Cap non-critical nudges (a proposed limit is 1–2 per day) and apply cooldowns.
- Balance warnings with positive reinforcement.
- Respect quiet hours and allow per-category opt-out.
- Avoid guilt-inducing language; focus on actionable remaining-budget and frequency information.

Exact thresholds and limits are **TBD**.

## Validation questions

Before selecting supported sources and final priorities, validate:

1. Which 3–5 UPI or banking notification sources are most important.
2. Whether manual entry is sufficiently fast.
3. Whether category budgets are more useful than only an overall budget.
4. Whether users accept confirmation of detected transactions.
5. Preferred currency and locale.

See [user stories](user-stories.md) and [MVP scope](mvp-scope.md) for related planning artifacts.
