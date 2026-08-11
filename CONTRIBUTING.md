# Contributing to Supes

Kotlin Multiplatform superhero search app for Android + iOS.

## Architecture

MVVM + unidirectional data flow across three layers. Business logic lives in the `:shared` KMP module; the platforms only render it.

- `:shared/domain/` — models and the `SuperHeroRepository` interface.
- `:shared/data/` — Ktor network layer (`SuperHeroApi`, DTOs); the SQLDelight local source lands here when the DB is wired.
- Platform UI — thin ViewModels holding a `XxxUiState` + `XxxAction` pair that delegate to the repository. Compose (Android) and SwiftUI (iOS) features mirror each other.

Rules: no business logic in views; keep the `SupesResult`/`safeNetworkCall` wrapper on network calls; repository interfaces live in `domain`, implementations in `data`. Wire-format DTOs currently live in `models/`; when a local data source is added, split DTOs from domain models with mappers.

## Commit message guidelines

Use Conventional Commits: `type(scope): summary`

- Write the summary in the imperative, lowercase, with no trailing period.
- Common types: `feat`, `fix`, `refactor`, `chore`, `test`, `docs`, `build`.
- Use a scope when it adds context (e.g. the affected feature or module).
- No emojis.

## Good examples

```
feat(search): add superhero search results list
fix(network): route ktor logging through napier
refactor(search): extract hero item into its own composable
chore(deps): bump agp to 8.13
test(api): cover search error responses with mock engine
docs(contributing): document commit message format
```

## Bad examples

```
FEATURE : search heroes added.
bug fix + more changes
fix
moved stuff around, also fixed the thing, updated deps 👌🏿
```
