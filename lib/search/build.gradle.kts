plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    compileOnly(libs.spring.data.elasticsearch)
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(kotlin("stdlib"))

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:elasticsearch"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
