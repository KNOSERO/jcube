plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    implementation(project(":lib:logger"))
    implementation(libs.spring.context)
    implementation(libs.spring.kafka)
    implementation(kotlin("stdlib"))
    compileOnly(project(":lib:data"))
    compileOnly(libs.jakarta.persistence.api)
    compileOnly(libs.hibernate.core)
    compileOnly(libs.spring.jpa.repository)
    compileOnly(libs.querydsl.core)
    implementation(libs.spring.boot.autoconfigure)
    annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    annotationProcessor(libs.jakarta.persistence.api)
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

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
        runtimeOnly("org.springframework.boot:spring-boot-kafka")
    }
    implementation(libs.jackson.databind)
    implementation(libs.spring.tx)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
