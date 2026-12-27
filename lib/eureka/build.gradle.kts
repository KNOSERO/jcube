plugins {
    `java-library`
}

dependencies {
    api(libs.spring.cloud.starter.openfeign)
    implementation(libs.spring.cloud.starter.eureka.client)
    implementation(libs.jackson.databind)

    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.web)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:eureka"))
}
