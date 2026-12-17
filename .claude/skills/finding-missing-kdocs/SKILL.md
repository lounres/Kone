---
name: finding-missing-kdocs
description: Finds missing KDocs in Kone project and aggregates the result. Use when user asks to find all missing "KDoc"s, "docstring"s, or "in-code documentation comment"s in Kotlin code of the Kone project.
---

# Finding missing KDocs

This skill presents a readable report of undocumented Kotlin declarations.

## Terminology

Kotlin classifier
: It is either Kotlin class, Kotlin interface, Kotlin object (a.k.a. singleton), Kotlin enum class, or Kotlin enum class entry (a.k.a. just "Kotlin enum entry"). Anonymous objects are not Kotlin classifiers.

Kotlin class-like declaration
: It is either Kotlin classifier or Kotlin type alias.

Kotlin named function
: It is `fun`-defined declaration. The `fun` must be followed by the function name. Otherwise, it is not a Kotlin named function.

Kotlin property
: It is a `val`/`var`-defined declaration. The `val`/`var` must be followed by the property name. Otherwise, it is not a Kotlin property. It may or may not have getter, setter, and backing field. Local variables and global constants are properties as well. Primary constructor `val`/`var`-defined parameters are the constructor parameters and Kotlin properties at the same time.

Kotlin callable declaration
: It is either Kotlin property or Kotlin named function.

Kotlin declaration
: Either Kotlin class-like declaration or Kotlin callable declaration.

## Prerequisites

- In attempt to understand Kotlin terminology use `kotlin-helper` skill. Do not try to load the terminology from memory.

## Instruction to use

Here are the steps of the skill to execute.
1. Find all Kotlin code
1. Find all Kotlin declarations
1. Filter the declarations
1. Aggregate and output the gathered data

Each step is thoroughly described in corresponding "Step: <step name>" subsection.
Use these descriptions to execute the steps.

### Step: Find all Kotlin code

Here is the project structure details that must be used.
- There are `/libs/main/X` modules (`X` is the name of the module). They contain `/src/<source set name>/kotlin` subdirectories that contain Kotlin code. This Kotlin code must be used (searched).
- Modules `/libs/main/X/assertions`, `/libs/main/X/algorithms`, `/libs/main/X/benchmarks`, and `/libs/main/X/examples` (`X` is the name of the parent module) must be ignored.
- There are `libs/misc/X` and `libs/util/X` modules (`X` is the name of the module). They contain `/src/<source set name>/kotlin` subdirectories that contain Kotlin code. This Kotlin code must be used (searched).
- There are `gradleLibs/X` modules (`X` is the name of the module). They contain `/src/<source set name>/kotlin` subdirectories that contain Kotlin code. This Kotlin code must be used (searched).
- There are `plugins/util` and `plugins/testUtil` modules. They contain `/src/<source set name>/kotlin` subdirectories that contain Kotlin code. This Kotlin code must be used (searched).
- There are `plugins/X/runtime` modules (`X` is the name of a module). They contain `/src/<source set name>/kotlin` subdirectories that contain Kotlin code. This Kotlin code must be used (searched).

Unmentioned directories and modules must be ignored.
Also, if the module contains `.ignore.stal` file, ignore the module, its submodules and all these modules' Kotlin code.

If user narrowed the scope of search, use this narrowed description to use exact subset of previously considered directories.
For example, if user said to look into `/libs/util` and `/plugins` directories only,
then directories like `/libs/util/misc/src/commonMain/kotlin` and like `/plugins/suppliedTypes/runtime/src/commonMain/kotlin` must be used
(because they satisfy both user's conditions and this section's conditions above).
But directories like `/libs/misc/canvas/src/commonMain/kotlin` and like `/plugins/suppliedTypes/src/commonMain/kotlin` must be ignored
(because the first one does not satisfy the user's conditions and the second one does not satisfy the conditions above).

### Step: Find all Kotlin declarations

Previously found Kotlin code consists of Kotlin files (files with `.kt` extension). Examine these files.

The files contain declarations you should collect. Collect them.

### Step: Filter the declarations

After you collected all declarations, in next steps, use only such found declarations that:
1. They have no explicit nor implicit KDoc comments.
1. They are not local.
1. They are not primary constructors.

Explicit KDoc comment is written explicitly before the declaration.
The only things that can separate the declaration from its explicit KDoc comment are modifiers, annotations, etc. of the declaration. Another declarations can not be defined between the declaration and its KDoc comment. (So KDoc comment is "attached" to the first declaration it has after it.)

Implicit KDoc comment is written in KDoc comment of one of its parents in corresponding `@`-tagged section. For example, properties can be described right after `@property <the property name>` tag in some class's string. However, in case of `val`/`var`-defined primary constructor parameters, both the parameter and the corresponding property can be described by only `@param` or `@property` tag.

Local declarations are declarations that are placed inside some function's body, some getter's body, some setter's body, or as some initializer of property or backing field.

### Step: Aggregate and output the gathered data

Create a Markdown file `missing-kdocs-report.md`.
If user does not specify the place for the file then create it in user temporary directory.
All the following text must be added into the file.

Group all the declarations by their modules.
Sort the groups by their module dependencies.
(I.e. for any two modules `A` and `B`, if `B` depends on `A` (which is defined by their `build.gradle.kts` files) then group corresponding to `A` should go before group corresponding to `B`.)

Add section `# Summary` and a (Markdown) table with columns "Module" and "Undocumented declarations".
In the table, each line corresponds to a group from previous paragraph. It contains the module name in form
```markdown
[`/path/from/koneProject/to/module`](#/path/from/kone_project/to/module)
```
in the first column and the number of elements in the group in the second column.

Then add section `# Details` and, for each such module-wide group, write
```markdown
<h2 id = "/path/from/kone_project/to/module"><code>/path/from/koneProject/to/module</code></h2>

```
and then apply the next paragraph.

Group all the declarations of the module by the Kotlin package they are in.
For each such package-wide group, write
```markdown
### `the.package.name.of.the.declarations`

```
and then apply the next paragraph.

Group all the declarations in the package by their files.
For each such file-wide group, write
```markdown
#### `TheFileName.kt`

```
and then apply the next paragraph.

For each declaration in the file, write
```markdown
- `Path.To.declaration` &ndash; <short description of declaration>
```
where `Path.To.declaration` is the declaration FQ name without the package part (like `MyClass.method` for
```kotlin
package some.very.long.packageName

class MyClass {
    fun method(arg: Int): String = (arg + 57).toString()
}
```
) and `<short description of declaration>` is description in form `<visibiltiy> [override] <declration type>`
like "public override primary constructor" or "internal property backing field".

As an example, let there be the following declarations to aggregate:
- Public open class `JmhGeneratorTask` in module `/gradleLibs/jmhTaskPatch`, package `dev.lounres.kone.gradleLibs.jmhTaskPatch`, file `JmhGeneratorTask.kt`.
- Internal secondary constructor `JmhGeneratorTask.<constructor>` in module `/gradleLibs/jmhTaskPatch`, package `dev.lounres.kone.gradleLibs.jmhTaskPatch`, file `JmhGeneratorTask.kt`.
- Protected override property `JmhGeneratorTask.name` in module `/gradleLibs/jmhTaskPatch`, package `dev.lounres.kone.gradleLibs.jmhTaskPatch`, file `JmhGeneratorTask.kt`.

Then the result should look like
```markdown
# Summary

| Module                                                  | Undocumented declarations |
|:--------------------------------------------------------|:-------------------------:|
| [`/gradleLibs/jmhTaskPatch`](#/gradle_libs/jmh_task_patch) |             3             |

# Details

<h2 id = "/gradle_libs/jmh_task_patch"><code>/gradleLibs/jmhTaskPatch</code></h2>

### `dev.lounres.kone.gradleLibs.jmhTaskPatch`

#### `JmhGeneratorTask.kt`

- `JmhGeneratorTask` &ndash; public open class
- `JmhGeneratorTask.<constructor>` &ndash; internal secondary constructor
- `JmhGeneratorTask.name` &ndash; protected override property
```