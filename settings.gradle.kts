pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // in.nijatva.guard, published by nijatva-guard to GitHub Packages
        maven {
            name = "NijatvaGuardPackages"
            url = uri("https://maven.pkg.github.com/nijatva/nijatva-guard")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: ""
                password = System.getenv("GITHUB_TOKEN") ?: ""
            }
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // nijatva-core's signature kit, published by publish.yml on a release tag.
        maven {
            name = "NijatvaGitHubPackages"
            url = uri("https://maven.pkg.github.com/nijatva/nijatva-core")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: ""
                password = System.getenv("GITHUB_TOKEN") ?: ""
            }
        }
    }
}
rootProject.name = "Nijatva"
include(":app")
