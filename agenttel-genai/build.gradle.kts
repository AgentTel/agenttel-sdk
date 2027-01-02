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

    // Raise what these compile-only targets bring onto the compile classpath
    // (Jackson 2.18.2, Micrometer 1.14.3, Reactor 3.7.2, all with published
    // advisories) to patched versions. Nothing here is published: compileOnly
    // dependencies are not in the POM or the Gradle module metadata
    compileOnly(platform(libs.jackson.bom))
    constraints {
        add("compileOnly", libs.micrometer.core) {
            because("Micrometer 1.14.x has a high-severity denial-of-service advisory with no 1.14 fix")
        }
        add("compileOnly", libs.reactor.core) {
            because("Reactor Core 3.7.x has two stream-hang advisories with no 3.7 fix")
        }
    }

    // Test dependencies
    testImplementation(platform(libs.otel.bom))
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
    // Need LangChain4j on test classpath for mocking
    testImplementation(libs.langchain4j.core)
}
