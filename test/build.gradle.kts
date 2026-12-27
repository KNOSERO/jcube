subprojects {
    group = "com.ravcube.jcube.test"
    version = providers.gradleProperty("releaseVersion").orElse("1.0.0-SNAPSHOT").get()
    // Publikacja modułów testowych jest wyłączona.
    // pluginManager.withPlugin("java-library") {
    //     apply(from = rootProject.file("gradle/library-publishing.gradle.kts"))
    // }
}
