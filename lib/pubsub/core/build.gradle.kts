plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:pubsub:common"))
    implementation(libs.spring.data.redis.module)
    implementation(libs.spring.context)
}
