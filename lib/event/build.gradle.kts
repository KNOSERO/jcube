plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    implementation(project(":lib:logger"))
    api(libs.spring.context)
    implementation(libs.spring.kafka)
    testImplementation(libs.spring.kafka)
    implementation(project(":lib:data"))
    implementation(libs.spring.boot.autoconfigure)
    annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    annotationProcessor(libs.jakarta.persistence.api)
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    testImplementation(project(":lib:logger"))
    testImplementation(project(":test:kafka"))
    testImplementation(project(":test:postgresql"))
    testImplementation(project(":test:awaitility"))
    testImplementation(libs.spring.jdbc)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.tx)
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly("org.springframework.boot:spring-boot-kafka")
    }
    implementation(libs.jackson.databind)
    api(libs.spring.tx)
}
