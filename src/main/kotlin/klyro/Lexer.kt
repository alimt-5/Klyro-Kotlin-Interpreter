package klyro

/** Converts source characters into a sequence of Klyro tokens. */
class Lexer(private val source: String) {
    // These fields track the current token and source position.
    private val tokens = mutableListOf<Token>()
    private var start = 0
    private var current = 0
    private var line = 1
    private var column = 1
    private var startLine = 1
    private var startColumn = 1

    // Reserved words are mapped to their dedicated token types.
    private val keywords = mapOf(
        "var" to TokenType.VAR,
        "print" to TokenType.PRINT,
        "if" to TokenType.IF,
        "else" to TokenType.ELSE,
        "while" to TokenType.WHILE,
        "true" to TokenType.TRUE,
        "false" to TokenType.FALSE,
        "and" to TokenType.AND,
        "or" to TokenType.OR,
        "not" to TokenType.NOT
    )

    // I scan the source from left to right and return all generated tokens.
    fun scanTokens(): List<Token> {
        while (!isAtEnd()) {
            // Remember where the next token begins.
            start = current
            startLine = line
            startColumn = column
            scanToken()
        }
        // EOF tells the parser that the source has ended.
        tokens += Token(TokenType.EOF, "", null, line, column)
        return tokens.toList()
    }

    // I classify the next character and choose the matching scanner.
    private fun scanToken() {
        when (val char = advance()) {
            '(' -> addToken(TokenType.LEFT_PAREN)
            ')' -> addToken(TokenType.RIGHT_PAREN)
            '{' -> addToken(TokenType.LEFT_BRACE)
            '}' -> addToken(TokenType.RIGHT_BRACE)
            ';' -> addToken(TokenType.SEMICOLON)
            '+' -> addToken(TokenType.PLUS)
            '-' -> addToken(TokenType.MINUS)
            '*' -> addToken(TokenType.STAR)
            '/' -> addToken(TokenType.SLASH)
            '%' -> addToken(TokenType.PERCENT)
            // Look ahead to distinguish one-character and two-character operators.
            '!' -> addToken(if (match('=')) TokenType.BANG_EQUAL else TokenType.BANG)
            '=' -> addToken(if (match('=')) TokenType.EQUAL_EQUAL else TokenType.EQUAL)
            '>' -> addToken(if (match('=')) TokenType.GREATER_EQUAL else TokenType.GREATER)
            '<' -> addToken(if (match('=')) TokenType.LESS_EQUAL else TokenType.LESS)
            ' ', '\r', '\t', '\n' -> Unit
            // A comment starts with # and continues to the end of the line.
            '#' -> while (peek() != '\n' && !isAtEnd()) advance()
            '"' -> scanString()
            else -> when {
                char.isDigit() -> scanNumber()
                isAlpha(char) -> scanIdentifier()
                else -> throw LexError("Unexpected character '$char'.", startLine, startColumn)
            }
        }
    }

    // I read a string and convert its escape sequences into real characters.
    private fun scanString() {
        val value = StringBuilder()
        while (!isAtEnd() && peek() != '"') {
            val char = advance()
            if (char == '\n') throw LexError("A string cannot span multiple lines.", startLine, startColumn)
            if (char == '\\') {
                if (isAtEnd()) throw LexError("Unterminated escape sequence in string.", startLine, startColumn)
                val escaped = advance()
                val decoded = when (escaped) {
                    'n' -> '\n'
                    't' -> '\t'
                    '"' -> '"'
                    '\\' -> '\\'
                    else -> throw LexError(
                        "Unknown escape sequence \\$escaped.",
                        line,
                        (column - 2).coerceAtLeast(1)
                    )
                }
                value.append(decoded)
            } else {
                value.append(char)
            }
        }
        if (isAtEnd()) throw LexError("Unterminated string.", startLine, startColumn)
        advance() // Closing quote
        addToken(TokenType.STRING, value.toString())
    }

    // I read an integer or decimal number and convert it to Double.
    private fun scanNumber() {
        while (peek().isDigit()) advance()
        if (peek() == '.' && peekNext().isDigit()) {
            advance()
            while (peek().isDigit()) advance()
        }
        val text = source.substring(start, current)
        val value = text.toDoubleOrNull()
            ?: throw LexError("Invalid number '$text'.", startLine, startColumn)
        addToken(TokenType.NUMBER, value)
    }

    // I read a name and check whether it is a reserved keyword.
    private fun scanIdentifier() {
        while (isAlphaNumeric(peek())) advance()
        val text = source.substring(start, current)
        val type = keywords[text] ?: TokenType.IDENTIFIER
        val literal = when (type) {
            TokenType.TRUE -> true
            TokenType.FALSE -> false
            else -> null
        }
        addToken(type, literal)
    }

    // This helper creates a token with its original text and source location.
    private fun addToken(type: TokenType, literal: Any? = null) {
        tokens += Token(type, source.substring(start, current), literal, startLine, startColumn)
    }

    // I consume one character and update the line and column counters.
    private fun advance(): Char {
        val char = source[current++]
        if (char == '\n') {
            line++
            column = 1
        } else {
            column++
        }
        return char
    }

    // I consume the next character only when it matches the expected one.
    private fun match(expected: Char): Boolean {
        if (isAtEnd() || source[current] != expected) return false
        advance()
        return true
    }

    // These look-ahead helpers inspect characters without consuming them.
    private fun peek(): Char = if (isAtEnd()) '\u0000' else source[current]
    private fun peekNext(): Char = if (current + 1 >= source.length) '\u0000' else source[current + 1]
    private fun isAtEnd(): Boolean = current >= source.length

    private fun isAlpha(char: Char): Boolean = char == '_' || char.isLetter()
    private fun isAlphaNumeric(char: Char): Boolean = isAlpha(char) || char.isDigit()
}
