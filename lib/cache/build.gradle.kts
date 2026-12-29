plugins {
    `java-library`
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.data.redis.module)

    testImplementation(libs.spring.data.redis)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
