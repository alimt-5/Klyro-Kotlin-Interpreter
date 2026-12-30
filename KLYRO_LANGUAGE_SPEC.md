# Klyro Language Specification (v0.1)

Klyro is a small, dynamically typed, semicolon-terminated language implemented in Kotlin as a hand-written tree-walk interpreter. Its implementation follows the front-end and interpreter structure taught in *Crafting Interpreters*: scanning, parsing into an AST, then evaluating the AST with nested environments.

## 1. Lexical rules

- Identifiers begin with a Unicode letter or `_`, followed by letters, digits, or `_`.
- Whitespace is ignored.
- `#` starts a single-line comment.
- Strings use double quotes and support `\n`, `\t`, `\"`, and `\\`.
- Numbers are decimal integer or fractional literals and are represented internally as `Double`.
- Keywords: `var`, `print`, `if`, `else`, `while`, `true`, `false`, `and`, `or`, `not`.

## 2. Grammar (EBNF)

```ebnf
program        -> declaration* EOF ;
declaration    -> varDeclaration | statement ;
varDeclaration -> "var" IDENTIFIER "=" expression ";" ;
statement      -> printStatement
                | ifStatement
                | whileStatement
                | assignmentStatement ;
printStatement -> "print" "(" expression ")" ";" ;
assignmentStatement
               -> IDENTIFIER "=" expression ";" ;
ifStatement    -> "if" "(" expression ")" block
                  ("else" block)? ;
whileStatement -> "while" "(" expression ")" block ;
block          -> "{" declaration* "}" ;

expression     -> logicOr ;
logicOr        -> logicAnd ( "or" logicAnd )* ;
logicAnd       -> equality ( "and" equality )* ;
equality       -> comparison ( ( "==" | "!=" ) comparison )* ;
comparison     -> term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term           -> factor ( ( "+" | "-" ) factor )* ;
factor         -> unary ( ( "*" | "/" | "%" ) unary )* ;
unary          -> ( "-" | "!" | "not" ) unary | primary ;
primary        -> NUMBER | STRING | "true" | "false"
                | IDENTIFIER | "(" expression ")" ;
```

## 3. Precedence (high to low)

1. Primary expressions and grouping
2. Unary: `-`, `!`, `not`
3. Multiplicative: `*`, `/`, `%`
4. Additive: `+`, `-`
5. Comparison: `>`, `>=`, `<`, `<=`
6. Equality: `==`, `!=`
7. Logical AND: `and`
8. Logical OR: `or`

Operators at the same binary precedence level are left-associative.

## 4. Runtime semantics

- Klyro is dynamically typed. Values are numbers (`Double`), strings, and booleans.
- `+` accepts either two numbers or two strings.
- Arithmetic and comparison operators require numeric operands.
- Conditions in `if` and `while`, and operands of logical operators, must be booleans.
- `and` and `or` short-circuit.
- `var` creates a variable in the current environment. Redeclaration in the same scope is an error.
- Assignment updates the nearest existing declaration; assigning an undeclared name is an error.
- Each `{ ... }` body creates a child environment. Inner blocks can read and update outer variables, but their own declarations do not escape.
- Division and modulo by zero are runtime errors.
- A configurable execution-step limit prevents accidental infinite loops.

## 5. Example

```klyro
# Sum numbers from 1 to 5
var counter = 1;
var total = 0;

while (counter <= 5) {
    total = total + counter;
    counter = counter + 1;
}

print(total); # 15
```

## 6. Deliberate limitations in v0.1

Klyro v0.1 does not implement functions, classes, arrays, static types, bytecode, native code generation, or garbage collection. These are outside the selected first-interpreter scope.
