plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization")
}

kotlin {
    js {
        browser {
            commonWebpackConfig { outputFileName = "guide.js" }
        }
        binaries.executable()
    }
    sourceSets.jsMain.dependencies {
        implementation("org.jetbrains.kotlinx:kotlinx-html:0.12.0")
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    }
}

// Keep GitHub Pages deep links working on a fresh visit or reload.
tasks.named<ProcessResources>("jsProcessResources") {
    val guide = "guide/heroes-have-souls"
    val locales = file("src/jsMain/resources/content").listFiles().orEmpty().filter { it.extension == "json" }
    for (path in listOf("", guide) + locales.map { "$guide/${it.nameWithoutExtension}" }) {
        from("src/jsMain/index.html") {
            if (path.isNotEmpty()) into(path)
            expand("root" to "../".repeat(path.count { it == '/' } + if (path.isEmpty()) 0 else 1))
        }
    }
    from(rootProject.file("workshop/images/raw")) {
        include("*.png")
        into("assets/images")
    }
}
