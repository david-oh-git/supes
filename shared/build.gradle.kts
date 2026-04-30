

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties
import kotlin.apply

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.moko)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    sqldelight {
        databases {
            create("SupesDatabase") {
                packageName.set("io.david.osemwota.supes.db")
            }
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true

            export(libs.moko.res)
        }
    }

    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget> {
        binaries.withType<org.jetbrains.kotlin.gradle.plugin.mpp.Framework> {
            export(libs.moko.res)
            export(libs.moko.compose)
        }
    }

    tasks.register<Copy>("copyMokoBundleToXcode") {
        description = "copy moko bundle to Xcode"
        dependsOn("linkDebugFrameworkIosSimulatorArm64")

        from(
            "${layout.buildDirectory}/bin/iosSimulatorArm64/debugFramework/Shared.framework/"
        )
        include("*.bundle")
        into("${projectDir}/../iosApp/iosApp/")
    }

    sourceSets {
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.runtime)
            implementation(libs.kotlinx.datetime)
            implementation(project.dependencies.platform("io.insert-koin:koin-bom:4.2.0"))
            implementation(libs.koin.core)
            api("io.github.aakira:napier:2.7.1")

            api(libs.moko.res)
            api(libs.moko.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.koin.test)
            implementation(libs.ktor.client.android.mock)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
            implementation(libs.android.driver)
            implementation(libs.koin.android)

            implementation(libs.moko.compose)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.native.driver)

        }

    }
}

val secretProperties = Properties().apply {
    load(FileInputStream(file("$rootDir/.gradle/secret.properties")))
}

android {
    namespace = "io.davidosemwota.supes.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        buildConfigField(
            "String",
            "SUPER_HERO_API_KEY",
            "\"${secretProperties.getProperty("SUPER_HERO_API_KEY") ?: "NULL"}\""
        )
    }

    buildFeatures {
        buildConfig = true
    }
}

multiplatformResources {
    resourcesPackage.set("io.davidosemwota.supes")
    resourcesClassName.set("MokoRes")
}
