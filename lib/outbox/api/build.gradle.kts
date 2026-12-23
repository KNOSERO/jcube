plugins {
    `java-library`
}

dependencies {
    testImplementation(project(":lib:outbox:core"))
    api(project(":lib:outbox:common"))
    compileOnly(project(":lib:event:api"))
    compileOnly(project(":lib:outbox:core"))
    api(libs.spring.context)
}
