---
name: finding-missed-kdocs
description: Finds missing KDocs in Kone project and aggregates the result. Use when user asks to find all missing "KDoc"s, "docstring"s, or "in-code documentation comment"s in Kotlin code of the Kone project.
---

# Finding missed KDocs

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

To find the files use JetBrains IDE's MCP tools available in the session.
Otherwise, use common shell utilities (of current shell).

### Step: Find all Kotlin declarations

Previously found Kotlin code consists of Kotlin files (files with `.kt` extension). Examine these files.

The files contain declarations you should collect.

Use JetBrains IDE's MCP tools available in the session.
If none of them is applicable for the use case, explicitly say (i.e. print in the output)
"JetBrains IDE's MCP tools cannot be used for the search. Skipping." before going further
and then use common shell utilities (of current shell) on the found files using descriptions in "Terminology" section.

### Step: Filter the declarations

In next steps, use all the found declarations that has no explicit nor implicit KDoc comments and are not local declarations.

Explicit KDoc comment is written explicitly before the declaration.
The only things that can separate the declaration from its explicit KDoc comment are modifiers, annotations, etc. of the declaration. Another declarations can not be defined between the declaration and its KDoc comment. (So KDoc comment is "attached" to the first declaration it has after it.)

Implicit KDoc comment is written in KDoc comment of one of its parents in corresponding `@`-tagged section. For example, properties can be described right after `@property <the property name>` tag in some class's string. However, in case of `val`/`var`-defined primary constructor parameters, both the parameter and the corresponding property can be described by only `@param` or `@property` tag.

Local declarations are declarations that are placed inside some function's body, some getter's body, some setter's body, or as some initializer of property or backing field.

Again, declarations that are local, have explicit KDoc comment, or have implicit KDoc comment must be omitted. All other declarations must be used further.

### Step: Aggregate and output the gathered data

Group all the declarations by their modules.
For each such module-wide group, write
```markdown
# `/path/from/Kone/project/to/module`

```
and then apply the next paragraph.

Group all the declarations of the module by the Kotlin package they are in.
For each such package-wide group, write
```markdown
## `the.package.name.of.the.declarations`

```
and then apply the next paragraph.

Group all the declarations in the package by their files.
For each such file-wide group, write
```markdown
### `TheFileName.kt`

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
) and `<short description of declaration>` is description in form `<visibiltiy> <declration type>`
like "public primary constructor" or "internal property backing field".