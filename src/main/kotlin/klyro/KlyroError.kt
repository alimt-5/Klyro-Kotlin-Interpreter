package klyro

// This base class stores an error message and its source location.
open class KlyroError(
    message: String,
    val line: Int,
    val column: Int,
    private val phase: String
) : RuntimeException(message) {
    // I display the error phase, line, column, and message together.
    override fun toString(): String = "$phase error at line $line, column $column: $message"
}

// This error is raised when the lexer finds invalid source characters.
class LexError(
    message: String,
    line: Int,
    column: Int
) : KlyroError(message, line, column, "Lexer")

// This error is raised when the token sequence breaks the grammar.
class ParseError(
    message: String,
    line: Int,
    column: Int
) : KlyroError(message, line, column, "Parser")

// This error is raised when a problem occurs during execution.
class RuntimeLangError(
    message: String,
    line: Int,
    column: Int
) : KlyroError(message, line, column, "Runtime")
