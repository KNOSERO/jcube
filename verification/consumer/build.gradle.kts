import org.gradle.api.attributes.Usage

plugins {
    java
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

val boot = providers.gradleProperty("springBootVersion").get()
val cloud = providers.gradleProperty("springCloudVersion").get()
val repository = providers.gradleProperty("jcubeRepository").get()

repositories {
    maven {
        url = uri(repository)
        content {
            includeGroupByRegex("""com\.ravcube\.jcube(\..*)?""")
        }
        if (providers.gradleProperty("useMavenPom").isPresent) {
            metadataSources {
                mavenPom()
                artifact()
                ignoreGradleMetadataRedirection()
            }
        }
    }
    if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
    }
    mavenCentral()
}

val expectedSpring by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

val requiredRuntimeModules = mapOf(
    "cache" to setOf("org.springframework.boot:spring-boot-autoconfigure"),
    "data" to setOf("org.springframework.boot:spring-boot-starter-data-jpa",
        "org.hibernate.orm:hibernate-envers", "com.blazebit:blaze-persistence-core-impl-jakarta"),
    "event" to setOf("com.ravcube.jcube:logger", "org.springframework.kafka:spring-kafka"),
    "logger" to setOf("org.springframework:spring-context"),
    "stream" to setOf("com.ravcube.jcube:logger", "org.springframework.boot:spring-boot-starter-data-redis"),
    "search" to setOf("org.springframework.boot:spring-boot-starter-data-elasticsearch"),
    "security" to setOf("org.springframework.boot:spring-boot-starter-oauth2-resource-server",
        "io.github.josipmusa:idempotency-spring-boot-starter"),
    "eureka" to setOf("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client"),
)

val libraryRuntimes = requiredRuntimeModules.keys.associateWith { library ->
    configurations.create("${library}RuntimeVerification") {
        isCanBeConsumed = false
        isCanBeResolved = true
        attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named<Usage>(Usage.JAVA_RUNTIME))
    }.also { configuration ->
        dependencies.add(configuration.name, dependencies.platform("org.springframework.boot:spring-boot-dependencies:$boot"))
        dependencies.add(configuration.name, dependencies.platform("org.springframework.cloud:spring-cloud-dependencies:$cloud"))
        dependencies.add(configuration.name, "com.ravcube.jcube:$library:1.2.3")
    }
}

dependencies {
    implementation(enforcedPlatform("org.springframework.boot:spring-boot-dependencies:$boot"))
    implementation(enforcedPlatform("org.springframework.cloud:spring-cloud-dependencies:$cloud"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube:cache")
    implementation("com.ravcube.jcube:data")
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:logger")
    implementation("com.ravcube.jcube:stream")
    implementation("com.ravcube.jcube:eureka")
    implementation("com.ravcube.jcube:search")
    implementation("com.ravcube.jcube:security")
    // The consumer directly references these public types.
    implementation("com.ravcube.jcube:logger")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("com.querydsl:querydsl-core:5.1.0")
    add(expectedSpring.name, platform("org.springframework.boot:spring-boot-dependencies:$boot"))
    add(expectedSpring.name, "org.springframework:spring-context")
}

tasks.register("verifySpringSelection") {
    dependsOn(tasks.compileJava, tasks.compileTestJava)
    doLast {
        fun springVersion(configuration: Configuration) = configuration.incoming.resolutionResult
            .allComponents.mapNotNull { it.moduleVersion }
            .single { it.group == "org.springframework" && it.name == "spring-context" }.version
        val expected = springVersion(expectedSpring)
        val actual = springVersion(configurations.runtimeClasspath.get())
        check(actual == expected) { "Expected spring-context $expected, got $actual" }
        val runtimeModules = configurations.runtimeClasspath.get().incoming.resolutionResult
            .allComponents.mapNotNull { it.moduleVersion }
            .map { "${it.group}:${it.name}" }.toSet()
        val expectedModules = setOf(
            "com.ravcube.jcube:cache",
            "com.ravcube.jcube:data",
            "com.ravcube.jcube:event",
            "com.ravcube.jcube:eureka",
            "com.ravcube.jcube:search",
            "com.ravcube.jcube:security",
            "org.springframework.data:spring-data-redis",
            "org.springframework.kafka:spring-kafka"
        )
        check(runtimeModules.containsAll(expectedModules)) {
            "Missing runtime modules: ${expectedModules - runtimeModules}"
        }
        libraryRuntimes.forEach { (library, configuration) ->
            val modules = configuration.incoming.resolutionResult.allComponents
                .mapNotNull { it.moduleVersion }.map { "${it.group}:${it.name}" }.toSet()
            val missing = requiredRuntimeModules.getValue(library) - modules
            check(missing.isEmpty()) { "$library is missing runtime dependencies: $missing" }
            if (library == "event") {
                check("com.ravcube.jcube:data" !in modules) { "Event must keep Data optional" }
            }
            if (library == "security") {
                check("com.ravcube.jcube:cache" !in modules) { "Security must keep Cache optional" }
            }
        }
        println("JCube consumer resolved spring-context $actual for Boot $boot")
    }
}
