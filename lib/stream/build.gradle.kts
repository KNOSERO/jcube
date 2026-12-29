plugins {
    `java-library`
}

dependencies {
    compileOnly(project(":lib:logger"))
    testImplementation(project(":lib:logger"))

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.jackson.databind)
    testImplementation(libs.spring.tx)
    testImplementation(libs.spring.web)
    testImplementation(libs.spring.data.redis)
    testImplementation(libs.spring.test)
    testImplementation(libs.rest.assured)
    compileOnly(libs.jackson.databind)
    compileOnly(libs.spring.context)
    compileOnly(libs.spring.tx)
    compileOnly(libs.spring.web)
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.data.redis.module)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
