plugins {
    `java-library`
}

description = "AgentTel Testing - Test utilities for asserting agent-ready telemetry"

dependencies {
    api(project(":agenttel-api"))

    api(platform(libs.otel.bom))
    api("io.opentelemetry:opentelemetry-sdk-testing")
    api(libs.junit.jupiter.api)
    api(libs.assertj.core)

    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-sdk-trace")
    implementation("io.opentelemetry:opentelemetry-sdk-logs")
}
