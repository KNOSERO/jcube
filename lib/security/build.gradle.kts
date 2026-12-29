plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.spring.context)
    compileOnly(libs.spring.boot.security)
    compileOnly(libs.spring.boot.oauth2.resource.server)
    compileOnly(libs.spring.web)
    compileOnly(libs.jakarta.servlet.api)

    compileOnly(libs.idempotency.spring.boot.starter)
    compileOnly(libs.idempotency.inmemory)
    compileOnly(project(":lib:cache"))
    compileOnly(libs.spring.cloud.starter.circuitbreaker.resilience4j)

    testImplementation(libs.spring.test)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(project(":lib:cache"))
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:common"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.rest.assured)
    testImplementation(libs.jackson.databind)
    testImplementation(libs.spring.data.redis)
    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.cloud.starter.loadbalancer)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
