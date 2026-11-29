# Contributing

This is an individual learning project. Contributions should preserve the local-first privacy model and the MVP scope described in the [product documentation](docs/product/mvp-scope.md).

## Development workflow

1. Read the relevant requirements and technical decision documents before changing the project.
2. Keep changes focused and explain user-visible or architectural changes in the pull request.
3. Add or update tests for behavior that changes.
4. Run the relevant tests and build checks before requesting review.
5. Never commit credentials, signing keys, private transaction data, or machine-specific SDK configuration.

## Branch naming

Use short, lowercase names with one of these prefixes:

- `feature/` for product features
- `fix/` for bug fixes
- `docs/` for documentation
- `chore/` for maintenance and setup
- `test/` for test-only changes

Example: `feature/manual-expense-entry`.

## Commit messages

Use the Conventional Commits style:

`type: short imperative description`

Common types: `feat`, `fix`, `docs`, `test`, `refactor`, `build`, and `chore`.

Example: `docs: document local database design`.

## Pull requests

- Keep each pull request focused and reasonably small.
- Describe the change, rationale, test evidence, and any known limitations.
- Link relevant requirements or decisions.
- Include screenshots for meaningful UI changes.
- Call out permission, privacy, database migration, or notification behavior changes.
- Do not merge or publish credentials, user financial data, or generated build artifacts.

## Documentation changes

Update the focused document under `docs/` when product requirements, architecture, database shape, roadmap, or limitations change. Record consequential technical decisions in `docs/technical/technical-decisions.md`.
