plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    compileOnly(project(":lib:logger"))
    compileOnly(libs.spring.context)
    compileOnly(libs.spring.kafka)
    compileOnly(kotlin("stdlib"))
    testImplementation(libs.spring.kafka)
    compileOnly(project(":lib:data"))
    compileOnly(libs.jakarta.persistence.api)
    compileOnly(libs.hibernate.core)
    compileOnly(libs.spring.jpa.repository)
    compileOnly(libs.querydsl.core)
    compileOnly(libs.spring.boot.autoconfigure)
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
    testImplementation(libs.spring.data.jpa)
    testImplementation(libs.hibernate.envers)
    testImplementation(libs.spring.data.envers)
    testImplementation(libs.blaze.api)
    testImplementation(libs.blaze.spring)
    testImplementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    testRuntimeOnly(libs.blaze.impl)
    testRuntimeOnly(libs.blaze.core.impl)
    testRuntimeOnly(libs.spring.aspects)
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly(libs.blaze.hibernate.modern)
    } else {
        testRuntimeOnly(libs.blaze.hibernate)
    }
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly("org.springframework.boot:spring-boot-kafka")
    }
    compileOnly(libs.jackson.databind)
    compileOnly(libs.spring.tx)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
