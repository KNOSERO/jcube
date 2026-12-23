plugins {
    `java-library`
}

dependencies {
    api(project(":lib:security:common"))
    compileOnly(project(":lib:security:core"))
    implementation(libs.spring.context)
}
