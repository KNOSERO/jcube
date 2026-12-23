plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    implementation(project(":lib:search:core"))
    api(libs.spring.data.elasticsearch)
}
