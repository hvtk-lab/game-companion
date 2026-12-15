plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

kotlin { jvmToolchain(21) }

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}

val generateSite by tasks.registering(JavaExec::class) {
    group = "build"
    description = "Validate the translations and generate the static player guide."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("GuideKt")
    val rendered = layout.buildDirectory.dir("site")
    outputs.dir(rendered)
    args(rendered.get().asFile.absolutePath)
}
