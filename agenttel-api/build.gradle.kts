plugins {
    `java-library`
}

description = "AgentTel API - Annotations, enums, and attribute constants for agent-ready telemetry"

dependencies {
    api(platform(libs.otel.bom))
    api("io.opentelemetry:opentelemetry-api")
}
