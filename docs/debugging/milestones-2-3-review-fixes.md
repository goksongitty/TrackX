# Milestones 2 and 3 debugging review

## Findings and fixes

1. **Expense date picker:** The reviewed `ExpenseFormDialog` did not contain a date picker at all (it was not inside the category loop in this checkout). Added a Pick control and one `DatePickerDialog` as a sibling of the expense `AlertDialog`; it can be opened regardless of category-menu state, updates the date field on confirmation, and closes on confirm, cancel, or outside dismissal.
2. **Date filter chips:** `ExpenseListScreen.kt`, `DateFilter`, and date-filter chips are absent from this checkout. The app currently uses a single `ExpenseScreen` with no date-filter UI, so there was no filter layout or selection behavior to change.
3. **Default categories:** Initialization previously ran only from `ExpenseScreen` composition. It now runs once from `ExpenseViewModel` startup and checks the stored category flow before inserting defaults, so existing categories are retained and app startup does not depend on opening a particular screen. Insertion errors are surfaced in the existing UI state.
4. **Timezone handling:** Expense `occurredAt` values are local-midnight epoch timestamps and are displayed/edited in the device timezone. Monthly budget keys remain UTC month-start timestamps in the database, but `monthStart` now derives the month from the device-local calendar date and encodes that month as a UTC key. Expense totals use local calendar-month boundaries. This counts January 1 in January for positive-offset zones without migrating or rewriting stored expenses or budget records.
5. **Month rollover:** The ViewModel now refreshes the current local calendar month key (stored as a UTC month-start timestamp) when asked, and the activity invokes that refresh on resume. The active expense screen also schedules a refresh at the next local month boundary, so an app left open in the foreground updates without a restart. Refreshes are skipped when the month key has not changed.
6. **Amount validation:** Amount parsing now accepts only digits with an optional decimal part of one or two digits. Scientific notation, negative values, alphabetic input, malformed decimals, and precision beyond two places are rejected before parsing; zero remains invalid.

## Cleanup

`ExpenseScreen.kt` is still used by `MainActivity`, so it was retained. This checkout has no `TrackXNavHost.kt`; the activity directly renders `ExpenseScreen`.

## Verification

- `.\gradlew.bat testDebugUnitTest assembleDebug` - passed.
- Added unit coverage for the requested amount examples, date-picker date conversion, January 1 in `Asia/Kolkata`, default-category initialization with empty and pre-populated categories, and month-key refresh.
- The Compose date-picker interaction was compiled but not exercised in an instrumented UI test.
- No database schema or migration changes were made. Existing expense timestamps and budget keys remain intact.
- A budget created during the early local hours when the old UTC-based month selection still considered the previous month may already have the previous month's key. Its record is intentionally not migrated or reassigned because the original intended month cannot be determined safely.

## Scope note

Because the date-filter screen and navigation host mentioned in the review are not present in this repository version, date-filter horizontal layout and direct navigation to a Manage route could not be implemented or UI-verified here.
