# Klyro — A Kotlin Tree-Walk Interpreter

Klyro is a small, dynamically typed programming language and a command-line interpreter written in **Kotlin**. It is an educational project that demonstrates how a programming language can be implemented from the ground up: source code is scanned into tokens, parsed into an Abstract Syntax Tree (AST), and executed by a tree-walk interpreter.

The project includes a hand-written lexer, a recursive-descent parser, lexical environments with nested scopes, runtime type checks, source-aware error messages, a simple interactive prompt (REPL), example programs, and a regression-test runner.

> **Project type:** Kotlin/JVM command-line application — this is not an Android application.

## Table of Contents

- [Features](#features)
- [Language at a Glance](#language-at-a-glance)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Running Klyro Programs](#running-klyro-programs)
- [Interactive Mode (REPL)](#interactive-mode-repl)
- [Writing Your First Klyro Program](#writing-your-first-klyro-program)
- [Language Reference](#language-reference)
- [How the Interpreter Works](#how-the-interpreter-works)
- [Project Structure](#project-structure)
- [Running the Regression Tests](#running-the-regression-tests)
- [Example Programs](#example-programs)
- [Execution Step Limit](#execution-step-limit)
- [Current Limitations](#current-limitations)
- [Language Specification](#language-specification)

## Features

- Hand-written **Lexer** that recognizes tokens and tracks source line and column positions.
- **Recursive-descent Parser** with explicit operator-precedence levels.
- Kotlin sealed interfaces and data classes to represent the **AST**.
- **Tree-walk interpreter** that evaluates expressions and executes statements directly from the AST.
- Dynamically typed values: numbers, strings, and booleans.
- Variables, assignment, arithmetic, comparisons, logical operators, conditional statements, and `while` loops.
- Nested lexical scopes and variable lookup through enclosing environments.
- Short-circuit evaluation for `and` and `or`.
- Lexer, parser, and runtime errors with source locations.
- A configurable execution-step limit to help prevent accidental infinite loops.
- Command-line file execution and a lightweight interactive REPL.
- Sample `.kly` programs and a dependency-free regression-test runner.

## Language at a Glance

A Klyro program uses semicolon-terminated declarations, assignments, and print statements:

```klyro
var language = "Klyro";
var answer = 2 + 3 * 4;

print("Hello from " + language);
print(answer);
```

Output:

```text
Hello from Klyro
14
```

## Requirements

| Requirement | Version / Details |
|---|---|
| Java Development Kit (JDK) | JDK 17; the project is configured to use the Java 17 toolchain |
| Kotlin | 2.1.21 (configured in `build.gradle.kts`) |
| Gradle | Gradle Wrapper configured for 9.6.0 |
| Operating system | Windows, Linux, or macOS |

You do **not** need to install Gradle separately. The included Gradle Wrapper downloads the configured Gradle distribution on its first run. An internet connection is therefore required the first time the Wrapper needs to download Gradle.

## Getting Started

### 1. Clone the repository

Replace the placeholder with the URL of your GitHub repository:

```bash
git clone https://github.com/<your-username>/<your-repository>.git
cd <your-repository>
```

### 2. Check your Java installation

```bash
java -version
```

Make sure Java 17 or newer is available and that `JAVA_HOME` is configured when your environment requires it.

### 3. Run an example

**Linux / macOS:**

```bash
./gradlew run --args="examples/hello.kly"
```

**Windows (PowerShell or Command Prompt):**

```bat
gradlew.bat run --args="examples/hello.kly"
```

The first run may take longer because Gradle has to download its configured distribution and resolve the Kotlin Gradle plugin. Subsequent runs can use the local Gradle and dependency caches.

## Running Klyro Programs

Klyro source files use the `.kly` extension. Pass the path to a source file as the application argument.

**Linux / macOS:**

```bash
./gradlew run --args="examples/hello.kly"
./gradlew run --args="examples/loops.kly"
./gradlew run --args="examples/primeNumbers.kly"
```

**Windows:**

```bat
gradlew.bat run --args="examples/hello.kly"
gradlew.bat run --args="examples/loops.kly"
gradlew.bat run --args="examples/primeNumbers.kly"
```

To display the command-line usage information:

```bash
./gradlew run --args="--help"
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Interactive Mode (REPL)

Run Klyro without a source-file argument to start the interactive prompt:

**Linux / macOS:**

```bash
./gradlew run
```

**Windows:**

```bat
gradlew.bat run
```

Example session:

```text
Klyro interactive prompt. Enter 'exit' to quit.
klyro> var x = 10;
klyro> print(x * 2);
20
klyro> x = x + 5;
klyro> print(x);
15
klyro> exit
```

The REPL keeps the same interpreter instance between submissions, so variables declared in one submission remain available in later submissions. Enter `exit` to quit. Each submission is read as **one line**; for multi-line programs or blocks, save the source in a `.kly` file and run that file instead.

## Writing Your First Klyro Program

### 1. Create a source file

Create a file named `hello.kly` in the project directory (or inside `examples/`) and add:

```klyro
# A simple Klyro program
var name = "Klyro";
var firstNumber = 10;
var secondNumber = 20;

print("Hello, " + name);
print("The sum is:");
print(firstNumber + secondNumber);
```

### 2. Execute it

```bash
./gradlew run --args="hello.kly"
```

If you saved the file under `examples/`, use `examples/hello.kly` as the argument.

### 3. Expected output

```text
Hello, Klyro
The sum is:
30
```

## Language Reference

This section describes the syntax and behavior implemented by the current language version.

### Comments

A `#` character starts a single-line comment. The comment continues to the end of that line.

```klyro
# This is a comment
var total = 100; # This is also a comment
```

### Variables and assignment

Declare a variable with `var`. A declaration must include an initializer and end with a semicolon.

```klyro
var score = 85;
var username = "developer";
var isActive = true;
```

Update an already-declared variable with `=`:

```klyro
score = score + 5;
```

A variable must be declared before it can be assigned. Declaring the same name more than once in the same scope is a runtime error.

### Printing values

Use `print(expression);` to evaluate an expression and write its value to standard output.

```klyro
print("Welcome");
print(6 * 7);
```

### Conditional statements

`if` and optional `else` blocks use Boolean conditions and braces:

```klyro
var score = 87;

if (score >= 90) {
    print("Excellent");
} else {
    print("Keep learning");
}
```

### While loops

A `while` loop repeats its block while its Boolean condition is `true`:

```klyro
var counter = 1;
var total = 0;

while (counter <= 5) {
    total = total + counter;
    counter = counter + 1;
}

print(total); # 15
```

### Data types

Klyro is dynamically typed. Its supported runtime values are:

| Type | Examples | Notes |
|---|---|---|
| Number | `10`, `3.14` | Stored internally as `Double` |
| String | `"hello"` | Double-quoted strings |
| Boolean | `true`, `false` | Used by conditions and logical operators |

Numeric output is formatted without a trailing `.0` when the value is a finite whole number. For example, `print(14.0);` displays `14`.

### Operators

| Category | Operators | Behavior |
|---|---|---|
| Arithmetic | `+`, `-`, `*`, `/`, `%` | `+` adds two numbers or concatenates two strings; the remaining operators require numbers |
| Comparison | `>`, `>=`, `<`, `<=` | Compare numeric operands |
| Equality | `==`, `!=` | Compare values; values of different runtime types are not equal |
| Logical AND | `and` | Both operands must be Boolean; short-circuits when the left operand is `false` |
| Logical OR | `or` | Both operands must be Boolean; short-circuits when the left operand is `true` |
| Unary | `-`, `!`, `not` | Numeric negation or Boolean negation |

Operators are evaluated using the following precedence, from highest to lowest:

1. Primary expressions and parentheses
2. Unary operators: `-`, `!`, `not`
3. Multiplication, division, modulo: `*`, `/`, `%`
4. Addition and subtraction: `+`, `-`
5. Numeric comparisons: `>`, `>=`, `<`, `<=`
6. Equality: `==`, `!=`
7. Logical AND: `and`
8. Logical OR: `or`

Operators at the same binary precedence level are left-associative. Parentheses can be used to make evaluation order explicit.

### Strings and escape sequences

Strings are enclosed in double quotes and cannot span multiple source lines. The lexer supports these escape sequences:

| Escape | Meaning |
|---|---|
| `\n` | New line |
| `\t` | Tab |
| `\"` | Double quote |
| `\\` | Backslash |

### Identifiers and scope

Identifiers start with a Unicode letter or `_`; subsequent characters may also contain digits. Each `{ ... }` block creates a nested scope:

- A block can read variables declared in an enclosing scope.
- An assignment inside a block updates the nearest existing declaration.
- A variable declared inside a block is not visible after that block ends.
- Redeclaring a variable in the same scope is an error; a nested block can declare a variable with the same name as an outer variable.

### Type and runtime rules

- `if`, `while`, `and`, and `or` require Boolean values. Klyro does not treat numbers or strings as truthy/falsy values.
- Arithmetic and comparison operators require numeric operands, except `+`, which also supports two strings.
- Division and modulo by zero produce runtime errors.
- `and` and `or` use short-circuit evaluation, so the right operand is evaluated only when needed.

## How the Interpreter Works

Klyro follows a classic front-end and interpreter pipeline. Each stage has a separate responsibility:

```mermaid
flowchart TD
    A[Source Code .kly] --> B[Lexer / Scanner]
    B --> C[Token Stream]
    C --> D[Recursive-Descent Parser]
    D --> E[Abstract Syntax Tree]
    E --> F[Tree-Walk Interpreter]
    F <--> G[Environment / Nested Scopes]
    F --> H[Printed Output]
    B --> I[Lexer Errors]
    D --> J[Parser Errors]
    F --> K[Runtime Errors]
```

### 1. Entry point — `Main.kt`

The application starts in `main(args)`. It delegates command-line processing to `Cli.run(args)` and exits with the returned status code.

### 2. Command-line interface — `Cli.kt`

The CLI selects the execution mode:

- If a source-file path is provided, it reads the file as UTF-8 and runs it.
- If no path is provided, it starts the interactive REPL.
- It parses the `--max-steps` option and handles command-line usage and file errors.

### 3. Lexical analysis — `Lexer.kt` and `Token.kt`

The lexer scans the source text from left to right and groups characters into tokens. It recognizes keywords, identifiers, numeric and string literals, punctuation, and operators. Each token stores its type, original lexeme, optional literal value, and source location.

### 4. Parsing — `Parser.kt`

The parser consumes the token sequence and validates it against the language grammar. It uses recursive descent: separate methods parse declarations, statements, and expression levels. The expression parser is split by operator precedence, so multiplication is grouped before addition, for example.

### 5. AST representation — `Ast.kt`

The parser creates AST nodes rather than evaluating source text directly. Expression nodes represent literals, variable references, unary operations, and binary operations. Statement nodes represent declarations, assignments, printing, conditional branches, and loops.

### 6. Environments and lexical scope — `Environment.kt`

An environment stores the variables declared in one scope. Each child environment refers to its enclosing environment. Variable lookup and assignment search outward through this chain, while declarations are stored in the current scope.

### 7. Evaluation and execution — `Interpreter.kt`

The interpreter walks the AST recursively. It evaluates expression nodes to produce runtime values and executes statement nodes to change environments or produce output. It also enforces runtime type requirements, short-circuit behavior, and the execution-step limit.

### 8. Error reporting — `KlyroError.kt`

The project distinguishes three language error phases:

- `LexError`: invalid characters or malformed string literals.
- `ParseError`: source code that does not match the grammar.
- `RuntimeLangError`: invalid runtime operations, undeclared variables, type mismatches, or an exceeded execution-step limit.

Language errors include the source line and column where the problem was detected.

## Project Structure

```text
Klyro-Kotlin-Interpreter/
├── examples/
│   ├── conditions.kly
│   ├── factorial.kly
│   ├── fibonacciNumbers.kly
│   ├── GCD.kly
│   ├── hello.kly
│   ├── loops.kly
│   └── primeNumbers.kly
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── src/
│   ├── main/kotlin/
│   │   ├── Main.kt
│   │   └── klyro/
│   │       ├── Ast.kt
│   │       ├── Cli.kt
│   │       ├── Environment.kt
│   │       ├── Interpreter.kt
│   │       ├── KlyroError.kt
│   │       ├── Lexer.kt
│   │       ├── Parser.kt
│   │       └── Token.kt
│   └── test/kotlin/klyro/
│       └── KlyroTestRunner.kt
├── .gitignore
├── build.gradle.kts
├── gradlew
├── gradlew.bat
├── KLYRO_LANGUAGE_SPEC.md
├── README.md
└── settings.gradle.kts
```

### Main implementation files

| File | Responsibility |
|---|---|
| `Main.kt` | JVM application entry point |
| `Cli.kt` | File execution, REPL, command-line arguments, and step-limit option |
| `Token.kt` | Token types and token data structure |
| `Lexer.kt` | Converts source characters into tokens |
| `Parser.kt` | Parses tokens into statements and expressions |
| `Ast.kt` | Defines expression and statement AST nodes |
| `Environment.kt` | Stores variables and implements nested lexical scopes |
| `Interpreter.kt` | Evaluates expressions and executes statements |
| `KlyroError.kt` | Lexer, parser, and runtime error types |
| `KlyroTestRunner.kt` | Dependency-free regression checks |

## Running the Regression Tests

The project includes a custom regression-test runner with **19 checks** covering arithmetic precedence, parentheses, variables, assignments, strings, conditionals, loops, short-circuit logic, runtime and syntax errors, scope behavior, numeric formatting, and execution-step limits.

Run the checks with:

**Linux / macOS:**

```bash
./gradlew testKlyro
```

**Windows:**

```bat
gradlew.bat testKlyro
```

`testKlyro` is a custom Gradle task that runs `KlyroTestRunnerKt`; it is not the standard JUnit `test` task.

## Example Programs

The `examples/` directory contains ready-to-run programs:

| File | What it demonstrates |
|---|---|
| `hello.kly` | Variables, string concatenation, and arithmetic precedence |
| `conditions.kly` | `if` / `else` and comparison operators |
| `loops.kly` | A `while` loop and an accumulator |
| `factorial.kly` | Iterative factorial calculation |
| `fibonacciNumbers.kly` | Generating Fibonacci numbers with a loop |
| `GCD.kly` | The Euclidean algorithm and modulo |
| `primeNumbers.kly` | Nested loops, Boolean variables, and logical operators |

Run any example by passing its path to the application. For example:

```bash
./gradlew run --args="examples/GCD.kly"
```

## Execution Step Limit

To reduce the risk of an accidental infinite loop, the interpreter has a default execution-step limit of `100000`. You can override it with `--max-steps`:

```bash
./gradlew run --args="examples/loops.kly --max-steps 100000"
```

The value must be a positive integer. When the interpreter exceeds the configured limit, it raises a runtime error that includes the source location.

## Current Limitations

Klyro is intentionally scoped as a small interpreter. According to the current `v0.1` language specification, it does not implement:

- Functions
- Classes
- Arrays
- Static types
- Bytecode or native code generation
- Garbage collection

These features are outside the scope of the current version and are not required to run the included examples.

## Language Specification

For the formal EBNF grammar, lexical rules, operator precedence, runtime semantics, and version limitations, see [`KLYRO_LANGUAGE_SPEC.md`](KLYRO_LANGUAGE_SPEC.md).
