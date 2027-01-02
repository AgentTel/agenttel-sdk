// The Spring Boot Gradle plugin's own classpath (build only): bootBuildImage's
// Docker client and the plugin's Jackson and commons-lang3 have published advisories
buildscript {
    dependencies {
        classpath(platform(libs.jackson.bom))
        constraints {
            add("classpath", libs.httpclient5) {
                because("httpclient5 before 5.6.4 can skip TLS hostname verification")
            }
            add("classpath", libs.httpcore5) {
                because("httpcore5 before 5.4.3 has a header-parsing denial-of-service advisory")
            }
            add("classpath", libs.httpcore5.h2) {
                because("httpcore5-h2 before 5.4.3 has an HTTP/2 header denial-of-service advisory")
            }
            add("classpath", libs.commons.lang3) {
                because("commons-lang3 before 3.18.0 has an uncontrolled-recursion advisory")
            }
        }
    }
}

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

description = "AgentTel Spring Boot Example - Demo payment service"

// Newer patches than the ones Spring Boot manages, for their security fixes
extra["tomcat.version"] = libs.versions.tomcat.get()
extra["commons-lang3.version"] = libs.versions.commons.lang3.get()
extra["log4j2.version"] = libs.versions.log4j.get()

// Spring Boot manages older OpenTelemetry and Jackson versions than this build
// declares, so import the build's BOMs here to make its versions win
dependencyManagement {
    imports {
        mavenBom("com.fasterxml.jackson:jackson-bom:${libs.versions.jackson.get()}")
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
