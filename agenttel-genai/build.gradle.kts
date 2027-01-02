plugins {
    `java-library`
}

description = "AgentTel GenAI - Instrumentation for AI/LLM frameworks and provider SDKs"

dependencies {
    api(project(":agenttel-core"))

    // OTel SDK (for SpanProcessor in Spring AI enricher)
    implementation(platform(libs.otel.bom))
    implementation("io.opentelemetry:opentelemetry-sdk-trace")

    // OTel GenAI semantic conventions (incubating)
    implementation(libs.otel.semconv.incubating)

    // Spring Boot auto-configuration support
    compileOnly(libs.spring.boot.autoconfigure)

    // GenAI frameworks - all compileOnly (users provide their own runtime versions)
    compileOnly(libs.spring.ai.core)
    compileOnly(libs.langchain4j.core)

    // Provider SDKs - compileOnly
    compileOnly(libs.anthropic.java)
    compileOnly(libs.openai.java)
    compileOnly(libs.bedrock.runtime)

    // Test dependencies
    testImplementation(platform(libs.otel.bom))
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
    // Need LangChain4j on test classpath for mocking
    testImplementation(libs.langchain4j.core)
}
