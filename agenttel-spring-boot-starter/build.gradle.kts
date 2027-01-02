plugins {
    `java-library`
}

description = "AgentTel Spring Boot Starter - Auto-configuration for agent-ready telemetry"

dependencies {
    api(project(":agenttel-core"))

    api(platform(libs.spring.boot.bom))
    api(platform(libs.otel.bom))
    api(platform(libs.otel.instrumentation.bom))

    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("org.springframework:spring-web")
    compileOnly("org.springframework:spring-webmvc")
    compileOnly("jakarta.servlet:jakarta.servlet-api")
    implementation("io.opentelemetry.instrumentation:opentelemetry-spring-boot-starter")

    // Spring Boot 3.5 manages log4j 2.24.3, which spring-boot-starter-logging brings
    // in through log4j-to-slf4j. Your application's own Spring Boot dependency
    // management still chooses the version at runtime
    constraints {
        implementation(libs.log4j.api) {
            because("log4j-api before 2.25.5 mis-encodes non-finite numbers in MapMessage JSON")
        }
        implementation(libs.log4j.to.slf4j) {
            because("kept on the same log4j release as log4j-api")
        }
    }

    compileOnly(project(":agenttel-agent"))
    compileOnly(project(":agenttel-agentic"))

    annotationProcessor(libs.spring.boot.autoconfigure.processor)
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(project(":agenttel-agentic"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-web")
    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")
    // Spring Boot's BOM sets the JUnit version here; the launcher must match it
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // The tests run on patched Jackson and Tomcat rather than the versions
    // Spring Boot 3.5 manages, which have published advisories
    testImplementation(platform(libs.jackson.bom))
    constraints {
        testImplementation(libs.tomcat.embed.core) {
            because("Spring Boot 3.5 manages Tomcat 10.1.55, which has critical authentication and authorization bypass advisories")
        }
        testImplementation(libs.tomcat.embed.websocket) {
            because("kept on the same Tomcat release as tomcat-embed-core")
        }
    }
}
