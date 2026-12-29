plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    implementation(libs.spring.data.elasticsearch)
    implementation(libs.spring.boot.autoconfigure)
    implementation(kotlin("stdlib"))

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:elasticsearch"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
