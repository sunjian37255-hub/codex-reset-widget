# Contributing

Contributions are welcome through issues and pull requests.

## Guidelines

- Keep the app dependency-free unless a dependency is clearly justified.
- Preserve Android 6.0 compatibility.
- Do not add analytics, advertising, tracking, or account requirements.
- Put all user-facing text in Android string resources.
- Add translations for all supported locales when changing visible text.
- Keep API parsing defensive because the upstream schema may change.
- Run a debug build before opening a pull request.

## Build check

```bash
gradle :app:assembleDebug
```
