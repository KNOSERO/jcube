plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:search:common"))
    implementation(project(":lib:search:common"))
    implementation(libs.spring.data.elasticsearch)

    testImplementation(project(":lib:search:api"))
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:elasticsearch"))
}
