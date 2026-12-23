plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:pubsub:core"))
    implementation(libs.spring.context)
}
