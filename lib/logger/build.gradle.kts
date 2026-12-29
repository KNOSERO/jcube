plugins {
    `java-library`
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.spring.boot.autoconfigure)
}

configurations.testImplementation {
    extendsFrom(configurations.compileOnly.get())
}
