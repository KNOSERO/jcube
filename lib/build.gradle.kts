plugins {
    `java-library`
}

val isCiBuild = providers.environmentVariable("CI")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)

apply(from = rootProject.file("gradle/library-structure.gradle.kts"))

subprojects {
    val libraryProject = this
    val modulePath = path.removePrefix(":lib:").split(':')
    group = (listOf("com.ravcube.jcube.lib") + modulePath.dropLast(1)).joinToString(".")
    version = providers.gradleProperty("releaseVersion").orElse("1.0.0-SNAPSHOT").get()

    val common = if (name == "api") {
        rootProject.findProject("${path.substringBeforeLast(":")}:common")
    } else null
    if (common != null) {
        pluginManager.withPlugin("java-library") {
            extensions.configure<SourceSetContainer> {
                named("main") {
                    java.srcDir(common.file("src/main/java"))
                    resources.srcDir(common.file("src/main/resources"))
                }
            }
        }
        pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
                sourceSets.named("main") { kotlin.srcDir(common.file("src/main/kotlin")) }
            }
        }
    }

    tasks.withType<Test>().configureEach {
        outputs.upToDateWhen { false }
        testLogging {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showCauses = true
            showStackTraces = true
            showStandardStreams = isCiBuild.get()
        }
    }

    pluginManager.withPlugin("java-library") {
        if (libraryProject.name != "common") {
            libraryProject.apply(from = rootProject.file("gradle/library-publishing.gradle.kts"))
        }
        tasks.named("check") {
            dependsOn(project(":lib").tasks.named("verifyLibraryStructure"))
        }
    }
}

tasks.named("check") {
    dependsOn("verifyLibraryStructure")
}
