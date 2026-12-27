// Shadow projection of pgtalk-tool-service/blade-starter-ehcache
// (org.springblade:blade-starter-ehcache:2.9.0.RELEASE, packaging jar).
// Source: source/pgtalk-tool-service/blade-starter-ehcache (read-only original).
// Own deps verbatim from pom.xml (ehcache pinned 2.10.5 in pom); inherited
// BladeX-Tool parent deps same as blade-core-auto. Versions from
// spring-boot-dependencies 2.3.12.RELEASE / blade-bom (lombok 1.18.22).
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
        java.srcDirs("../../source/pgtalk-tool-service/blade-starter-ehcache/src/main/java")
        resources.srcDirs("../../source/pgtalk-tool-service/blade-starter-ehcache/src/main/resources")
    }
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:2.3.12.RELEASE"))

    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("net.sf.ehcache:ehcache:2.10.5")

    // Inherited from BladeX-Tool parent.
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("org.springframework.retry:spring-retry")
    compileOnly("org.springframework.boot:spring-boot-configuration-processor:2.3.12.RELEASE")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor:2.3.12.RELEASE")
    compileOnly("org.projectlombok:lombok:1.18.22")
    annotationProcessor("org.projectlombok:lombok:1.18.22")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
