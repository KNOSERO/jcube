plugins {
    `java-library`
}

dependencies {
    api(project(":lib:pubsub:common"))
    compileOnly(project(":lib:pubsub:core"))
    compileOnly(libs.spring.context)
}
