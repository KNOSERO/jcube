plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:logger:common"))
    compileOnly(project(":lib:logger:common"))
    implementation(libs.spring.context)
}
