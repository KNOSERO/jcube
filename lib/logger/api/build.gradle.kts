plugins {
    `java-library`
}

dependencies {
    api(project(":lib:logger:common"))
    compileOnly(project(":lib:logger:core"))
}


dependencies {
    api(libs.spring.context)
}
