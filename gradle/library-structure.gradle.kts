import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency

val verifyLibraryStructure by tasks.registering {
    group = "verification"
    description = "Verifies single-project library publications and dependency boundaries."
    notCompatibleWithConfigurationCache("Checks the configured project dependency graph.")

    doLast {
        val libraries = subprojects.filter { it.parent == project }
        val paths = libraries.map { it.path }.toSet()
        val violations = mutableListOf<String>()
        val graph = libraries.associate { library ->
            listOf("api", "compileOnlyApi").forEach { scope ->
                if (library.configurations.findByName(scope)?.dependencies?.isNotEmpty() == true) {
                    violations += "${library.path} must use implementation or compileOnly instead of $scope"
                }
            }
            if (library.subprojects.isNotEmpty()) {
                violations += "${library.path} must not contain Gradle subprojects"
            }
            if (library.group != "com.ravcube.jcube" || !library.pluginManager.hasPlugin("maven-publish")) {
                violations += "${library.path} must publish under com.ravcube.jcube"
            }
            val dependencies = listOf("api", "implementation", "compileOnly", "compileOnlyApi", "runtimeOnly")
                .flatMap { library.configurations.findByName(it)?.dependencies.orEmpty() }
                .filterIsInstance<ProjectDependency>()
                .map { it.path }
                .filter { it.startsWith(":lib:") }
                .toSet()
            dependencies.filterNot { it in paths }.forEach {
                violations += "${library.path} references unknown library $it"
            }
            library.path to dependencies
        }
        val visiting = linkedSetOf<String>()
        val visited = mutableSetOf<String>()
        fun visit(path: String) {
            if (path in visiting) {
                violations += "Library dependency cycle: ${(visiting + path).joinToString(" -> ")}"
                return
            }
            if (!visited.add(path)) return
            visiting += path
            graph[path].orEmpty().filter { it in paths }.forEach(::visit)
            visiting -= path
        }
        paths.forEach(::visit)
        if (violations.isNotEmpty()) {
            throw GradleException(violations.joinToString("\n - ", prefix = "Invalid library structure:\n - "))
        }
        logger.lifecycle("Verified ${libraries.size} single-project libraries.")
    }
}
