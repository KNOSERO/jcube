plugins {
    `java-library`
}

dependencies {
    api(project(":lib:cache:common"))
    compileOnly(project(":lib:cache:core"))
    compileOnly(libs.spring.context)
}
