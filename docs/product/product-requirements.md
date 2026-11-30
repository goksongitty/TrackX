# Product Requirements Document

**Project:** Expense Tracker 2.0
**Status:** Product baseline for validation; not a claim of user research completion
**Last reviewed:** 2026-11-29

## 1. Product summary

Expense Tracker 2.0 is a local-first Android expense tracker for college students. It aims to help students notice where money goes and understand the budget impact of spending, while reducing the effort of recording frequent small purchases.

The product combines manual expense entry, budgets, summaries, and optional best-effort transaction notification detection. Detected candidates remain under user review; detection must not silently add an expense to the confirmed ledger.

## 2. Problem statement

College students may make frequent, low-value purchases, including at campus canteens. Digital payments such as UPI can make individual purchases less noticeable, even though they accumulate into meaningful spending. Traditional expense trackers rely on retrospective manual entry, which adds friction and can leave records incomplete. Payment notifications also do not necessarily explain how a purchase changes the user's budget.

The product should make spending and its budget impact easier to understand with minimal effort, without overstating transaction-detection coverage or reducing user control.

See [problem-statement.md](problem-statement.md) for the concise problem definition.

## 3. Audience and user need

### Primary audience

College students who frequently use UPI and make small, repeated everyday purchases.

### User needs

- Record and correct expenses without a complicated bookkeeping workflow.
- Understand spending by time period and category.
- See how a purchase affects overall and category budgets.
- Recognize recurring small-purchase or merchant patterns.
- Review automatically detected data before it changes the expense ledger.
- Control notification access and reminder behavior.

These are planning needs, not yet validated findings from external user research. See [user-stories.md](user-stories.md).

## 4. Product objectives

1. Help users understand where their money goes.
2. Make the financial impact of a purchase understandable at the time it is recorded or detected.
3. Reduce avoidable manual entry without making automation a requirement.
4. Help users recognize spending patterns and develop more deliberate habits.
5. Protect privacy through local processing and explicit user control.

## 5. Value proposition

For students who want visibility into everyday spending, Expense Tracker 2.0 aims to combine a simple local expense ledger with immediate budget context and optional reviewable detection. Unlike a tracker that depends only on later manual entry, it is intended to show the impact of recorded spending promptly while keeping uncertain transactions correctable.

This value proposition is a product hypothesis and should be tested with target users.

## 6. Product experience and core journeys

### 6.1 Manual expense entry

The user enters an amount and available details, saves an expense, and sees updated spending and budget impact. Manual entry remains available whether notification detection is enabled, supported, or unavailable.

### 6.2 Detected transaction review

1. The user explicitly grants notification-listener access.
2. The app considers only eligible notifications from supported sources.
3. A parser creates a candidate when it can identify sufficient transaction information.
4. The app may show a concise local impact notification for a candidate debit, including estimated monthly or category budget impact and a tap-to-confirm action.
5. The user can review, correct, confirm, or reject the candidate.
6. Only confirmation creates or updates a confirmed ledger expense.

Candidate impact is provisional and must not be presented as a confirmed expense. Unsupported or ambiguous input should not be treated as a transaction. Complete or universal detection is not promised.

### 6.3 Budget review

The user sets an overall monthly budget and may set category budgets. The app shows consumed and remaining amounts and provides relevant warnings when configured or otherwise specified.

### 6.4 Spending analysis

The user reviews time-based totals, category breakdowns, comparisons between months, and recurring spending patterns as those capabilities are delivered.

Detailed functional requirements and use cases are maintained in the [Software Requirements Specification](../technical/software-requirements-specification.md). MVP priorities are maintained in [mvp-scope.md](mvp-scope.md).

## 7. MVP boundary

The product is planned as one local Android application for one local user and one currency. The MVP does not require an account, backend, or cloud synchronization.

### In scope

- Manual expense create, edit, and delete
- Categories
- Overall monthly and optional category budgets
- Daily, weekly, and monthly spending views as prioritized in the MVP scope
- Category breakdown and budget remaining calculations
- Immediate impact after a confirmed manual or detected expense
- Optional notification-based candidate detection, review, correction, and rejection
- Duplicate-candidate handling
- Search, filtering, comparison, and spending-pattern insights as prioritized
- Respectful and configurable local reminders as prioritized

### Out of scope for the MVP

- Account login or multiple users
- Cloud synchronization or a backend
- Direct bank or UPI API integration
- SMS or call-log permission-based detection
- AI-generated spending recommendations
- Social features or advertising

The authoritative prioritization is in [mvp-scope.md](mvp-scope.md); this summary is not a second feature-priority list.

## 8. Product principles and constraints

- **Local-first:** MVP financial data and notification processing remain on-device; no raw transaction or notification content is uploaded.
- **User control:** Notification access is optional and explained; the user can disable it or revoke permission.
- **Review before ledger update:** Detected candidates do not silently become confirmed expenses.
- **Honest automation:** Detection is best-effort and limited to tested, supported notification formats.
- **Privacy by minimization:** Avoid retaining raw notification content and avoid exposing sensitive merchant or account details in logs or lock-screen notifications.
- **Respectful intervention:** Reminders should be actionable, non-shaming, configurable, and limited to avoid notification fatigue.
- **Low complexity:** Avoid backend infrastructure and architecture layers that do not solve an MVP need.

See [system-architecture.md](../technical/system-architecture.md) and [known-limitations.md](../project/known-limitations.md) for technical constraints.

## 9. Success measures

Success measures are **TBD** until a measurement plan and user-validation approach are agreed. Potential measures to evaluate include:

- Whether users can complete manual expense entry reliably and with acceptable effort.
- Whether users understand the displayed remaining-budget and purchase-impact information.
- Detection precision and coverage for explicitly supported notification formats.
- How often users correct or reject detected candidates.
- Whether reminders are useful, dismissed, disabled, or experienced as excessive.
- Whether users continue recording expenses over time.

No numerical targets, analytics instrumentation, or data-collection approach is approved here. Any future measurement must respect the local-first privacy decision.

## 10. Assumptions and open validation

### Current assumptions

- A local application is sufficient for the initial target user.
- Notification formats vary and cannot provide complete transaction coverage.
- Manual confirmation is preferable to silently trusting ambiguous detection.
- A modest category set may meet common student needs.

### Validation questions

- Which 3-5 UPI or banking notification sources should be considered first?
- Is manual entry sufficiently quick as the reliable fallback?
- Do users want both overall and category budgets?
- Do users find an impact notification for an unconfirmed candidate helpful and understandable?
- Which currency and locale should be supported initially?
- Which reminder types are useful without becoming irritating?

Answers remain **TBD** until validated. The target sources, currency, locale, reminder rules, and measurable success thresholds are not fixed by this document.
