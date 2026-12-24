@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    kotlin("plugin.serialization") version "2.4.0"
    kotlin("multiplatform") version "2.4.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.0"
    id("org.jetbrains.compose") version "1.12.2"
}

kotlin {
    jvmToolchain(21)
    jvm("desktop")
    wasmJs {
        browser {
            commonWebpackConfig { outputFileName = "dashboard.js" }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation("io.github.hvtklab.heroai:contract")
            implementation("io.ktor:ktor-client-core:3.6.2")
        }
        named("desktopMain") {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation("io.ktor:ktor-client-cio:3.6.2")
            }
        }
        named("desktopTest") {
            dependencies {
                implementation(kotlin("test"))
            }
        }
        wasmJsMain.dependencies {
            implementation("io.ktor:ktor-client-js:3.6.2")
        }
    }
}

compose.desktop {
    application {
        mainClass = "io.github.hvtklab.heroai.dashboard.DesktopKt"
    }
}
