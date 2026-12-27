plugins {
    `java-library`
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.spring.data.redis.module)

    testImplementation(libs.spring.data.redis)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
}
