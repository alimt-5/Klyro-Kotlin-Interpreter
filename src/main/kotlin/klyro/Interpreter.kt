package klyro

/** Evaluates the AST directly (tree-walk interpretation). */
class Interpreter(private val maxSteps: Int = 100_000) {
    // The interpreter keeps the current scope, execution count, and printed output.
    private var environment = Environment()
    private var steps = 0
    private val output = mutableListOf<String>()

    // A positive step limit helps protect the interpreter from endless loops.
    init {
        require(maxSteps >= 1) { "maxSteps must be at least 1" }
    }

    /** Keeps the global environment between calls, but resets output and step count. */
    // This method connects the lexer, parser, and interpreter.
    fun run(source: String): List<String> {
        val tokens = Lexer(source).scanTokens()
        val statements = Parser(tokens).parse()
        return execute(statements)
    }

    // I reset per-run data and then execute each top-level statement.
    fun execute(statements: List<Statement>): List<String> {
        steps = 0
        output.clear()
        statements.forEach(::executeStatement)
        return output.toList()
    }

    // I execute a statement according to its AST node type.
    private fun executeStatement(statement: Statement) {
        tick(statement.token)
        when (statement) {
            // Evaluate the initializer before storing the new variable.
            is VarStmt -> {
                val value = evaluate(statement.initializer)
                if (!environment.define(statement.name.lexeme, value)) {
                    runtimeError(
                        "Variable '${statement.name.lexeme}' is already declared in this scope.",
                        statement.name
                    )
                }
            }

            // Evaluate the new value and update the nearest matching variable.
            is AssignStmt -> {
                val value = evaluate(statement.value)
                if (!environment.assign(statement.name.lexeme, value)) {
                    runtimeError("Variable '${statement.name.lexeme}' is not declared.", statement.name)
                }
            }

            is PrintStmt -> output += formatValue(evaluate(statement.expression))
            // Run only the branch selected by the Boolean condition.
            is IfStmt -> {
                val condition = requireBoolean(evaluate(statement.condition), statement.token, "if condition")
                if (condition) executeBlock(statement.thenBranch) else statement.elseBranch?.let(::executeBlock)
            }

            // Repeat the body until the condition becomes false.
            is WhileStmt -> {
                while (true) {
                    tick(statement.token)
                    val condition = requireBoolean(evaluate(statement.condition), statement.token, "while condition")
                    if (!condition) break
                    executeBlock(statement.body)
                }
            }
        }
    }

    // A block gets a child scope, and the previous scope is always restored.
    private fun executeBlock(statements: List<Statement>) {
        val previous = environment
        environment = Environment(previous)
        try {
            statements.forEach(::executeStatement)
        } finally {
            environment = previous
        }
    }

    // I evaluate an expression and return its runtime value.
    private fun evaluate(expression: Expression): Any {
        tick(expression.token)
        return when (expression) {
            // Literal nodes already contain their runtime values.
            is LiteralExpr -> expression.value ?: error("Klyro literals cannot be null")
            // Variable nodes look up their names in the current environment.
            is VariableExpr -> {
                val (found, value) = environment.get(expression.name.lexeme)
                if (!found) runtimeError("Variable '${expression.name.lexeme}' is not declared.", expression.name)
                value ?: error("Klyro variables cannot contain null")
            }

            // Unary expressions apply one operator to one value.
            is UnaryExpr -> {
                val right = evaluate(expression.right)
                when (expression.operator.type) {
                    TokenType.MINUS -> -requireNumber(right, expression.operator, "Unary '-' operator")
                    TokenType.BANG, TokenType.NOT -> !requireBoolean(right, expression.operator, "'not' operator")
                    else -> runtimeError("Unsupported unary operator.", expression.operator)
                }
            }

            is BinaryExpr -> evaluateBinary(expression)
        }
    }

    // I handle logical operators separately to support short-circuiting.
    private fun evaluateBinary(expression: BinaryExpr): Any {
        val operator = expression.operator
        // AND skips the right side when the left side is false.
        if (operator.type == TokenType.AND) {
            val left = requireBoolean(evaluate(expression.left), operator, "'and' operator")
            if (!left) return false
            return requireBoolean(evaluate(expression.right), operator, "'and' operator")
        }
        // OR skips the right side when the left side is true.
        if (operator.type == TokenType.OR) {
            val left = requireBoolean(evaluate(expression.left), operator, "'or' operator")
            if (left) return true
            return requireBoolean(evaluate(expression.right), operator, "'or' operator")
        }
        val left = evaluate(expression.left)
        val right = evaluate(expression.right)
        return applyBinary(operator.type, left, right, operator)
    }

    // I apply arithmetic, comparison, and equality operators with type checks.
    private fun applyBinary(type: TokenType, left: Any, right: Any, token: Token): Any {
        if (type == TokenType.EQUAL_EQUAL || type == TokenType.BANG_EQUAL) {
            val equal = valuesEqual(left, right)
            return if (type == TokenType.EQUAL_EQUAL) equal else !equal
        }
        // Plus supports either two numbers or two strings.
        if (type == TokenType.PLUS) {
            if (left is Double && right is Double) return left + right
            if (left is String && right is String) return left + right
            runtimeError("'+' expects two numbers or two strings.", token)
        }
        if (type in setOf(
                TokenType.MINUS, TokenType.STAR, TokenType.SLASH, TokenType.PERCENT,
                TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.LESS_EQUAL
            )
        ) {
            val a = requireNumber(left, token, "Operator '${token.lexeme}'")
            val b = requireNumber(right, token, "Operator '${token.lexeme}'")
            return when (type) {
                TokenType.MINUS -> a - b
                TokenType.STAR -> a * b
                // Division by zero is reported as a language runtime error.
                TokenType.SLASH -> {
                    if (b == 0.0) runtimeError("Division by zero.", token)
                    a / b
                }

                TokenType.PERCENT -> {
                    if (b == 0.0) runtimeError("Modulo by zero.", token)
                    a % b
                }

                TokenType.GREATER -> a > b
                TokenType.GREATER_EQUAL -> a >= b
                TokenType.LESS -> a < b
                TokenType.LESS_EQUAL -> a <= b
                else -> runtimeError("Unsupported operator '${token.lexeme}'.", token)
            }
        }
        runtimeError("Unsupported operator '${token.lexeme}'.", token)
    }

    // I count execution steps and stop programs that exceed the limit.
    private fun tick(token: Token) {
        steps++
        if (steps > maxSteps) {
            runtimeError("Execution step limit ($maxSteps) exceeded; possible infinite loop.", token)
        }
    }

    // These helpers enforce the value types required by each operation.
    private fun requireNumber(value: Any, token: Token, context: String): Double {
        if (value !is Double) runtimeError("$context expects a number, got ${typeName(value)}.", token)
        return value
    }

    private fun requireBoolean(value: Any, token: Token, context: String): Boolean {
        if (value !is Boolean) runtimeError("$context expects true or false, got ${typeName(value)}.", token)
        return value
    }

    private fun typeName(value: Any): String = when (value) {
        is Boolean -> "boolean"
        is Double -> "number"
        is String -> "string"
        else -> value::class.simpleName ?: "value"
    }

    // I compare values while keeping different runtime types unequal.
    private fun valuesEqual(left: Any, right: Any): Boolean {
        if (left is Double && right is Double) return left == right
        if (left::class != right::class) return false
        return left == right
    }

    // I format values for readable output, such as printing 14 instead of 14.0.
    private fun formatValue(value: Any): String = when (value) {
        is Boolean -> value.toString()
        is Double -> if (value.isFinite() && value % 1.0 == 0.0) value.toLong().toString() else value.toString()
        else -> value.toString()
    }

    // Runtime errors keep the source location of the operation that failed.
    private fun runtimeError(message: String, token: Token): Nothing =
        throw RuntimeLangError(message, token.line, token.column)
}
