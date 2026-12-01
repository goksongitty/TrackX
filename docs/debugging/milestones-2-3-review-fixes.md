# Milestones 2 and 3 debugging review

## Findings and fixes

1. **Expense date picker:** The picker is a sibling of the expense form dialog, not nested in the category dropdown. Its date is converted using UTC picker keys and saved as the corresponding device-local calendar date.
2. **Date filter chips:** Date filters are individual `LazyRow` items with spacing, so filters scroll and arrange horizontally alongside category filters.
3. **Default categories:** Initialization runs at navigation startup, independent of the selected destination. It checks the stored category flow first, preserves any existing user categories, and surfaces insertion failures in a snackbar.
4. **Timezone handling:** Expense `occurredAt` values remain local-midnight epoch timestamps. Budget keys remain UTC month-start timestamps for stored-record compatibility; their calendar month comes from the device-local date, and expense totals use that month's local boundaries.
5. **Month rollover:** Dashboard summaries, expense date filters, and Manage budget periods refresh on app resume and at a foreground month boundary.
6. **Amount validation:** Parsing accepts digits with an optional one- or two-digit decimal fraction; scientific notation, negative values, alphabetic input, malformed decimals, and precision beyond two places are rejected. Zero remains invalid.

## Milestone 3 integration

Milestone 3 adds Dashboard, Expenses, and Manage destinations, feature ViewModels, shared navigation, and `AppContainer`. The replaced Milestone 2 `ExpenseScreen`, `ExpenseViewModel`, and their test were removed. The expanded Milestone 3 development roadmap is retained.

## Verification

- `.\gradlew.bat testDebugUnitTest assembleDebug` - passed after merge conflict resolution.
- Timezone tests cover local month boundaries and category totals; Milestone 3 tests cover analytics, dashboard state, and expense filters.
- No Room schema or data migration was introduced; stored expense timestamps and budget keys remain intact.
- Date picker and chip layout are compiled but not exercised by Compose UI tests.
- A budget created during the early local hours when the old UTC-based month selection still considered the previous month may already have the previous month's key. Its record is intentionally not migrated or reassigned because the original intended month cannot be determined safely.
