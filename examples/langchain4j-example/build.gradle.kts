plugins {
    java
    application
}

description = "AgentTel LangChain4j Example - GenAI tracing with cost tracking"

application {
    mainClass.set("io.agenttel.example.langchain4j.GenAiTracingExample")
}

dependencies {
    implementation(project(":agenttel-core"))
    implementation(project(":agenttel-genai"))

    implementation(platform(libs.otel.bom))
    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-sdk-trace")
    implementation("io.opentelemetry:opentelemetry-exporter-logging")

    implementation(libs.langchain4j.core)

    // SLF4J simple for console logging
    implementation(libs.slf4j.simple)
}
