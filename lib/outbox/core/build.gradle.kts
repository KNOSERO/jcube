plugins {
    `java-library`
}

dependencies {
    compileOnly(project(":lib:outbox:common"))
    compileOnly(project(":lib:data:api"))
    compileOnly(project(":lib:logger:api"))
    implementation(libs.jackson.databind)
    implementation(libs.spring.context)
    implementation(libs.spring.boot.autoconfigure)
    implementation(libs.spring.tx)

    annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    annotationProcessor(libs.jakarta.persistence.api)
}
