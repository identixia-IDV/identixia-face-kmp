plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("maven-publish")
}

group = "com.identixia"
version = "2.0.4"

kotlin {
    androidTarget {
        publishLibraryVariants("release")
        compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.compilations.getByName("main") {
            cinterops {
                create("identixia") {
                    defFile(project.file("src/nativeInterop/cinterop/identixia.def"))
                    includeDirs(project.file("src/nativeInterop/cinterop"))
                }
            }
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation("com.identixia:face-sdk-core:2.0.4")
        }
    }
}

android {
    namespace = "com.identixia.face.kmp"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

publishing {
    repositories {
        maven {
            name = "github"
            url = uri("https://maven.pkg.github.com/identixia-IDV/identixia-face-kmp")
            credentials {
                username = System.getenv("IDENTIXIA_MAVEN_USER")
                password = System.getenv("IDENTIXIA_MAVEN_TOKEN")
            }
        }
    }
}
