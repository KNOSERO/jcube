plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    api(libs.jakarta.persistence.api)
    api(libs.hibernate.core)
    api(libs.hibernate.envers)
    api(libs.spring.data.jpa)
    api(libs.querydsl.core)
    api(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    api(libs.blaze.api)
    api(libs.blaze.spring)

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
    implementation(libs.spring.data.jpa)
    implementation(libs.spring.data.envers)
    implementation(libs.querydsl.core)
    implementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    implementation(libs.blaze.api)
    implementation(libs.blaze.spring)
    implementation(libs.blaze.querydsl)
    runtimeOnly(libs.blaze.impl)
    runtimeOnly(libs.spring.aspects)
    if (springBootVersion.get().startsWith("4.")) {
        runtimeOnly(libs.blaze.hibernate.modern)
    } else {
        runtimeOnly(libs.blaze.hibernate)
    }
}
