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
