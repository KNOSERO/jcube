plugins {
    `java-library`
}

dependencies {
    compileOnly(project(":lib:pubsub:common"))
    compileOnly(libs.spring.data.redis.module)
    compileOnly(libs.spring.context)
}
