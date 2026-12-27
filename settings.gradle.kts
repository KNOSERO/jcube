pluginManagement {
    repositories {
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "jcube"
include("bom")
include("lib")
include("lib:cache")
include("lib:data")
include("lib:eureka")
include("lib:event")
include("lib:logger")
include("lib:search")
include("lib:security")
include("lib:stream")
include("test:elasticsearch")
include("test:awaitility")
include("test:common")
include("test:eureka")
include("test:kafka")
include("test:keycloak")
include("test:postgresql")
include("test:redis")
