
plugins {
    kotlin("jvm") version "2.3.21"
    application
    jacoco
}

group = "ie.setu"
version = "0.2.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("com.formdev:flatlaf:3.8")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("MainKt")
}

tasks.test {
    useJUnitPlatform()
}

// Additional Gradle tasks for project documentation and verification.
tasks.register("projectInfo") {
    group = "studyflow"
    description = "Prints information about the StudyFlow project"
    doLast {
        println("StudyFlow v${project.version} — Kotlin Swing study organiser")
    }
}

tasks.register("verifyStudyFlow") {
    group = "verification"
    description = "Builds StudyFlow and runs all unit tests"
    dependsOn("build")
}

jacoco {
    toolVersion = "0.8.14"
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}
