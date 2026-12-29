plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.spring.context)
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.data.redis.module)

    testImplementation(libs.spring.data.redis)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
