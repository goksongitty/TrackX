# Known Limitations

These are known product and platform constraints at planning time; actual coverage must be measured during development.

- No universal UPI or bank transaction API is assumed.
- Notification text and formatting vary by payment app, bank, Android version, and locale.
- Notifications may be disabled, hidden, truncated, or unavailable to the listener.
- Notification access requires explicit user approval and can be revoked at any time.
- Automatic detection cannot be guaranteed; manual entry remains necessary.
- Parsing may misidentify refunds, failed transfers, pending transactions, or credits; unsupported and ambiguous candidates need conservative handling.
- SMS detection is excluded from the MVP because of sensitive-permission and distribution-policy constraints.
- The MVP is designed for one local user and one currency; multi-currency conversion is not included.
- Financial data is planned to remain on-device; sync and recovery across devices are not available in the MVP.
- Local storage is initially within Android's app sandbox; encryption-at-rest and backup behavior require further evaluation.
- Emulator support is uncertain on this machine because CPU virtualization extensions were reported unavailable. A physical Android test device may be needed.
- Android API minimum/target levels, tested device matrix, supported notification sources, locale, and currency are **TBD**.

See [technical decisions](../technical/technical-decisions.md) for unresolved choices and [testing strategy](testing-strategy.md) for validation plans.
