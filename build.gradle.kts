plugins {
    kotlin("jvm") version "2.5.0"
}

group = "com.yurivolkov.app"
version = "1.0.5"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.14.5"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("io.kotest:kotest-assertions-core:6.2.6")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "com.yurivolkov.mediatimelinesorter.Main",
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
        )
    }

    // Bundle the Kotlin runtime so the CLI still runs with java -jar.
    from(configurations.runtimeClasspath.get().map { zipTree(it) }) {
        exclude("META-INF/MANIFEST.MF", "**/module-info.class")
    }
}
