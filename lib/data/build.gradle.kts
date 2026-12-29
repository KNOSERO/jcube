plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    compileOnly(libs.jakarta.persistence.api)
    compileOnly(libs.hibernate.core)
    compileOnly(libs.hibernate.envers)
    compileOnly(libs.spring.jpa.repository)
    compileOnly(libs.spring.data.jpa)
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.data.envers)
    compileOnly(libs.querydsl.core)
    compileOnly(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    compileOnly(libs.blaze.api)
    compileOnly(libs.blaze.spring)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    annotationProcessor(libs.jakarta.persistence.api)
    annotationProcessor(libs.jakarta.annotation.api)
    testImplementation(project(":test:postgresql"))
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
    testAnnotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    testAnnotationProcessor(libs.jakarta.persistence.api)
    testAnnotationProcessor(libs.jakarta.annotation.api)
    testRuntimeOnly(libs.blaze.impl)
    testRuntimeOnly(libs.blaze.core.impl)
    testRuntimeOnly(libs.spring.aspects)
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly(libs.blaze.hibernate.modern)
    } else {
        testRuntimeOnly(libs.blaze.hibernate)
    }
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
