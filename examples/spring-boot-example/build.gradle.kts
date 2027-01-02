plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

description = "AgentTel Spring Boot Example - Demo payment service"

// A newer Tomcat 10.1 patch than the one Spring Boot manages, for its security fixes
extra["tomcat.version"] = "10.1.63"

// Spring Boot manages older OpenTelemetry versions than this build declares, so
// import the build's OpenTelemetry BOMs here to make its versions win
dependencyManagement {
    imports {
        mavenBom("io.opentelemetry:opentelemetry-bom:${libs.versions.otel.bom.get()}")
        mavenBom("io.opentelemetry.instrumentation:opentelemetry-instrumentation-bom:${libs.versions.otel.instrumentation.bom.get()}")
    }
}

dependencies {
    implementation(project(":agenttel-spring-boot-starter"))
    implementation(project(":agenttel-agent"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("io.opentelemetry.instrumentation:opentelemetry-spring-boot-starter")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.17")

    testImplementation(project(":agenttel-testing"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
}
