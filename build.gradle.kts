plugins {
    kotlin("jvm") version "2.3.0"
    application
    id("org.graalvm.buildtools.native") version "1.1.0"
}

application {
    mainClass.set("MainKt")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test")
}

tasks.test {
    useJUnitPlatform()
}