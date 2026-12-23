plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:logger:core"))
}


dependencies {
    api(libs.spring.context)
}
