plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:logger"))

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.jackson.databind)
    testImplementation(libs.spring.tx)
    testImplementation(libs.spring.web)
    testImplementation(libs.spring.data.redis)
    testImplementation(libs.spring.test)
    testImplementation(libs.rest.assured)
    implementation(libs.jackson.databind)
    implementation(libs.spring.context)
    implementation(libs.spring.tx)
    implementation(libs.spring.web)
    implementation(libs.spring.boot.autoconfigure)
    implementation(libs.spring.data.redis)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
