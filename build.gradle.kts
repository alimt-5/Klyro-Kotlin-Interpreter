plugins {
    kotlin("jvm") version "2.1.21"
    application
}

repositories { mavenCentral() }

kotlin { jvmToolchain(17) }

application { mainClass.set("MainKt") }

tasks.register<JavaExec>("testKlyro") {
    group = "verification"
    description = "Runs the Klyro interpreter regression tests."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("klyro.KlyroTestRunnerKt")
    dependsOn("testClasses")
}
