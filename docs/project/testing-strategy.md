# Testing Plan

## 1. Unit Testing

Test pure business logic independently from Android UI:

- Currency and amount parsing
- Monthly and category budget calculations
- Date period boundaries
- Duplicate detection fingerprints
- Category filtering
- Detection status transitions

## 2. Database Testing

Use an in-memory Room database where possible:

- Expense CRUD
- Category constraints
- Budget uniqueness
- Detection approval transaction
- Migration from each supported schema version
- Database rebuild after application restart

## 3. Compose UI Testing

Test primary user flows:

- Enter and save a valid expense
- Reject invalid amount
- Edit expense category
- Set monthly budget
- Search and filter
- Approve and reject detection
- Handle empty screens and large lists

## 4. Parser Accuracy Testing

Create fixture sets for:

- Typical debit notification
- Typical credit notification
- Transfer notification
- Amount with and without decimal values
- Multiple currency formats
- Merchant names containing digits or punctuation
- Missing amount
- Missing merchant
- Refund or reversed transaction
- Failed or pending transaction
- Duplicate notification received twice

Do not claim parser coverage beyond tested notification formats.

## 5. Android Integration Testing

- Notification-listener permission grant and revoke
- Notifications received by foreground and background application states
- WorkManager behavior after reboot
- Notification scheduling and cancellation
- Large database reads
- Low-memory and low-battery conditions
- Application backup and restore

## 6. Edge Cases

- Month with 28-31 days
- Midnight and month-end boundary transitions (note: IST has no daylight-saving time, but time-zone changes during travel still apply)
- Time-zone changes
- Large values
- Very long merchant or note fields
- Multiple budgets for the same month
- Deleted category with existing expenses
- Rejected detection
- Duplicate detected within and across days

## 7. Privacy and Security Testing

- Confirm notification text is not written to logs
- Confirm no network calls are made by the MVP
- Verify database remains within application sandbox
- Verify notifications do not expose merchant or account details
- Confirm detection can be disabled
- Review exported or diagnostic files for sensitive data

## 8. Release Testing

- Debug and release build execution
- Permission explanations
- Accessibility text and contrast
- Orientation and screen-size behavior
- Installation on supported Android versions
- APK/AAB signing
- Uninstall and reinstallation behaviour
