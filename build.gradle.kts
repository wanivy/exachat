import java.time.LocalDate
import java.time.format.DateTimeFormatter

plugins {
    id("java-library")
    id("maven-publish")
    kotlin("jvm")
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

repositories {
    mavenCentral()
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
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    compileOnly("com.github.max1mde:ChatBubbles-API:1.5.3")
    compileOnly("com.discordsrv:discordsrv:1.28.0")
    compileOnly("net.luckperms:api:5.4")
    compileOnly("me.clip:placeholderapi:2.12.2")


    val libsDir = file("libs")
    if (libsDir.exists() && libsDir.isDirectory) {
        libsDir.listFiles { file -> file.extension == "jar" }?.forEach { jarFile ->
            implementation(files(jarFile))
        }
    }

    implementation(kotlin("stdlib-jdk8"))

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("io.papermc.paper:paper-api:26.3.build.+")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

group = "gg.examess.chat"

val baseVersion: String = LocalDate.now().format(DateTimeFormatter.ofPattern("yy.MM.W"))

val buildNumber = System.getenv("GITHUB_RUN_NUMBER") ?: "local"

version = if (buildNumber == "local") {
    "$baseVersion-LOCAL"
} else {
    "$baseVersion.$buildNumber"
}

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


tasks.processResources {
    filteringCharset = "UTF-8"

    val props = mapOf("version" to version)
    inputs.properties(props)

    filesMatching("paper-plugin.yml") {
        expand(props)
    }
}

tasks.runServer {
    minecraftVersion("26.3")
    jvmArgs("-Xms2G", "-Xmx2G")
}

tasks.test {
    useJUnitPlatform()
}
