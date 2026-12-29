plugins {
	java
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
	id("io.openapiprocessor.openapi-processor") version "2026.2"
}

group = "com.koxy"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
	annotationProcessor("org.hibernate.orm:hibernate-processor")
	runtimeOnly("org.postgresql:postgresql:42.7.15")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

openapiProcessor {
	apiPath(layout.projectDirectory.file("../api/openapi.yaml"))
	process("spring") {
		processor("io.openapiprocessor:openapi-processor-spring:2026.4")
		targetDir(layout.buildDirectory.dir("generated/openapi"))
		prop("mapping", layout.projectDirectory.file("src/api/mapping.yaml"))
	}
}

sourceSets {
	main {
		java {
			srcDir(layout.buildDirectory.dir("generated/openapi/java"))
		}
	}
}

tasks.named("processSpring") {
	inputs.dir(layout.projectDirectory.dir("../api"))
}

tasks.named("compileJava") {
	dependsOn("processSpring")
}

tasks.named<ProcessResources>("processResources") {
	from(layout.projectDirectory.dir("../api")) {
		into("static/openapi")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
