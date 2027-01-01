plugins {
    `java-library`
}

description = "AgentTel Agentic - Observability for AI agent lifecycle, orchestration, and reasoning"

dependencies {
    api(project(":agenttel-api"))

    api(platform(libs.otel.bom))
    api("io.opentelemetry:opentelemetry-api")
    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-sdk-trace")
    implementation(libs.slf4j.api)

    testImplementation(project(":agenttel-genai"))
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
}
