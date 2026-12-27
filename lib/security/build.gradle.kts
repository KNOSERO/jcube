plugins {
    `java-library`
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.spring.boot.security)
    implementation(libs.spring.boot.oauth2.resource.server)
    implementation(libs.spring.web)
    implementation(libs.jakarta.servlet.api)

    api(libs.idempotency.spring.boot.starter)
    implementation(libs.idempotency.inmemory)
    implementation(project(":lib:cache"))
    api(libs.spring.cloud.starter.circuitbreaker.resilience4j)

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
