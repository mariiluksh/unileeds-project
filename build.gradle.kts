plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)

    //these three are more verbose duplicates of the former three
    //kotlin("jvm") version "2.5.0"
    //kotlin("plugin.serialization") version "1.13.0"
    //id("io.ktor.plugin") version "3.6.2"
}

group = "com.example"
version = "1.0.0-SNAPSHOT"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

kotlin {
    jvmToolchain(21)
}
dependencies {
    implementation(ktorLibs.serialization.kotlinx.json)
    implementation(ktorLibs.server.config.yaml)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.netty)
    implementation(ktorLibs.server.pebble)
    implementation(libs.logback.classic)

    implementation(libs.kotlinx.datetime)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}

//needed to add this in in order to make tests run
tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}