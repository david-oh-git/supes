# AGENTS.md

Kotlin Multiplatform app ("Supes", a superhero search app) targeting Android + iOS.

## Structure — not shared Compose UI

- `:shared` — KMP library with all business logic: models, Ktor network layer, repository, Koin DI, moko-resources (strings/fonts), SQLDelight. Builds the `Shared.framework` for iOS.
- `:composeApp` — Android-only app. All its Kotlin lives under `src/androidMain`; Compose UI is **not** shared. Uses Jetpack Navigation 3 (`NavDisplay` + route keys in `ui/navigation/NavigationKeys.kt`), Koin ViewModels.
- `iosApp/` — native SwiftUI app. Links the `Shared` framework (`import Shared`); no Compose on iOS.

Shared-code changes are compiled into iOS via the `Shared.framework`; the iOS UI layer (`iosApp/iosApp/features/...`) mirrors Android features in Swift.

## Architecture

MVI + unidirectional data flow, layered but pragmatic — no UseCase layer at this size (each screen maps to one repository call; add use cases only for cross-operation orchestration).

- `:shared/domain/` — pure models + the `SuperHeroRepository` interface (the contract UI depends on).
- `:shared/data/` — wire DTOs (`data/remote/dto/`) + mappers (`data/remote/mapper/`), networking (`data/remote/SuperHeroApi`, `data/remote/SuperHeroApiImpl`) and the repository impl (`data/repositories/SuperHeroRepositoryImpl`); the SQLDelight local source when wired. The repository impl is the coordinator: search = remote-first, favorites = local-first.
- MVI is per-platform (no shared presentation UI). Each feature owns four types: `XxxIntent` (sealed, every user action), `XxxState` (immutable data class/struct, the only thing the view renders), `XxxEffect` (sealed, one-off events — navigation, snackbars — delivered over a `Channel`), and a pure `XxxReducer` (`(State, Intent) -> State` and `(State, Result) -> State`, no I/O). The store is the platform ViewModel (`SearchViewModel`): a single `onIntent(...)` entry point plus `state`/`effect`, and the only place that calls the repository. Views render state, send intents, and never hold business logic; persistent UI state lives in `XxxState`, one-off events are `XxxEffect`. iOS mirrors Android feature-by-feature (search is currently an iOS stub) and resolves the repository via `KoinHelper()`.
- Wire-format DTOs live in `:shared/data/remote/dto/` (`*Dto`, `@Serializable`, `@SerialName` kebab-case keys) and map to plain domain models in `:shared/domain/models/` via `:shared/data/remote/mapper/SuperHeroMappers.kt` (`SuperHeroDto.toDomain()`). `SuperHeroApi` returns `SearchResponseDto`; the repository is the single DTO→domain boundary and exposes only domain types. Don't leak `@Serializable`/wire names into the domain layer or UI.
- SQLDelight (`SupesDatabase.sq`) is empty by design — wire it with a `data/local` source, make repository `save`/`delete` real, and add a `dataSourceModule` to Koin when that work starts.

## Commands

- Android app: `./gradlew :composeApp:assembleDebug`
- Android unit tests (runs commonTest + androidUnitTest): `./gradlew :shared:testDebugUnitTest`
- Android app unit tests (includes Compose UI tests): `./gradlew :composeApp:testDebugUnitTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`
- Build the framework only: `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`

The iOS app is built from Xcode (`iosApp/iosApp.xcodeproj`). The project's "Compile Kotlin Framework" build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode`, and a script phase copies the moko `supes:shared.bundle` into the app bundle. Don't add new iOS resources without ensuring they reach the bundle.

## API key setup (required before running)

`SUPER_HERO_API_KEY` is a per-dev secret, never committed:

- Android: create `$rootDir/.gradle/secret.properties` (gitignored) containing `SUPER_HERO_API_KEY=<value>`. `shared/build.gradle.kts` bakes it into `BuildConfig` (`HeroKey.android.kt`); if the file is missing it builds with the literal `"NULL"` and all API calls fail silently as errors.
- iOS: `Info.plist` references `SUPERHERO_API_KEY` as `$(SUPERHERO_API_KEY)` build-setting reference (tracked, committed). The real key lives in `iosApp/Configuration/Secrets.xcconfig` — create that file locally with `SUPER_HERO_API_KEY=<value>`; it is gitignored and never committed. `Config.xcconfig` pulls it in via `#include? "Secrets.xcconfig"`. If missing, the key expands to an empty string and API calls fail with 401 (`IosSuperHeroKey` throws only on a truly absent plist key, not on an empty string).

## DI / platform wiring

- Koin. Android: `startKoin` in `SupesApplication` (`sharedModule`, `repositoryModule`, `viewModelModule`). `sharedModule`/`repositoryModule` live in `shared` (`di/KoinModule.kt`); the ViewModel module is Android-only (`composeApp/.../di/AppModule.kt`).
- iOS: call `initKoin()` (in `shared/src/iosMain/.../KoinHelper.kt`), then use `KoinHelper().superHeroRepository()`.
- Ktor `HttpClient` in `sharedModule` picks its engine from platform deps on the classpath (`ktor-client-android` / `ktor-client-darwin`) — keep those platform dependencies.

## Conventions & quirks

- Logging is Napier (`Napier.base(DebugAntilog())` set per-platform). The Ktor `Logging` plugin must route through a custom `Logger` that forwards to Napier — do not install the default Ktor logger (caused a release crash).
- API responses are wrapped in `SupesResult<T>` via `safeNetworkCall` (see `util/NetworkHelper.kt`); network calls should keep this wrapper pattern.
- moko-resources: `multiplatformResources` generates `MokoRes` in package `io.davidosemwota.supes` (class name `MokoRes`). Strings live in `shared/src/commonMain/moko-resources/MokoRes/base/`, fonts in `moko-resources/fonts/` (currently untracked in git — don't delete them; the build depends on them).
- SQLDelight is configured (`SupesDatabase.sq`) but the schema is empty; repository `save`/`delete` are `TODO()` — the DB is not wired up yet.
- Build: Gradle 9, AGP 8.13, Kotlin 2.3, JVM target 11, configuration cache enabled. Add versions only via `gradle/libs.versions.toml`.
- Kotlin style: no comments unless asked; the repo has no explicit formatter/linter configured.

## Commits

**Never commit, amend, or push without explicit approval from the user — leave changes uncommitted for review.**

Use Conventional Commits: `type(scope): summary` in imperative lowercase, no trailing period.
Common types: `feat`, `fix`, `refactor`, `chore`, `test`, `docs`, `build`. No emojis.
Example: `feat(search): add superhero search results list`.

## Tests

- Tests use `kotlin.test`. `shared/src/commonTest/.../data/remote/SuperHeroApiTest.kt` uses Ktor `MockEngine` and loads the fixture `search_response.json` via `loadJsonResource` (fixture lives in `shared/src/androidUnitTest/resources/`).
- The iOS actual of `loadJsonResource` (`shared/src/iosTest/.../JsonLoader.ios.kt`) is `TODO()` — iOS-target tests that use it will fail at runtime. Run iOS tests accordingly or add fixtures for the iosTest source set.
- `:composeApp` tests live in `src/androidUnitTest` and cover each MVI layer separately: `SearchReducerTest` (pure reducer), `SearchViewModelTest` (`runTest` + `Dispatchers.setMain`, effects asserted over the `Channel`), and `SearchScreenTest` (Compose UI via `createComposeRule()` hosted by Robolectric). Error cases are enumerated exhaustively (`SupesError` variants), and `save`/`delete` are no-ops in `FakeSuperHeroRepository`.
- Compose UI tests run on Robolectric with `@Config(sdk = [35], application = Application::class)`. The plain `Application` is deliberate: `SupesApplication.onCreate` calls `startKoin`, and Koin's global context outlives a single Robolectric test, so the default app throws `KoinApplicationAlreadyStartedException` on the second test. `createComposeRule()` needs `android { testOptions { unitTests { isIncludeAndroidResources = true } } }` for moko strings to resolve. Compose test artifacts (`ui-test-junit4`/`ui-test-manifest`) must stay pinned to the CMP-resolved Compose version (`1.11.0-beta02`) or they won't link.
- `SupesLoading` is an indeterminate `LinearProgressIndicator` (infinite animation), so loading-state UI tests set `composeRule.mainClock.autoAdvance = false` to avoid `waitForIdle` hanging.
- UI tests match nodes by semantics/visible text and moko-resolved content descriptions (e.g. `I18nUtil.getSearchButtonDescription().toString(context)`) — don't add `testTag`s to production composables just for tests.
- Current dev branch is `work`; `main` is the stable branch.
