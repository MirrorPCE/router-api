import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm") version "2.2.21"
}

group = "com.mirror.router"
version = "0.9.0-rc2"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val demoSourceSet = sourceSets.create("demo") {
    compileClasspath += sourceSets["main"].output + configurations["runtimeClasspath"]
    runtimeClasspath += output + compileClasspath
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runDemo") {
    group = "application"
    description = "Runs the standalone Apache 2.0 contract, PII redaction, and three-state safety demo."
    classpath = demoSourceSet.runtimeClasspath
    mainClass.set("com.mirror.router.api.demo.ContractDemoKt")
}
