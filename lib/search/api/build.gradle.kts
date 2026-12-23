plugins {
    `java-library`
}

dependencies {
    api(project(":lib:search:common"))
    compileOnly(project(":lib:search:core"))
    api(libs.spring.data.elasticsearch)
}
