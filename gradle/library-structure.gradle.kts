import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.tasks.SourceSetContainer

val verifyLibraryStructure by tasks.registering {
    group = "verification"
    description = "Verifies common, API facade, and core implementation dependency boundaries."
    notCompatibleWithConfigurationCache(
        "The task validates the complete configured project dependency graph."
    )

    doLast {
        val productionConfigurations = setOf(
            "api",
            "implementation",
            "compileOnlyApi",
            "compileOnly",
            "runtimeOnly"
        )
        val libraryProjects = subprojects.filter { it.path.startsWith(":lib:") }
        val libraryPaths = libraryProjects.mapTo(mutableSetOf()) { it.path }
        val dependenciesByProject = libraryProjects.associate { libraryProject ->
            libraryProject.path to productionConfigurations
                .flatMap { configurationName ->
                    libraryProject.configurations
                        .findByName(configurationName)
                        ?.dependencies
                        ?.withType(ProjectDependency::class.java)
                        ?.map(ProjectDependency::getPath)
                        .orEmpty()
                }
                .toSet()
        }
        val violations = mutableListOf<String>()

        libraryProjects.filter { it.name == "common" }.forEach { common ->
            if (common.pluginManager.hasPlugin("maven-publish")) {
                violations += "${common.path} must be bundled in api and must not be published"
            }
        }

        val structuredFamilies = libraryPaths
            .mapNotNull { path ->
                val layer = path.substringAfterLast(":")
                path.substringBeforeLast(":").takeIf {
                    layer in setOf("api", "common", "core")
                }
            }
            .toSet()
            .filter { family ->
                setOf("api", "common", "core").all { layer ->
                    "$family:$layer" in libraryPaths
                }
            }

        structuredFamilies.forEach { family ->
            val api = "$family:api"
            val common = "$family:common"
            val core = "$family:core"

            val apiSources = project(api).extensions.getByType(SourceSetContainer::class.java)
                .named("main").get().java.srcDirs
            if (project(common).file("src/main/java") !in apiSources) {
                violations += "$api must include the sources of $common"
            }
            if (api in dependenciesByProject.getValue(core) &&
                core in dependenciesByProject.getValue(api)
            ) {
                violations += "$core and $api must not depend on each other"
            }
            if (common !in dependenciesByProject.getValue(core)) {
                violations += "$core must depend on $common"
            }
            if (api in dependenciesByProject.getValue(common)
                || core in dependenciesByProject.getValue(common)
            ) {
                violations += "$common must not depend on its api or core module"
            }
        }

        fun declaredProjects(path: String, configuration: String): Set<String> =
            project(path).configurations.findByName(configuration)
                ?.dependencies?.withType(ProjectDependency::class.java)
                ?.map(ProjectDependency::getPath)?.toSet().orEmpty()

        fun requirePublishedDependency(source: String, target: String) {
            if (target !in declaredProjects(source, "implementation") &&
                target !in declaredProjects(source, "api")
            ) {
                violations += "$source must depend on $target through implementation or api"
            }
            listOf("compileOnly", "runtimeOnly", "compileOnlyApi")
                .filter { target in declaredProjects(source, it) }
                .forEach { violations += "$source must not declare $target through $it" }
        }

        libraryPaths.filter { it.endsWith(":api") }.forEach { api ->
            val core = "${api.substringBeforeLast(":")}:core"
            if (core in libraryPaths && api !in dependenciesByProject.getValue(core)) {
                requirePublishedDependency(api, core)
            }
        }
        libraryPaths.filter { it.endsWith(":core") }.forEach { core ->
            val common = "${core.substringBeforeLast(":")}:common"
            if (common in libraryPaths && common !in declaredProjects(core, "compileOnly")) {
                violations += "$core must compile against $common through compileOnly"
            }
        }

        libraryPaths.filterNot { it.endsWith(":common") }.forEach { source ->
            listOf("api", "implementation", "runtimeOnly", "compileOnlyApi").forEach { configuration ->
                declaredProjects(source, configuration).filter { it.endsWith(":common") }
                    .forEach { violations += "$source must not publish $it through $configuration" }
            }
        }

        dependenciesByProject
            .filterKeys { it.endsWith(":common") }
            .forEach { (source, dependencies) ->
                dependencies
                    .filterNot { it.endsWith(":common") }
                    .forEach { target ->
                        violations += "$source may depend only on common library modules, not $target"
                    }
            }
        val forbiddenCommonDependencyGroups = setOf(
            "co.elastic", "io.micrometer", "jakarta.persistence", "jakarta.servlet",
            "org.apache.kafka", "org.elasticsearch", "org.hibernate",
            "org.springframework", "org.testcontainers"
        )

        libraryProjects
            .filter { it.path.endsWith(":common") }
            .forEach { commonProject ->
                productionConfigurations
                    .mapNotNull(commonProject.configurations::findByName)
                    .flatMap { it.dependencies }
                    .filterNot { it is ProjectDependency }
                    .filter { dependency ->
                        forbiddenCommonDependencyGroups.any { forbiddenGroup ->
                            dependency.group == forbiddenGroup
                                || dependency.group?.startsWith("$forbiddenGroup.") == true
                        }
                    }
                    .forEach { dependency ->
                        violations += "${commonProject.path} must not depend on " +
                            "technical library ${dependency.group}:${dependency.name}"
                    }
            }

        dependenciesByProject
            .filterKeys { it.endsWith(":core") }
            .forEach { (source, dependencies) ->
                val sourceFamily = source.substringBeforeLast(":")
                dependencies
                    .filter { it.endsWith(":core") }
                    .filterNot { it.substringBeforeLast(":") == sourceFamily }
                    .forEach { target ->
                        violations += "$source must not depend on implementation module $target"
                    }
            }

        libraryPaths.filter { it.endsWith(":api") || it.endsWith(":core") }.forEach { source ->
            val family = source.substringBeforeLast(":")
            dependenciesByProject.getValue(source)
                .filter { it.endsWith(":api") && it.substringBeforeLast(":") != family }
                .forEach { requirePublishedDependency(source, it) }
            dependenciesByProject.getValue(source)
                .filter { it.endsWith(":core") && it.substringBeforeLast(":") != family }
                .forEach { violations += "$source may use $it only in tests" }
        }

        val visiting = linkedSetOf<String>()
        val visited = mutableSetOf<String>()

        fun visit(path: String) {
            if (path in visiting) {
                val cycle = (visiting.dropWhile { it != path } + path).joinToString(" -> ")
                violations += "production library dependency cycle: $cycle"
                return
            }
            if (!visited.add(path)) {
                return
            }

            visiting += path
            dependenciesByProject.getValue(path)
                .filter { it in libraryPaths }
                .forEach(::visit)
            visiting -= path
        }

        libraryPaths.forEach(::visit)

        if (violations.isNotEmpty()) {
            throw GradleException(
                violations.distinct().sorted().joinToString(
                    separator = "\n - ",
                    prefix = "Invalid library module structure:\n - "
                )
            )
        }

        logger.lifecycle(
            "Verified ${libraryProjects.size} library modules and " +
                "${structuredFamilies.size} api/common/core families."
        )
    }
}
