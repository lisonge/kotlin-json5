import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.maven.publish)
}

kotlin {
    explicitApi()
    applyDefaultHierarchyTemplate()
    compilerOptions {
        languageVersion = KotlinVersion.KOTLIN_2_3
        apiVersion = KotlinVersion.KOTLIN_2_3
    }

    iosArm64()
    iosSimulatorArm64()

    js().nodejs()

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    linuxArm64()
    linuxX64()

    macosArm64()

    tvosArm64()
    tvosSimulatorArm64()

    wasmJs().nodejs()
    @OptIn(ExperimentalWasmDsl::class)
    wasmWasi().wasmtime()

    watchosArm64()
    watchosSimulatorArm64()

    sourceSets {
        commonMain {
            dependencies {
                api(libs.kotlinx.serialization.json)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.serialization.json)
            }
        }
    }
}

mavenPublishing {
    if (providers.gradleProperty("signing.keyId").isPresent) {
        publishToMavenCentral()
        signAllPublications()
    }
    coordinates("li.songe", "json5", "0.8.1")

    val repoUrl = "https://github.com/lisonge/kotlin-json5"
    pom {
        name.set("Kotlin Serialization JSON5")
        description.set("Kotlin Multiplatform Serialization JSON5 library")
        url.set(repoUrl)

        licenses {
            license {
                name.set("The Apache Software License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
        developers {
            developer {
                name.set("lisonge")
                email.set("i@songe.li")
                url.set("https://github.com/lisonge")
            }
        }
        scm {
            url.set(repoUrl)
        }
    }
}
