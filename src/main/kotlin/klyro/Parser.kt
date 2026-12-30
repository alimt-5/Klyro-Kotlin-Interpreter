package klyro

/** Recursive-descent parser. Each precedence level has its own method. */
class Parser(private val tokens: List<Token>) {
    private var current = 0

    // I parse the complete token list into a sequence of statements.
    fun parse(): List<Statement> {
        val statements = mutableListOf<Statement>()
        while (!isAtEnd()) statements += declaration()
        return statements
    }

    // A declaration starts with var; otherwise I parse a regular statement.
    private fun declaration(): Statement = if (match(TokenType.VAR)) {
        varDeclaration(previous())
    } else {
        statement()
    }

    // I check the variable syntax and build a VarStmt node.
    private fun varDeclaration(keyword: Token): Statement {
        val name = consume(TokenType.IDENTIFIER, "Expected a variable name after 'var'.")
        consume(TokenType.EQUAL, "Expected '=' after the variable name.")
        val initializer = expression()
        consume(TokenType.SEMICOLON, "Expected ';' after the variable declaration.")
        return VarStmt(name, initializer, keyword)
    }

    // I select the correct parser based on the next statement keyword.
    private fun statement(): Statement = when {
        match(TokenType.PRINT) -> printStatement(previous())
        match(TokenType.IF) -> ifStatement(previous())
        match(TokenType.WHILE) -> whileStatement(previous())
        check(TokenType.IDENTIFIER) -> assignmentStatement()
        else -> {
            val token = peek()
            throw ParseError("Expected a statement (var, print, if, while, or assignment).", token.line, token.column)
        }
    }

    // I parse the expression that will be printed.
    private fun printStatement(keyword: Token): Statement {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'print'.")
        val value = expression()
        consume(TokenType.RIGHT_PAREN, "Expected ')' after the value to print.")
        consume(TokenType.SEMICOLON, "Expected ';' after the print statement.")
        return PrintStmt(value, keyword)
    }

    // I parse an assignment to a variable that already exists.
    private fun assignmentStatement(): Statement {
        val name = advance()
        consume(TokenType.EQUAL, "Expected '=' after the variable name.")
        val value = expression()
        consume(TokenType.SEMICOLON, "Expected ';' after the assignment.")
        return AssignStmt(name, value)
    }

    // I parse the condition and the then and optional else blocks.
    private fun ifStatement(keyword: Token): Statement {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'if'.")
        val condition = expression()
        consume(TokenType.RIGHT_PAREN, "Expected ')' after the if condition.")
        val thenBranch = block("Expected '{' before the if body.")
        val elseBranch = if (match(TokenType.ELSE)) block("Expected '{' before the else body.") else null
        return IfStmt(condition, thenBranch, elseBranch, keyword)
    }

    // I parse the loop condition and its body.
    private fun whileStatement(keyword: Token): Statement {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'while'.")
        val condition = expression()
        consume(TokenType.RIGHT_PAREN, "Expected ')' after the while condition.")
        return WhileStmt(condition, block("Expected '{' before the while body."), keyword)
    }

    // I parse all declarations inside a pair of braces.
    private fun block(message: String): List<Statement> {
        consume(TokenType.LEFT_BRACE, message)
        val statements = mutableListOf<Statement>()
        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) statements += declaration()
        consume(TokenType.RIGHT_BRACE, "Expected '}' after the block.")
        return statements
    }

    // Expression parsing starts at the lowest-precedence operator level.
    private fun expression(): Expression = logicOr()

    // OR has lower precedence than AND.
    private fun logicOr(): Expression {
        var expr = logicAnd()
        while (match(TokenType.OR)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, logicAnd())
        }
        return expr
    }

    // AND is parsed before OR.
    private fun logicAnd(): Expression {
        var expr = equality()
        while (match(TokenType.AND)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, equality())
        }
        return expr
    }

    // This level handles == and !=.
    private fun equality(): Expression {
        var expr = comparison()
        while (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, comparison())
        }
        return expr
    }

    // This level handles greater-than and less-than comparisons.
    private fun comparison(): Expression {
        var expr = term()
        while (match(TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.LESS_EQUAL)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, term())
        }
        return expr
    }

    // Addition and subtraction are handled at this level.
    private fun term(): Expression {
        var expr = factor()
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, factor())
        }
        return expr
    }

    // Multiplication, division, and modulo have higher precedence.
    private fun factor(): Expression {
        var expr = unary()
        while (match(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
            val operator = previous()
            expr = BinaryExpr(expr, operator, unary())
        }
        return expr
    }

    // Unary operators are parsed before primary expressions.
    private fun unary(): Expression {
        if (match(TokenType.MINUS, TokenType.BANG, TokenType.NOT)) {
            val operator = previous()
            return UnaryExpr(operator, unary())
        }
        return primary()
    }

    // Primary expressions are literals, variables, or grouped expressions.
    private fun primary(): Expression {
        if (match(TokenType.FALSE, TokenType.TRUE, TokenType.NUMBER, TokenType.STRING)) {
            val token = previous()
            return LiteralExpr(token.literal, token)
        }
        if (match(TokenType.IDENTIFIER)) {
            val token = previous()
            return VariableExpr(token)
        }
        if (match(TokenType.LEFT_PAREN)) {
            val expr = expression()
            consume(TokenType.RIGHT_PAREN, "Expected ')' after the expression.")
            return expr
        }
        val token = peek()
        throw ParseError(
            "Expected a number, string, boolean, variable, or parenthesized expression.",
            token.line,
            token.column
        )
    }

    // These helpers check and consume tokens while reporting syntax errors.
    private fun match(vararg types: TokenType): Boolean {
        for (type in types) {
            if (check(type)) {
                advance()
                return true
            }
        }
        return false
    }

    private fun consume(type: TokenType, message: String): Token =
        if (check(type)) advance() else throw ParseError(message, peek().line, peek().column)

    private fun check(type: TokenType): Boolean = if (isAtEnd()) type == TokenType.EOF else peek().type == type
    private fun advance(): Token {
        if (!isAtEnd()) current++
        return previous()
    }
    private fun isAtEnd(): Boolean = peek().type == TokenType.EOF
    private fun peek(): Token = tokens[current]
    private fun previous(): Token = tokens[current - 1]
}
