group = "challenge"
version = "0.0.1-SNAPSHOT"
description = "releasemanager"

buildscript {
    dependencies {
        classpath("org.flywaydb:flyway-core:12.0.1")
        classpath("com.h2database:h2:2.3.232")
    }
}

plugins {
    kotlin("jvm") version "2.3.10"
    kotlin("plugin.spring") version "2.3.10"
    id("org.springframework.boot") version "4.0.2"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "2.3.10"
    id("org.openapi.generator") version "7.5.0"
    id("nu.studer.jooq") version "9.0"
    kotlin("kapt") version "2.3.10"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.flywaydb:flyway-core:12.0.1")
    runtimeOnly("com.h2database:h2")
    jooqGenerator("com.h2database:h2:2.3.232")
    jooqGenerator("org.flywaydb:flyway-core:12.0.1")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.1")
    implementation("io.swagger.core.v3:swagger-annotations-jakarta:2.2.42")
    implementation("org.mapstruct:mapstruct:1.6.3")
    kapt("org.mapstruct:mapstruct-processor:1.6.3")

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.junit.vintage")
    }
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
}

kapt {
    arguments {
        arg("mapstruct.defaultComponentModel", "spring")
        arg("mapstruct.unmappedTargetPolicy", "ERROR")
    }
}

val h2DbFile = layout.buildDirectory.file("h2/releasemanager").get().asFile.absolutePath
val h2Url = "jdbc:h2:$h2DbFile;AUTO_SERVER=TRUE"

val migrateForJooq by tasks.registering {
    doLast {
        val dbParentDir = file(h2DbFile).parentFile
        dbParentDir.mkdirs()
        val flyway = org.flywaydb.core.Flyway.configure()
            .dataSource(h2Url, "sa", "")
            .locations("filesystem:$projectDir/src/main/resources/db/migration")
            .cleanDisabled(false)
            .load()
        flyway.clean()
        flyway.migrate()
    }
}

jooq {
    version.set(dependencyManagement.importedProperties["jooq.version"]!!)
    configurations {
        create("main") {
            jooqConfiguration.apply {
                logging = org.jooq.meta.jaxb.Logging.WARN
                jdbc.apply {
                    driver = "org.h2.Driver"
                    url = h2Url
                    user = "sa"
                    password = ""
                }
                generator.apply {
                    name = "org.jooq.codegen.KotlinGenerator"
                    database.apply {
                        name = "org.jooq.meta.h2.H2Database"
                        inputSchema = "PUBLIC"
                        excludes = "flyway_schema_history"
                    }
                    generate.apply {
                        isDeprecated = false
                        isRecords = true
                        isImmutablePojos = false
                        isFluentSetters = true
                        isDaos = false
                    }
                    target.apply {
                        packageName = "challenge.releasemanager.jooq"
                        directory =
                            layout.buildDirectory.dir("generated-jooq/src/main/kotlin").get().asFile.absolutePath
                    }
                    strategy.name = "org.jooq.codegen.DefaultGeneratorStrategy"
                }
            }
        }
    }
}

tasks.named("generateJooq") {
    dependsOn(migrateForJooq)
}


tasks.named<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerate") {
    generatorName.set("kotlin-spring")
    inputSpec.set("$projectDir/src/main/resources/api.yaml")
    outputDir.set(layout.buildDirectory.dir("generated").get().asFile.absolutePath)

    apiPackage.set("challenge.releasemanager.api")
    modelPackage.set("challenge.releasemanager.model")
    invokerPackage.set("challenge.releasemanager.invoker")

    additionalProperties.set(
        mapOf(
            "interfaceOnly" to "true",
            "useSpringBoot3" to "true",
            "useTags" to "true",
            "modelNameSuffix" to "ApiModel"
        )
    )
}

sourceSets {
    main {
        kotlin {
            srcDir(layout.buildDirectory.dir("generated/src/main/kotlin"))
            srcDir(layout.buildDirectory.dir("generated-jooq/src/main/kotlin"))
        }
    }
}

afterEvaluate {
    tasks.named("kaptGenerateStubsKotlin") {
        dependsOn("openApiGenerate")
    }
}

tasks.compileKotlin {
    dependsOn("generateJooq")
    dependsOn("openApiGenerate")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
