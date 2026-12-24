pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google {
      mavenContent {
        releasesOnly()
      }
    }
    mavenCentral {
      mavenContent {
        releasesOnly()
      }
    }
    maven {
      url = uri("https://jitpack.io")
      mavenContent {
        releasesOnly()
      }
      content {
        includeGroupByRegex("com\\.github\\.ZEGOCLOUD.*")
      }
    }
    maven {
      url = uri("https://storage.zego.im/maven")
      mavenContent {
        releasesOnly()
      }
      content {
        includeGroup("im.zego")
      }
    }
    maven {
      url = uri("https://maven.zego.im")
      mavenContent {
        releasesOnly()
      }
      content {
        includeGroup("im.zego")
      }
    }
  }
}

rootProject.name = "Social India"

include(":app")
include(":database")
include(":core")
include(":feature_admin_commerce")
include(":feature_editor")
include(":feature_social")
include(":feature_social")
