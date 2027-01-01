plugins {
    java
    id("org.springframework.boot") version "3.5.16"
    id("io.spring.dependency-management") version "1.1.7"
}

description = "AgentTel Spring Boot Example - Demo payment service"

// A newer Tomcat 10.1 patch than the one Spring Boot manages, for its security fixes
extra["tomcat.version"] = "10.1.63"

// Spring Boot manages older OpenTelemetry versions than this build declares, so
// import the build's OpenTelemetry BOMs here to make its versions win
dependencyManagement {
    imports {
        mavenBom("io.opentelemetry:opentelemetry-bom:${rootProject.extra["otelVersion"]}")
        mavenBom("io.opentelemetry.instrumentation:opentelemetry-instrumentation-bom:${rootProject.extra["otelInstrumentationVersion"]}")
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
