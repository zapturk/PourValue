import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kmp.library)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.kotlin.compose)
}

kotlin {
  android {
    namespace = "com.example.pourvalue.shared"
    compileSdk = 37
    minSdk = 24

    compilerOptions {
      jvmTarget.set(JvmTarget.JVM_11)
    }

    androidResources {
      enable = true
    }

    withHostTest {}
  }

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach { iosTarget ->
    iosTarget.binaries.framework {
      baseName = "PourValueShared"
      isStatic = true
    }
  }

  jvm("desktop") {
    compilerOptions {
      jvmTarget.set(JvmTarget.JVM_11)
    }
  }

  sourceSets {
    commonMain.dependencies {
      implementation(libs.jetbrains.compose.runtime)
      implementation(libs.jetbrains.compose.foundation)
      implementation(libs.jetbrains.compose.material3)
      implementation(libs.jetbrains.compose.ui)
      implementation(libs.jetbrains.compose.components.resources)
      implementation(libs.jetbrains.compose.material.icons.extended)
      implementation(libs.jetbrains.lifecycle.viewmodel)
      implementation(libs.jetbrains.lifecycle.viewmodel.compose)
      implementation(libs.jetbrains.lifecycle.runtime.compose)
      implementation(libs.kotlinx.coroutines.core)
    }

    androidMain.dependencies {
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.androidx.activity.compose)
      implementation(libs.kotlinx.coroutines.android)
    }

    val desktopMain by getting {
      dependencies {
        implementation(compose.desktop.currentOs)
        implementation(libs.kotlinx.coroutines.swing)
      }
    }

    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(libs.kotlinx.coroutines.test)
    }
  }
}

compose.resources {
  publicResClass = true
  packageOfResClass = "pourvalue.shared.generated.resources"
}

compose.desktop {
  application {
    mainClass = "com.example.MainKt"

    nativeDistributions {
      targetFormats(TargetFormat.Dmg)
      packageName = "PourValue"
      packageVersion = "1.0.0"

      macOS {
        iconFile.set(project.file("src/desktopMain/resources/icon.icns"))
      }
    }
  }
}
