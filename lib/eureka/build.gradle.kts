plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.spring.cloud.starter.openfeign)
    compileOnly(libs.spring.cloud.starter.eureka.client)
    compileOnly(libs.jackson.databind)

    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.web)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:eureka"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
