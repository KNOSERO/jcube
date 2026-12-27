plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    api(libs.spring.data.elasticsearch)
    implementation(libs.spring.data.elasticsearch)

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:elasticsearch"))
}
