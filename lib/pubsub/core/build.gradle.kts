plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:pubsub:common"))
    compileOnly(project(":lib:pubsub:common"))
    implementation(libs.spring.data.redis.module)
    implementation(libs.spring.context)
}
