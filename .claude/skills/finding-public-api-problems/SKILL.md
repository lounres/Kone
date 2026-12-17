---
name: finding-public-api-problems
description: "Finds public API problems in the Kone project and aggregates them into a Markdown report grouped by module and sorted by Gradle module dependencies. Use when the user asks to find, list, or aggregate public API problems, API Watchdog diagnostics, undocumented public API, or missing public API annotations in Kone. Do not use for general Kotlin/Gradle build troubleshooting."
---

# Finding public API problems

This skill produces a readable Markdown report of the public API problems of Kone.

## Source of truth

Use the Gradle task `aggregateApiWatchdogReports` defined by the
`org.jetbrains.kotlin.library.api-watchdog-report-aggregation` plugin applied at the root of Kone.
Running it generates the per-project reports that this skill reads:

```shell
./gradlew aggregateApiWatchdogReports
```

Run this from the Kone repository root. Set `JAVA_HOME` only when `java` is not on `PATH`. Do not use `--offline`:
the watchdog fixer artifact may need downloading.

The task writes `build/reports/api-watchdog/report.data` in every project that has API Watchdog problems,
plus the combined `build/reports/api-watchdog/aggregate-report.html` and `aggregate-report.sarif` in the root project.
The `.data` files are the structured source for the aggregated report; do not parse the HTML or SARIF files.

## Terminology

Public API problem
: A `notApplied` entry in a project's `report.data` — a diagnostic without a valid Watchdog exemption.
  `applied` entries are exemptions already in place and are **not** problems.

Module
: The directory that owns a public API. A Gradle project path is mapped to its module:
  - `:libs:main:X` and its `:algorithms`, `:assertions`, `:benchmarks`, `:examples` subprojects → `/libs/main/X`
  - `:libs:misc:X` → `/libs/misc/X`
  - `:libs:util:X` → `/libs/util/X`
  - `:gradleLibs:X` → `/gradleLibs/X`
  - `:plugins:util`, `:plugins:testUtil`, and `:plugins:X:runtime` / `:plugins:X:gradleWrapper` → `/plugins/X`

Gradle dependency
: A `ProjectDependency` declared in a non-test configuration of the module's API project.

## Steps

1. Run `aggregateApiWatchdogReports` as described above.
2. Read every `**/build/reports/api-watchdog/report.data` file.
3. Determine the Gradle dependency graph and compute a topological order of modules.
4. Aggregate and write the report.

Each step is described below.

## Step 1: Run the aggregation task

From the Kone repository root, run `./gradlew aggregateApiWatchdogReports` with a suitable `JAVA_HOME`.
If the task fails because an artifact is missing, rerun without `--offline`.

## Step 2: Read the problem data

`report.data` is tab-separated with escaped fields (`\\`, `\t`, `\n`, `\r` need unescaping). Relevant lines:

- `project\t:libs:main:algebraic` — the Gradle project path of the report.
- `notApplied\t<annotation>\t<diagnostic>\t<location>\t<reason>\t<severity>\t<startLine>\t<startColumn>\t<endLine>\t<endColumn>\t<autoFixAvailable>\t<messageParameters...>`

`location` is `path:line` relative to the project directory. The message parameters render the diagnostic's
message (for example `function`, `generate` for "Undocumented public API"). Mapping diagnostic IDs to human titles
is optional. All titles are listed under **All checks** on the
[Get started page](https://kotlin.github.io/Library-API-Watchdog/#all-checks); each check's own page, such as
[Undocumented public API](https://kotlin.github.io/Library-API-Watchdog/checks/undocumented-public-api),
shows both its title and its diagnostic ID.

Group all `notApplied` entries by the owning module of their project.

## Step 3: Sort modules by Gradle dependencies

Get the dependency graph from Gradle rather than guessing from file paths. An init script can dump it:

```kotlin
import org.gradle.api.artifacts.ProjectDependency
import java.io.File

gradle.projectsEvaluated {
    val lines = mutableListOf<String>()
    for (project in gradle.rootProject.allprojects.sortedBy { it.path }) {
        val dependencies = mutableSetOf<String>()
        for (configuration in project.configurations) {
            val name = configuration.name
            if (name.startsWith("apiWatchdog")) continue
            // Public API dependencies only: no test, benchmark, example, or test-fixture source sets.
            if (name.contains("Test", ignoreCase = true) ||
                name.contains("Fixture", ignoreCase = true) ||
                name.contains("Benchmark", ignoreCase = true) ||
                name.contains("Example", ignoreCase = true)
            ) continue
            for (dependency in configuration.dependencies) {
                if (dependency is ProjectDependency && dependency.path != project.path) {
                    dependencies.add(dependency.path)
                }
            }
        }
        lines.add(project.path + "\t" + dependencies.sorted().joinToString(","))
    }
    val outputDirectory = gradle.rootProject.layout.buildDirectory.dir("api-watchdog").get().asFile
    outputDirectory.mkdirs()
    File(outputDirectory, "project-dependencies.txt").writeText(lines.joinToString("\n") + "\n")
}
```

The init script writes `build/api-watchdog/project-dependencies.txt` in the repository root.

Notes:

- In Gradle 9.x `ProjectDependency` exposes `getPath()`; `dependencyProject` no longer exists.
- Ignore test, example, benchmark and fixture configurations: they introduce cycles (for example `collections`
  uses `enumerativeCombinatorics` in tests while the latter's API depends on `collections`). Public API dependencies
  are acyclic in Kone.
- Consider only the module's API project when collecting dependencies (for `:libs:main:X` use the project itself,
  not `:libs:main:X:assertions`, etc.), and map both ends to owning modules. Drop self-edges.
- Topologically sort the module graph with Kahn's algorithm, breaking ties by module path lexicographically.
  State in the report that only non-test dependencies are considered.

## Step 4: Aggregate and output

Create `public-api-problems-report.md`. If the user does not specify a location, write it to the user temporary
directory.

Use the topological order from Step 3, keeping only modules that have problems.

Add section `# Summary` and a Markdown table with columns "Module" and "Public API problems".
Each row links to the module's details section:

```markdown
| [ `/gradleLibs/jmhTaskPatch` ](#gradle_libs-jmh_task_patch) | 16 |
```

Add a final `**Total**` row.

Then add section `# Details` and, for every module-wide group in topological order, write:

```markdown
<h2 id = "gradle_libs-jmh_task_patch"><code>/gradleLibs/jmhTaskPatch</code></h2>
```

Group the problems of a module by diagnostic and then by source file. For each file write a ``#### `path` ``
heading and one list item per problem:

```markdown
- `src/main/kotlin/.../JmhGeneratorTask.kt:41` — Mutable collections in public API — property `inputClassesDirs` `FileCollection` (exemption: `@IntentionallyMutableCollection`)
```

Include the severity when it is not `error`, the reason when it is not empty, and flatten any newlines inside
message parameters into spaces so that each problem stays on one line.

### Anchors

Anchors must be lowercase. Convert each module path as follows:

- drop the leading `/`;
- replace `/` and `:` with `-`;
- replace each capital letter with `_` followed by its lowercase form;
- leave digits and lowercase letters unchanged.

Examples:

| Module | Anchor |
|:--|:--|
| `/gradleLibs/jmhTaskPatch` | `gradle_libs-jmh_task_patch` |
| `/libs/main/suppliedTypes` | `libs-main-supplied_types` |
| `/libs/misc/benchmarksKotlinxBenchmarkSupport` | `libs-misc-benchmarks_kotlinx_benchmark_support` |

Use the same conversion for the `#...` links in the summary and the `id` attributes in the details, and verify
that every link resolves to an anchor.

## Validation

Before finishing, check that:

- the number of list items in Details equals the number of `notApplied` entries read from all `report.data` files;
- every Summary link resolves to a Details anchor, and no anchor contains an uppercase letter;
- for every module dependency `B` → `A`, `A` appears before `B` in the Summary table.
