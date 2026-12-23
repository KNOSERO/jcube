plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:cache:core"))
    implementation(libs.spring.context)
}
