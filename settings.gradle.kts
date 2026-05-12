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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven {
            url = uri("https://maven.scijava.org/content/groups/public")
        }
        maven {
            url = uri("https://repo.jenkins-ci.org/public/")
        }
        maven { url = uri("https://github.com/romandanylyk/PageIndicatorView")}
        maven {
            url = uri("https://pdftron-maven.s3.amazonaws.com/release")
        }
    }
}


rootProject.name = "Rehash"
include(":app")
include(":carouselview")
