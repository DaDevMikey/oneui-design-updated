import java.io.File
import java.util.Properties

val packageCredentials = Properties().apply {
    listOf(
        File(rootDir, "github.properties"),
        File(System.getProperty("user.home"), ".config/oneui-design/github.properties"),
        File(System.getProperty("user.home"), ".config/kairo/github.properties"),
        File(System.getProperty("user.home"), ".config/twidget/github.properties"),
    ).firstOrNull { it.isFile }?.inputStream()?.use { load(it) }
}

val ghPackagesUser: String =
    System.getenv("GH_PACKAGES_USER")
        ?: System.getenv("GH_USERNAME")
        ?: packageCredentials.getProperty("ghUsername", "")

val ghPackagesToken: String =
    System.getenv("GH_PACKAGES_TOKEN")
        ?: System.getenv("GH_ACCESS_TOKEN")
        ?: packageCredentials.getProperty("ghAccessToken", "")

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenLocal()
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://maven.pkg.github.com/tribalfs/*") {
            credentials {
                username = ghPackagesUser
                password = ghPackagesToken
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "oneui-design-9.5"
include(":oneui-design", ":oneui-compose", ":oneui-widgets", ":sample-app", ":stub", ":lint")
project(":oneui-design").projectDir = File("lib")
