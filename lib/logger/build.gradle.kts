plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.spring.context)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
