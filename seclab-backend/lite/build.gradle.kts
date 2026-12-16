plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.4.3"
    id("io.spring.dependency-management") version "1.1.7"
}

repositories {
    mavenCentral()
    maven("https://maven.aliyun.com/repository/public")
}

kotlin {
    jvmToolchain(17)
    // Compile the business code once, without the standalone launchers or their resource files.
    sourceSets.main {
        kotlin.srcDirs("../user-service/src/main/kotlin", "../experiment-module-service/src/main/kotlin",
            "../image-service/src/main/kotlin")
        kotlin.exclude("**/UserServiceApplication.kt", "ExperimentModuleServiceApplication.kt",
            "**/ImageServiceApplication.kt", "config/CorsConfig.kt")
    }
    sourceSets.test {
        kotlin.srcDirs("../user-service/src/test/kotlin", "../experiment-module-service/src/test/kotlin")
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.security:spring-security-crypto")
    implementation("org.apache.poi:poi-ooxml:5.3.0")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    runtimeOnly("com.mysql:mysql-connector-j:8.3.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}

tasks.test { useJUnitPlatform() }
tasks.bootJar { archiveFileName.set("seclab-lite.jar") }
