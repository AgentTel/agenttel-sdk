plugins {
    `java-library`
}

description = "AgentTel Core - Runtime engine for agent-ready telemetry enrichment"

dependencies {
    api(project(":agenttel-api"))

    api(platform(libs.otel.bom))
    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-sdk-trace")
    implementation("io.opentelemetry:opentelemetry-sdk-logs")
    implementation("io.opentelemetry:opentelemetry-sdk-extension-autoconfigure-spi")
    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)

    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
}
