package klyro

// This enum lists every token type that Klyro can recognize.
enum class TokenType {
    // These tokens represent punctuation and grouping symbols.
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, SEMICOLON,
    // These tokens represent arithmetic operators.
    PLUS, MINUS, STAR, SLASH, PERCENT,
    // These tokens distinguish logical negation, assignment, and equality.
    BANG, BANG_EQUAL, EQUAL, EQUAL_EQUAL,
    // These tokens represent comparison operators.
    GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,
    // These tokens represent names and literal values.
    IDENTIFIER, NUMBER, STRING,
    // These tokens represent Klyro keywords and the end of input.
    VAR, PRINT, IF, ELSE, WHILE, TRUE, FALSE, AND, OR, NOT,
    EOF
}

// A token stores its type, original text, value, and source location.
data class Token(
    val type: TokenType,
    val lexeme: String,
    val literal: Any?,
    val line: Int,
    val column: Int
) {
    // This format makes tokens easier to inspect while debugging.
    override fun toString(): String = "$type '$lexeme' $literal ($line:$column)"
}
