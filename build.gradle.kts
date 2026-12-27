// PGTalk shadow root. Original Maven source lives read-only under source/;
// Gradle subprojects under modules/ project onto it via sourceSets.
// Versions are taken verbatim from the original POM/BOM (see docs/phase0-inventory.md).
subprojects {
    repositories {
        mavenCentral()
    }
}

// Original Maven compiler plugin used -parameters (Feign/Spring param names).
subprojects {
    tasks.withType<JavaCompile> {
        options.compilerArgs.add("-parameters")
        options.encoding = "UTF-8"
    }
}

// Maven dependencyManagement locked Spring Boot to 2.3.12.RELEASE; Gradle
// platform constraints lose to explicit transitive versions (observed
// spring-boot 2.5.8 via transitive deps breaking Hoxton cloud context).
// Force the original Boot version for every org.springframework.boot artifact.
subprojects {
    configurations.all {
        resolutionStrategy {
            eachDependency {
                if (requested.group == "org.springframework.boot") {
                    useVersion("2.3.12.RELEASE")
                    because("original Maven dependencyManagement spring.boot.version")
                }
            }
        }
    }
}
subprojects {
    tasks.withType<Jar> { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
}
