plugins {

    id("java-library") 
    id("maven-publish")
    //id "org.graalvm.buildtools.native" version "0.11.1"
    kotlin("jvm")
}

repositories {
    mavenCentral()
    maven {
        url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }

    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }

    maven {
        url = uri("https://nexus.scarsz.me/content/groups/public/")
    }

    maven {
        url = uri("https://jitpack.io")
    }
    maven {
        url = uri("https://repo.extendedclip.com/releases/")
    }
}

dependencies {
    api("net.kyori:adventure-api:4.25.0")
    api("net.kyori:adventure-text-minimessage:4.25.0")

    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")

    compileOnly("com.discordsrv:discordsrv:1.28.0")
    compileOnly("net.luckperms:api:5.4")

    // Локальные JAR-файлы - добавляем файлы если они существуют
    val libsDir = file("libs")
    if (libsDir.exists() && libsDir.isDirectory) {
        libsDir.listFiles { file -> file.extension == "jar" }?.forEach { jarFile ->
            implementation(files(jarFile))
        }
    }
    
    implementation(kotlin("stdlib-jdk8"))
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

group = "pl.mqsla.mqaio.chat"
version = "1.0"


publishing {
    publications.create<MavenPublication>("maven") {
        from(components["java"])
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<Javadoc> {
    options.encoding = "UTF-8"
}
