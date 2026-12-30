import klyro.Cli

// This is where the Klyro application starts. I delegate command-line handling to the CLI.
fun main(args: Array<String>) {
    kotlin.system.exitProcess(Cli.run(args))
}