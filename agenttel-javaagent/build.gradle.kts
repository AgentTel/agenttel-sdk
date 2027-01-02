// The Shadow plugin's own classpath (build only, never in an artifact): the
// log4j-core 2.24.3 and plexus-utils 4.0.2 it brings have published advisories
buildscript {
    dependencies {
        classpath(platform(libs.log4j.bom))
        constraints {
            add("classpath", libs.plexus.utils) {
                because("plexus-utils before 4.0.3 has a high-severity path traversal advisory")
            }
        }
    }
}

plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.0.0-beta12"
}

description = "AgentTel JavaAgent — zero-code agent-ready telemetry (bundles OTel javaagent)"

// Configuration for the upstream OTel javaagent
val otel: Configuration by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}

// Runtime classpath of the plain Spring Boot app started by JavaagentIntegrationTest
// (no AgentTel or OpenTelemetry on it; AgentTel is attached with -javaagent)
val integrationApp: Configuration by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}

dependencies {
    implementation(project(":agenttel-core"))

    implementation(platform(libs.otel.bom))
    implementation("io.opentelemetry:opentelemetry-sdk-extension-autoconfigure-spi")

    implementation(libs.jackson.databind)
    implementation(libs.jackson.dataformat.yaml)

    testImplementation("io.opentelemetry:opentelemetry-sdk-testing")

    testCompileOnly(platform(libs.spring.boot.bom))
    testCompileOnly("org.springframework.boot:spring-boot-starter-web")
    integrationApp(platform(libs.spring.boot.bom))
    integrationApp("org.springframework.boot:spring-boot-starter-web")

    // The test app runs on patched Jackson, Tomcat and log4j-api rather than the
    // versions Spring Boot 3.5 manages, which have published advisories
    testCompileOnly(platform(libs.jackson.bom))
    integrationApp(platform(libs.jackson.bom))
    constraints {
        listOf("testCompileOnly", "integrationApp").forEach { conf ->
            add(conf, libs.tomcat.embed.core) {
                because("Spring Boot 3.5 manages Tomcat 10.1.55, which has critical authentication and authorization bypass advisories")
            }
            add(conf, libs.tomcat.embed.websocket) {
                because("kept on the same Tomcat release as tomcat-embed-core")
            }
            add(conf, libs.log4j.api) {
                because("log4j-api before 2.25.5 mis-encodes non-finite numbers in MapMessage JSON")
            }
            add(conf, libs.log4j.to.slf4j) {
                because("kept on the same log4j release as log4j-api")
            }
        }
    }

    // Upstream OTel javaagent (downloaded, not on compile classpath)
    otel(libs.otel.javaagent)
}

// Step 1: Shadow creates a self-contained extension JAR with all AgentTel dependencies
tasks.shadowJar {
    archiveClassifier.set("extension")
    mergeServiceFiles()
}

// Disable the default jar — the agentJar replaces it
tasks.named<Jar>("jar") {
    enabled = false
}

// Step 2: Bundle the extension inside the upstream OTel javaagent
tasks.register<Jar>("agentJar") {
    dependsOn(tasks.shadowJar, otel)
    group = "build"
    description = "Builds the AgentTel javaagent — OTel agent + AgentTel extension in a single JAR"

    // Use empty classifier so this becomes the main artifact
    archiveClassifier.set("")

    // Extract the upstream OTel javaagent
    from(zipTree(otel.singleFile))

    // Add AgentTel extension into the extensions/ directory
    from(tasks.shadowJar.get().archiveFile) {
        into("extensions")
    }

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // Preserve the upstream agent's manifest (includes Premain-Class)
    doFirst {
        manifest.from(
            zipTree(otel.singleFile).matching {
                include("META-INF/MANIFEST.MF")
            }.singleFile
        )
    }
}

tasks.named("assemble") {
    dependsOn("agentJar")
}

tasks.test {
    val agentJar = tasks.named<Jar>("agentJar")
    dependsOn(agentJar)
    inputs.files(integrationApp)
    doFirst {
        systemProperty("agenttel.it.agentJar", agentJar.get().archiveFile.get().asFile.absolutePath)
        systemProperty("agenttel.it.appClasspath",
            (sourceSets["test"].output.classesDirs.files + integrationApp.files).joinToString(File.pathSeparator))
    }
}

// Wire the agentJar as the main artifact for publishing
afterEvaluate {
    val agentJarTask = tasks.named<Jar>("agentJar")
    configurations.named("runtimeElements") {
        outgoing.artifacts.clear()
        outgoing.artifact(agentJarTask)
    }
    configurations.named("apiElements") {
        outgoing.artifacts.clear()
        outgoing.artifact(agentJarTask)
    }
}
