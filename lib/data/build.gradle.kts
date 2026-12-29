plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    implementation(libs.spring.data.jpa)
    implementation(libs.hibernate.envers)
    implementation(libs.spring.data.envers)
    implementation(libs.querydsl.core)
    implementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    implementation(libs.blaze.api)
    implementation(libs.blaze.spring)
    runtimeOnly(libs.blaze.impl)
    runtimeOnly(libs.blaze.core.impl)
    runtimeOnly(libs.spring.aspects)
    if (springBootVersion.get().startsWith("4.")) {
        runtimeOnly(libs.blaze.hibernate.modern)
    } else {
        runtimeOnly(libs.blaze.hibernate)
    }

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
