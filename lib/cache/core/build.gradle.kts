plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:cache:common"))
    implementation(project(":lib:cache:common"))
    implementation(libs.spring.data.redis.module)
    implementation(libs.spring.context)

    testImplementation(libs.spring.data.redis)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(project(":lib:cache:api"))
}
