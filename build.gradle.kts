plugins {
    kotlin("multiplatform") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
}

repositories {
    mavenCentral()
}

kotlin {
    val hostOs = System.getProperty("os.name")
    val hostArch = System.getProperty("os.arch")

    val nativeTarget = when {
        hostOs == "Mac OS X" && hostArch == "aarch64" -> macosArm64("native")
        hostOs == "Mac OS X" -> macosX64("native")
        else -> throw GradleException("This project must be built on macOS.")
    }

    nativeTarget.binaries {
        executable {
            entryPoint = "app.main"
        }
    }

    sourceSets {
        val nativeMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            }
        }
    }
}
