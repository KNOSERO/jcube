plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    api(project(":lib:event:common"))
    compileOnly(project(":lib:event:core"))
    implementation(project(":lib:outbox:common"))
    compileOnly(project(":lib:logger:api"))
    api(libs.spring.context)
    compileOnly(libs.spring.kafka)
    testImplementation(libs.spring.kafka)
    testImplementation(project(":lib:event:core"))
    testImplementation(project(":lib:outbox:api"))
    testImplementation(project(":lib:outbox:core"))
    testImplementation(project(":lib:data:api"))
    testImplementation(project(":lib:data:core"))
    testImplementation(project(":lib:logger:core"))
    testImplementation(project(":lib:logger:api"))
    testImplementation(project(":test:kafka"))
    testImplementation(project(":test:postgresql"))
    testImplementation(project(":test:awaitility"))
    testImplementation(libs.spring.jdbc)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.tx)
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly("org.springframework.boot:spring-boot-kafka")
    }
}
