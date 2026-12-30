
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositories {
        // com.identixia:face-sdk-core, published here by android/scripts/publish.py; else from GitHub Packages.
        maven { url = uri("../dist/maven") }
        val user = System.getenv("IDENTIXIA_MAVEN_USER")
        val token = System.getenv("IDENTIXIA_MAVEN_TOKEN")
        if (!user.isNullOrEmpty() && !token.isNullOrEmpty()) {
            maven {
                url = uri("https://maven.pkg.github.com/identixia-IDV/identixia-face-android")
                credentials { username = user; password = token }
                content { includeGroup("com.identixia") }
            }
        }
        google()
        mavenCentral()
    }
}
rootProject.name = "identixia-face-kmp"
include(":face-kit-kmp")
