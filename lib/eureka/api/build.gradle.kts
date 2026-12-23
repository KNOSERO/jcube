plugins {
    `java-library`
}

dependencies {
    api(libs.spring.cloud.starter.openfeign)
    compileOnly(project(":lib:eureka:core"))
}
