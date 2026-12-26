// Shadow projection of pgtalk-tool-service/blade-core-auto
// (org.springblade:blade-core-auto:2.9.0.RELEASE, packaging jar).
// Source: source/pgtalk-tool-service/blade-core-auto (read-only original).
// Dependencies: this module declares none itself; the five below are inherited
// from parent BladeX-Tool (pgtalk-tool-service/pom.xml), versions managed by
// spring-boot-dependencies 2.3.12.RELEASE + blade-bom (lombok 1.18.22).
plugins {
    `java-library`
}

group = "org.springblade"
version = "2.9.0.RELEASE"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

sourceSets {
    main {
        java.srcDirs("../../source/pgtalk-tool-service/blade-core-auto/src/main/java")
        resources.srcDirs("../../source/pgtalk-tool-service/blade-core-auto/src/main/resources")
    }
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:2.3.12.RELEASE"))

    // Inherited from parent BladeX-Tool, compile scope.
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("org.springframework.retry:spring-retry")

    // Parent: spring-boot-configuration-processor (compile, optional).
    compileOnly("org.springframework.boot:spring-boot-configuration-processor:2.3.12.RELEASE")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor:2.3.12.RELEASE")

    // Parent: lombok (provided), version from blade-bom.
    compileOnly("org.projectlombok:lombok:1.18.22")
    annotationProcessor("org.projectlombok:lombok:1.18.22")

    // This module's pom.xml compiler plugin annotationProcessorPaths.
    annotationProcessor("org.hibernate.validator:hibernate-validator-annotation-processor:6.0.13.Final")

    // Parent: spring-boot-starter-test (test scope).
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
