plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    testImplementation(project(":lib:event:common"))
    compileOnly(project(":lib:event:common"))
    implementation(project(":lib:outbox:common"))
    compileOnly(project(":lib:logger:api"))
    implementation(libs.jackson.databind)
    api(libs.spring.context)
    compileOnly(libs.spring.kafka)
    api(libs.spring.tx)
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation(libs.spring.kafka)
}
