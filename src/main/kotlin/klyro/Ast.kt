package klyro

/** Every expression keeps its source token for precise runtime diagnostics. */
// Expression nodes represent values, variables, and operations.
sealed interface Expression {
    val token: Token
}

// A literal node stores a number, string, or Boolean value.
data class LiteralExpr(
    val value: Any?,
    override val token: Token
) : Expression

// A variable node refers to a name declared in the program.
data class VariableExpr(
    val name: Token,
    override val token: Token = name
) : Expression

// A unary node stores one operator and one operand.
data class UnaryExpr(
    val operator: Token,
    val right: Expression,
    override val token: Token = operator
) : Expression

// A binary node stores an operator and its left and right operands.
data class BinaryExpr(
    val left: Expression,
    val operator: Token,
    val right: Expression,
    override val token: Token = operator
) : Expression

// Statement nodes describe actions that the interpreter can execute.
sealed interface Statement {
    val token: Token
}

// This node represents a variable declaration.
data class VarStmt(
    val name: Token,
    val initializer: Expression,
    override val token: Token
) : Statement

// This node represents updating an existing variable.
data class AssignStmt(
    val name: Token,
    val value: Expression,
    override val token: Token = name
) : Statement

// This node represents printing the result of an expression.
data class PrintStmt(
    val expression: Expression,
    override val token: Token
) : Statement

// This node stores the condition and both possible branches.
data class IfStmt(
    val condition: Expression,
    val thenBranch: List<Statement>,
    val elseBranch: List<Statement>?,
    override val token: Token
) : Statement

// This node stores the condition and body of a loop.
data class WhileStmt(
    val condition: Expression,
    val body: List<Statement>,
    override val token: Token
) : Statement
