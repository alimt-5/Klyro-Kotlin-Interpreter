package klyro

/** A lexical scope. Child scopes can read and update variables in parent scopes. */
// Each environment stores variables for one lexical scope.
class Environment(private val enclosing: Environment? = null) {
    private val values = linkedMapOf<String, Any>()

    // I declare a variable in the current scope only.
    fun define(name: String, value: Any): Boolean {
        if (values.containsKey(name)) return false
        values[name] = value
        return true
    }

    // I search the current scope first, then continue to the parent.
    fun get(name: String): Pair<Boolean, Any?> {
        if (values.containsKey(name)) return true to values[name]
        return enclosing?.get(name) ?: (false to null)
    }

    // I update the nearest scope where this variable is already declared.
    fun assign(name: String, value: Any): Boolean {
        if (values.containsKey(name)) {
            values[name] = value
            return true
        }
        return enclosing?.assign(name, value) ?: false
    }
}
