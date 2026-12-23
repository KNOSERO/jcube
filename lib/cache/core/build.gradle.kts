plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:cache:common"))
    compileOnly(project(":lib:cache:common"))
    compileOnly(libs.spring.data.redis.module)
    compileOnly(libs.spring.context)

    testImplementation(libs.spring.data.redis)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(project(":lib:cache:api"))
}
