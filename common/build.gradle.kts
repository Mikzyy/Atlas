plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok")
}

version = "1.1.1"

dependencies {
    compileOnlyApi("org.jetbrains:annotations:26.0.1")

    compileOnlyApi("net.kyori:adventure-api:4.21.0") {
        exclude(module = "adventure-bom")
        exclude(module = "checker-qual")
        exclude(module = "annotations")
    }

    compileOnlyApi("net.kyori:adventure-text-serializer-legacy:4.21.0") {
        exclude(module = "adventure-bom")
        exclude(module = "adventure-api")
    }

    compileOnlyApi("net.kyori:adventure-text-serializer-plain:4.21.0") {
        exclude(module = "adventure-bom")
        exclude(module = "adventure-api")
    }

    compileOnlyApi("net.kyori:adventure-text-minimessage:4.21.0") {
        exclude(module = "adventure-bom")
        exclude(module = "adventure-api")
    }

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

configurations {
    testImplementation.get().extendsFrom(compileOnlyApi.get())
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "atlas-common"
            from(components["java"])
        }
    }
}