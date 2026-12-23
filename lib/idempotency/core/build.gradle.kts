plugins {
    `java-library`
}

dependencies {
    api(libs.idempotency.spring.boot.starter)
    implementation(project(":lib:cache:api"))
    implementation(libs.idempotency.inmemory)
    implementation(libs.spring.web)

    testImplementation(project(":lib:cache:core"))
    testImplementation(project(":lib:cache:api"))
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:common"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.rest.assured)
    testImplementation(libs.jackson.databind)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.data.redis)
}
