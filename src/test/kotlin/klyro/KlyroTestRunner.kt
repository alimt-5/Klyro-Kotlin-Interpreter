package klyro

/** Dependency-free regression tests for the Klyro interpreter. */
fun main() {
    val tests = listOf(
        "arithmetic precedence" to { expect(listOf("14"), Interpreter().run("print(2 + 3 * 4);")) },
        "parentheses" to { expect(listOf("20"), Interpreter().run("print((2 + 3) * 4);")) },
        "var declaration and assignment" to { expect(listOf("7"), Interpreter().run("var x = 4; x = x + 3; print(x);")) },
        "string concatenation" to { expect(listOf("hello world"), Interpreter().run("print(\"hello \" + \"world\");")) },
        "if else" to { expect(listOf("small"), Interpreter().run("var x = 3; if (x > 5) { print(\"large\"); } else { print(\"small\"); }")) },
        "while loop" to { expect(listOf("10"), Interpreter().run("var n = 1; var total = 0; while (n <= 4) { total = total + n; n = n + 1; } print(total);")) },
        "boolean short circuit" to { expect(listOf("2"), Interpreter().run("if (false and missing == 1) { print(1); } else { print(2); }")) },
        "undefined variable" to { expectError<RuntimeLangError> { Interpreter().run("print(missing);") } },
        "division by zero" to { expectError<RuntimeLangError> { Interpreter().run("print(10 / 0);") } },
        "invalid character" to { expectError<LexError> { Interpreter().run("print(@);") } },
        "missing semicolon" to { expectError<ParseError> { Interpreter().run("var x = 10") } },
        "execution step limit" to { expectError<RuntimeLangError> { Interpreter(maxSteps = 30).run("var x = 1; while (true) { x = x + 1; }") } },
        "environment persists between runs" to {
            val interpreter = Interpreter(); interpreter.run("var x = 9;"); expect(listOf("9"), interpreter.run("print(x);"))
        },
        "block scope does not leak" to { expectError<RuntimeLangError> { Interpreter().run("if (true) { var local = 7; print(local); } print(local);") } },
        "block assignment updates outer variable" to { expect(listOf("8"), Interpreter().run("var value = 1; if (true) { value = 8; } print(value);")) },
        "modulo and floating point" to { expect(listOf("1", "2.5"), Interpreter().run("print(10 % 3); print(5 / 2);")) },
        "not and comparison" to { expect(listOf("true"), Interpreter().run("print(not (3 < 2));")) },
        "escaped string" to { expect(listOf("line1\nline2"), Interpreter().run("print(\"line1\\nline2\");")) },
        "duplicate declaration in same scope" to { expectError<RuntimeLangError> { Interpreter().run("var x = 1; var x = 2;") } }
    )
    var failures = 0
    tests.forEach { (name, test) ->
        try { test(); println("PASS  $name") }
        catch (error: Throwable) { failures++; System.err.println("FAIL  $name: ${error.message}") }
    }
    println("\n${tests.size - failures}/${tests.size} tests passed.")
    if (failures > 0) throw IllegalStateException("$failures test(s) failed.")
}
private fun expect(expected: Any?, actual: Any?) {
    check(expected == actual) { "Expected <$expected>, got <$actual>" }
}
private inline fun <reified T : Throwable> expectError(block: () -> Unit) {
    try { block() }
    catch (error: Throwable) {
        if (error is T) return
        throw AssertionError("Expected ${T::class.simpleName}, got ${error::class.simpleName}", error)
    }
    throw AssertionError("Expected ${T::class.simpleName}, but no exception was thrown")
}
