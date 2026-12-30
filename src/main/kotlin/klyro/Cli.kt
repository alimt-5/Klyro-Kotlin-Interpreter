package klyro

import java.io.File

/** Small command-line interface and single-line interactive prompt. */
object Cli {
    // I read command-line options and decide how the program should run.
    fun run(args: Array<String>): Int {
        var file: String? = null
        var maxSteps = 100_000
        var index = 0
        // Process each command-line argument from left to right.
        while (index < args.size) {
            when (args[index]) {
                "--max-steps" -> {
                    if (index + 1 >= args.size) {
                        System.err.println("--max-steps requires a positive integer.")
                        return 2
                    }
                    maxSteps = args[index + 1].toIntOrNull() ?: 0
                    index += 2
                }
                "--help", "-h" -> {
                    printUsage()
                    return 0
                }
                else -> {
                    // If a file is provided, read and execute that source file.
        if (file != null) {
                        System.err.println("Only one source file can be supplied.")
                        printUsage()
                        return 2
                    }
                    file = args[index]
                    index++
                }
            }
        }
        if (maxSteps < 1) {
            System.err.println("--max-steps must be at least 1.")
            return 2
        }

        // Create one interpreter and use it for the selected execution mode.
        val interpreter = Interpreter(maxSteps)
        if (file != null) {
            return try {
                interpreter.run(File(file).readText(Charsets.UTF_8)).forEach(::println)
                0
            } catch (error: KlyroError) {
                System.err.println(error)
                1
            } catch (error: Exception) {
                System.err.println("Cannot read file: ${error.message}")
                2
            }
        }
        return runRepl(interpreter)
    }

    // The REPL reads one line at a time and keeps the same interpreter.
    private fun runRepl(interpreter: Interpreter): Int {
        println("Klyro interactive prompt. Enter 'exit' to quit.")
        while (true) {
            print("klyro> ")
            val source = readLine() ?: return 0
            if (source.trim() == "exit") return 0
            if (source.isBlank()) continue
            try {
                interpreter.run(source).forEach { println(it) }
            } catch (error: KlyroError) {
                System.err.println(error)
            }
        }
    }

    // Show the supported command-line syntax.
    private fun printUsage() {
        println("Usage: klyro [source-file.kly] [--max-steps N]")
        println("Without a file, the interactive prompt starts.")
    }
}
