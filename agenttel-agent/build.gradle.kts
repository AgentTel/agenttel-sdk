plugins {
    `java-library`
}

description = "AgentTel Agent - AI agent interface layer with MCP server, health aggregation, and incident context"

dependencies {
    api(project(":agenttel-core"))

    api(platform(libs.otel.bom))
    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-sdk-trace")
    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)

    // MCP server - uses simple HTTP/SSE via built-in JDK HttpServer (no extra deps)

    testImplementation(platform(libs.otel.bom))
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
}
