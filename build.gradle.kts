plugins {
    id("fabric-loom") version "1.6.0"
    id("java")
    kotlin("jvm") version "2.0.0"
}

group = "com.bryan.petrock"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://maven.fabricmc.net") }
    maven { url = uri("https://maven.neoforged.net/releases") }
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.1")
    mappings("net.fabricmc:yarn:1.21.1+build.1:v2")
    modImplementation("net.fabricmc:fabric-loader:0.16.10")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.112.0+1.21.1")
    modImplementation("net.fabricmc.fabric-api:fabric-events-entity:0.112.0+1.21.1")
}

loom {
    mappingsLayer.add("mod")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.named("jar") {
    manifest {
        attributes(
            "Main-Class" to "com.bryan.petrock.PetRockMod",
            "Fabric-Mod" to "true",
            "Mod-Id" to "petrock",
            "Mod-Name" to "Pet Rock",
            "Mod-Version" to version.toString()
        )
    }
    from(sourceSets.main.get().output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}