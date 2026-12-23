plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:data:core"))
    api(project(":lib:data:common"))

    api(libs.spring.data.jpa)
    api(libs.querydsl.core)
    api(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    api(libs.blaze.api)
    api(libs.blaze.spring)

    testImplementation(project(":test:postgresql"))
    testAnnotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    testAnnotationProcessor(libs.jakarta.persistence.api)
    testAnnotationProcessor(libs.jakarta.annotation.api)
}
