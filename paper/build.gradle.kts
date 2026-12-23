plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok")
}

version = "1.2.1"

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    api(project(":common"))
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "atlas-paper"
            from(components["java"])
        }
    }
}