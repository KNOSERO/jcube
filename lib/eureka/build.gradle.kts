plugins {
    `java-library`
}

dependencies {
    implementation(libs.spring.cloud.starter.eureka.client)

    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.web)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:eureka"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
