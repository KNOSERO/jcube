plugins {
    `java-library`
}

dependencies {
    api(project(":lib:pubsub:common"))
    implementation(project(":lib:pubsub:core"))
    implementation(libs.spring.context)
}
