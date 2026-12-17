# AGENTS.md

## Project overview
- **Kone** is a Kotlin Multiplatform library for mathematical/algorithmic experiments.
- Repository is a Gradle monorepo (Gradle Kotlin DSL, Gradle wrapper: `./gradlew`).

## Repository layout
- `buildSrc/` — shared Gradle build logic (compiler options/opt-ins, DSL helpers like `konePlugins`).
- `libs/main/<module>/` — main public KMP libraries (e.g. `algebraic`, `polynomial`, `linearAlgebra`). Each main module includes these Gradle subprojects (they may be empty, but they exist in the build):
  - `algorithms/` — algorithm implementations for the module (depends on the parent module; tests may use the sibling `assertions` module).
  - `assertions/` — module-specific assertion/test helpers (depends on the parent module and `:libs:util:assertions`).
  - `benchmarks/` — kotlinx-benchmark/JMH benchmark subproject for the module.
  - `examples/` — example code for the module (wired by root conventions to depend on the parent module in tests).
- `libs/misc/<module>/` — miscellaneous/public-ish supporting libraries.
- `libs/util/<module>/` — internal/shared utility libraries.
- `plugins/<module>/` — Kotlin compiler plugin modules. Each of the modules includes these Gradle subprojects (they may be empty, but they exist in the build):
  - `runtime/` — Kotlin Multiplatform runtime/library companion for the compiler plugin.
  - `gradleWrapper/` — Gradle plugin wrapper for applying/configuring the compiler plugin.
- `plugins/util/` — shared Kotlin compiler-library utilities for plugins (not a compiler plugin module; no `runtime`/`gradleWrapper` subprojects).
- `plugins/testUtil/` — shared test utilities for compiler plugin tests (not a compiler plugin module; no `runtime`/`gradleWrapper` subprojects).
- `gradleLibs/<module>/` — public Gradle libraries.
- `docs/` — Dokka API reference generation project (`:docs`).
- `bom/` — BOM project scaffold (currently disabled).
- `gradle.properties` / `settings.gradle.kts` / `build.gradle.kts` — central build configuration and conventions.
- `site/` — Docusaurus site (Deno/Node toolchain; see `site/package.json`). It is not part of Gradle build but a separate Deno/Node project.

## Build system conventions
- Project structure is declared with the `dev.lounres.gradle.stal` plugin in `settings.gradle.kts`.
  - `stal { structure { ... } }` describes modules based on directories and assigns first tags (e.g. `libs main`, `kotlin multiplatform`, `publishing`, `dokka`, `testBalloon`).
  - Directories containing a `.ignore.stal` file are ignored by stal and are not part of the Gradle build.
  - `stal { action { ... } }` applies shared Gradle configuration per tag from the root `build.gradle.kts`.
- Module `build.gradle.kts` files are often minimal; prefer following the existing pattern for the module's area instead of duplicating root conventions.
- Group/artifact metadata is derived from `gradle.properties` + stal actions (`group=dev.lounres`, artifact IDs like `kone.<module>`).
- Version is generated in `settings.gradle.kts` as an experiment timestamp version (`extra["koneVersion"]`).

## Kotlin / source conventions
- Kotlin Multiplatform is the default for library modules; root conventions configure JVM, JS, wasmJs, linuxX64, mingwX64, Android target, etc.
- Use standard source sets: `src/commonMain/kotlin`, `src/commonTest/kotlin`, platform-specific sets like `src/jvmMain/kotlin`, `src/jvmTest/kotlin`.
- `explicitApi = Warning` is enabled for Kotlin library settings.
- Shared compiler options and opt-ins are defined in `buildSrc/src/main/kotlin/dev/lounres/kone/buildSrc/koneDefaults.kt` and applied by root conventions.
- Some util modules also contain `module.yaml` files; keep them consistent when touching those modules, but Gradle remains the primary build.

## Kone compiler plugins
- To wire a Kone compiler plugin into a module, use the `konePlugins` DSL from `buildSrc`:
  ```kotlin
  import dev.lounres.kone.buildSrc.dsl.konePlugins

  konePlugins {
      +"suppliedTypes"
      +"contexts"
  }
  ```
- This adds the compiler plugin dependency and the corresponding `:plugins:<name>:runtime` dependency for supported Kotlin targets.

## Common commands
Run from the repository root. Use the Gradle wrapper.

- List projects/tasks:
  - `./gradlew projects`
  - `./gradlew <project>:tasks`
- Build / test (examples; pick the relevant project):
  - `./gradlew <project>:assemble`
  - `./gradlew <project>:jvmTest` (for Kotlin Multiplatform modules)
  - `./gradlew <project>:allTests` (for Kotlin Multiplatform modules)
  - `./gradlew <project>:test` (for Kotlin/JVM modules)
  - `./gradlew <project>:check`
  - `./gradlew check` (runs broadly; can be expensive in this multimodule repo)
- Discover public API problems:
  - `./gradlew <project>:generateApiWatchdogReport` (for specific project; reports will be available in `build/reports/api-watchdog` directory of the project)
  - `./gradlew aggregateApiWatchdogReports` (for the whole repository; reports will be available in `build/reports/api-watchdog` directory of root project)
- Docs/site:
  - `./gradlew :docs:dokkaGeneratePublicationHtml`
  - `./gradlew buildSite` (builds Docusaurus site from `site/`; requires Deno as configured)

Notes:
- A JDK compatible with the Gradle/Kotlin toolchain is required to run Gradle tasks.
- Benchmarks use kotlinx-benchmark/JMH-related conventions in dedicated subprojects; avoid running heavy benchmark tasks unless requested.

## Editing guidance
- Preserve existing package/style patterns (`dev.lounres.kone...`) and copyright/licence headers used in source files.
- Prefer small, module-local changes; inspect sibling modules for established patterns before adding new build logic.
- Do not commit or rely on local/generated artifacts: `build/`, `.gradle/`, `local.properties`, `.kotlin/`, `site/build/`.
- Avoid publishing/deploy tasks (`publish*ToProduction`) unless explicitly requested and credentials are configured.

## Kotlin Multiplatform library selection

When adding or recommending Kotlin Multiplatform dependencies,
query the klibs.io MCP (https://api.klibs.io/mcp) before choosing a library.

Use it to verify dependency metadata:

- supported targets,
- maven coordinate,
- latest versions or latest stable versions,
- license,
- maintenance/activity signals,
- comparable alternatives
- etc.