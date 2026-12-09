Kotlin Multiplatform app targeting Android and JVM (stable) and iOS (experimental).

## Build setup

- **Toolchain & plugins**: Gradle with Java 21 JVM toolchain (avoid newer JDK APIs). Modules apply
  convention plugins from `build-logic` and use `libs.*` (version catalog) and `projects.*`
  (type-safe project accessors).
- **Local prerequisite**: `core/utils/build.properties` with `sentry_dsn=dummy_dsn` (untracked in
  VCS).
- **Strict Kotlin compiler flags** (enabled by the KMP convention plugin):
    - `-Xreturn-value-checker=check`: do not ignore non-`Unit` return values;
    - `-Xname-based-destructuring=only-syntax`: use name-based destructuring syntax;
    - `-Xexpect-actual-classes`: `expect`/`actual` classes are allowed for platform divergence.

Prefer module-scoped commands while iterating (e.g. `:feature:nodeinfo`):

- Format (Spotless): `./gradlew :feature:nodeinfo:spotlessApply`
- Static analysis (Detekt): `./gradlew :feature:nodeinfo:detekt`
- Build: `./gradlew :feature:nodeinfo:assemble`
- Unit tests: `./gradlew :feature:nodeinfo:jvmTest`

For full verification, run root-level checks (`./gradlew spotlessCheck detekt test`) and app
compilation (`./gradlew :androidApp:compileDebugSources :desktopApp:compileKotlinJvm`).

> [!WARNING]
> Never run `detektBaseline` to hide new issues; fix violations instead and only update baselines
> when explicitly requested.

## Project structure

- **Entry points**: `:androidApp` (`MainActivity`), `:desktopApp` (`main()`), and `iosApp` (Xcode
  project). All depend on `:shared` (provides `App`, iOS `MainViewController`, and the iOS umbrella
  framework).
- **Core (`:core:*`)**: infrastructure layer (Compose utilities, Ktor, Room, resources, navigation,
  etc.).
  May depend on external libraries and other core modules without cycles.
- **Domain (`:domain:*`)**: business logic and models. May depend on core modules and other domain
  modules following layer direction (`usecase` → `repository` → `data`).
- **Feature (`:feature:*`)**: screens and `ViewModel`s. May depend on external libraries, core, and
  domain modules, **never** on other feature modules.

## Architecture

Screens and dialogs follow **MVI**: each `ViewModel` holds UI state in a `StateFlow` collected in
Compose, receives user intents via `reduce(intent)`, executes domain logic, and updates state or
emits one-shot effects. MVI contracts extend `Mvi<Intent, State, Effect>` (`:core:architecture`),
and `ViewModel`s delegate to `DefaultMviDelegate` (via `MviDelegate`) for mutex-guarded
`updateState` and `emitEffect`.

Business logic is split across:

- **Use cases**: single-purpose operations overloading `operator fun invoke(...)`, typically
  composing repositories.
- **Managers**: stateful or multi-method domain components exposing return values or observable
  state.
- **Repositories**: cohesive data operations wrapping DAOs or network services.
- **Pagination managers**: `*PaginationManager` classes in `:domain:content:pagination` (extending
  `BasePaginationManager`) paired with a `*PaginationSpecification`.

## Dependency Injection

Use **Metro** for DI. Prefer interfaces bound with `@ContributesBinding`—decoupling interface and
implementation is required for testability because Mokkery only mocks interfaces.

- **`ViewModel`s**: bind with
  `@ContributesIntoMap(scope = AppScope::class, binding = binding<@ViewModelKey ViewModel>())` and
  `@Inject`; retrieve in Composables via `metroViewModel<...>()` (requires
  `customDiExtension { useCompose(withViewModels = true) }` in the module's `build.gradle.kts`).
- **UI dependencies & graphs**: shared UI dependencies are exposed via `LocalUiDeps`
  (`:core:di:utils`). Platform `@DependencyGraph(scope = AppScope::class)` roots live in
  `:androidApp`, `:desktopApp`, and `:shared` (`iosMain`).

## Testing

- **Unit tests**: in `commonTest`, using `kotlin.test`, `kotlinx-coroutines-test`, Turbine, and
  Mokkery via `id("com.livefast.eattrash.test")` (apply this plugin when adding a module's first
  test).
- **Compose UI tests**: in `androidHostTest` on Robolectric via
  `id("com.livefast.eattrash.uiTest")`,
  wrapping screens with `ProvideAppCompositionLocals` and `DummyUiDeps` (see `:feature:nodeinfo`).
- **Naming**: backtick BDD style (e.g., `given ... when ... then ...` or `when ... then ...`).

## UI & Code Conventions

- **Strings**: never hardcode user-facing copy; add entries to `:core:resources`
  (`composeResources/values*/strings.xml`) and read via `stringResource(CoreRes.string.*)` /
  `pluralStringResource(CoreRes.plurals.*, ...)` (or `getString` / `getPluralString` outside
  Compose).
- **Icons & resources**: add shared drawables/fonts to `:core:resources` (`composeResources/`) and
  read via `vectorResource(CoreRes.drawable.*)` / `painterResource(CoreRes.drawable.*)` /
  `Font(CoreRes.font.*)`.
- **Navigation**: Jetpack Navigation 3 abstracted behind `NavigationCoordinator` and `MainRouter` in
  `:core:navigation`.
- **Style & linting**: Spotless enforces ktlint + `ktlint-compose-rules` (120-char max line length,
  trailing commas enabled, no wildcard imports per `.editorconfig`). Detekt rules live in
  `detekt/detekt.yml`.
