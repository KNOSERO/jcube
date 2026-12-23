plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:security:core"))
    implementation(libs.spring.context)
}
