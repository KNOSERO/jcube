plugins {
    `java-library`
}

dependencies {
    compileOnly(project(":lib:logger:common"))
    implementation(libs.spring.context)
}
