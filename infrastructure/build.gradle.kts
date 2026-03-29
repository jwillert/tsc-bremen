import dev.jwillert.gradle.k8s.k8sPortForward

plugins {
    id("dev.jwillert.cloudnativepg")
    id("dev.jwillert.helm")
    id("dev.jwillert.workspace")
}

data class ClusterEnv(
    val name: String,
    val namespace: String,
    val kubeContext: String,
)

data class PostgresEnv(
    val valueFiles: List<String>,
    val localPort: Int
)

val postgresEnvironments = mapOf(
    "local" to PostgresEnv(
        valueFiles = listOf(
            "helm/database-chart/values.yaml",
            "helm/database-chart/values-kind.yaml"
        ),
        localPort = 5432
    ),
    "prod" to PostgresEnv(
        valueFiles = listOf(
            "helm/database-chart/values.yaml",
        ),
        localPort = 5434
    ),
)

val serverEnvironments = mapOf(
    "local" to listOf(
        "helm/server-chart/values.yaml",
        "helm/server-chart/values-kind.yaml"
    ),
    "prod" to listOf(
        "helm/server-chart/values.yaml",
        "helm/server-chart/values-prod.yaml"
    ),
)

val clusterEnvironments = mapOf(
    "local" to ClusterEnv(
        name = "local",
        namespace = "tsc-bremen",
        kubeContext = "kind-kind",
    ),
    "prod" to ClusterEnv(
        name = "prod",
        namespace = "tsc-bremen-prod",
        kubeContext = "k3d-jwillert-prod",
    )
)


val currentEnv = project.findProperty("env")?.toString() ?: "local"
//val currentEnv = "prod"
val config = clusterEnvironments[currentEnv] ?: error("Unknown environment: $currentEnv")
val postgresConfig = postgresEnvironments[currentEnv] ?: error("Unknown environment: $currentEnv")
val serverConfig = serverEnvironments[currentEnv] ?: error("Unknown environment: $currentEnv")

helm  {
    defaultNamespace = config.namespace
    defaultKubeContext = config.kubeContext

    upgrade("database") {
        releaseName = "database"
        chartPath = "helm/database-chart"
        valueFiles = postgresConfig.valueFiles
        createNamespace = true
    }

    upgrade("server") {
        releaseName = "server"
        chartPath = "helm/server-chart"
        valueFiles = serverConfig
        createNamespace = true
    }
}

k8sPortForward("database") {
    serviceName = "pg-tsc-bremen-rw"
    context = config.kubeContext
    namespace = config.namespace
    localPort = postgresConfig.localPort
    remotePort = 5432
}

k8sPortForward("server") {
    context = config.kubeContext
    serviceName = "server-ktor-app"
    namespace = "coralive"
    localPort = 8080
    remotePort = 8080
}