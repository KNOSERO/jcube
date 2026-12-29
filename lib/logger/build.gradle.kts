plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.spring.context)
    compileOnly(libs.spring.boot.autoconfigure)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
