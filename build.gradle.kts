plugins {
    id("java")
}

group = "pl.dcplugins"
version = providers.gradleProperty("version").get()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    // SuperiorSkyblock2 API
    maven("https://repo.bg-software.com/repository/api/")
    // PlaceholderAPI
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    compileOnly("com.bgsoftware:SuperiorSkyblockAPI:2026.3")
    compileOnly("me.clip:placeholderapi:2.12.3") { isTransitive = false }
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
        options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:removal"))
    }

    jar {
        archiveBaseName.set("SSB-CaveBlock")
    }
}
