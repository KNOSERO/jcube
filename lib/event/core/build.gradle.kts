plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    testImplementation(project(":lib:event:common"))
    implementation(project(":lib:event:common"))
    implementation(project(":lib:outbox:common"))
    implementation(project(":lib:logger:api"))
    implementation(libs.jackson.databind)
    api(libs.spring.context)
    implementation(libs.spring.kafka)
    api(libs.spring.tx)
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation(libs.spring.kafka)
}
