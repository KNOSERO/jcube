plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:outbox:core"))
    api(project(":lib:event:api"))
    implementation(project(":lib:outbox:core"))
    api(libs.spring.context)
}
