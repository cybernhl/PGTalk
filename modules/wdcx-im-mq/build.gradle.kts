// Shadow projection of pgtalk-app-service/pgtalk-commom/wdcx-im-mq
// (org.springblade:wdcx-im-mq:2.9.0.RELEASE, packaging jar).
// Source: source/pgtalk-app-service/pgtalk-commom/wdcx-im-mq (read-only original).
// Dependencies verbatim from its pom.xml + inherited lombok from BladeX-Biz root;
// versions from spring-boot-dependencies 2.3.12.RELEASE and blade-bom
// (protostuff 1.6.0, lombok 1.18.22). protostuff is <optional>true</optional>
// in Maven, so compileOnly here to keep it non-transitive.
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
        java.srcDirs("../../source/pgtalk-app-service/pgtalk-commom/wdcx-im-mq/src/main/java")
        resources.srcDirs("../../source/pgtalk-app-service/pgtalk-commom/wdcx-im-mq/src/main/resources")
    }
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:2.3.12.RELEASE"))

    implementation("org.springframework.boot:spring-boot-starter-amqp")

    compileOnly("io.protostuff:protostuff-core:1.6.0")
    compileOnly("io.protostuff:protostuff-runtime:1.6.0")

    // Inherited from BladeX-Biz root: lombok (provided), version from blade-bom.
    compileOnly("org.projectlombok:lombok:1.18.22")
    annotationProcessor("org.projectlombok:lombok:1.18.22")
}
