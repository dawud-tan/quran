import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.quran.kiblat.salat.shared"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 24
        enableCoreLibraryDesugaring = true
        androidResources { enable = true }
        withHostTest {}
        compilerOptions {
            languageVersion = KotlinVersion.KOTLIN_2_5
            jvmTarget = JvmTarget.JVM_25
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.bersama.material3)
            implementation(libs.compose.bersama.resources)
            implementation(libs.serialization.json)
        }
        commonTest.dependencies { implementation(kotlin("test")) }
        getByName("androidHostTest").dependencies {
            implementation(project.dependencies.platform("org.junit:junit-bom:6.1.3"))
            implementation(kotlin("test-junit5"))
            runtimeOnly("org.junit.jupiter:junit-jupiter-engine")
            runtimeOnly("org.junit.platform:junit-platform-launcher")
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    maxParallelForks = 1
    jvmArgs("-XX:ActiveProcessorCount=2")
}

compose.resources { packageOfResClass = "com.quran.kiblat.salat.aset" }