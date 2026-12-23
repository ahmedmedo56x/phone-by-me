plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val version: String = rootProject.file("VERSION").readText().trim()

android {
    namespace = "com.phoneby.me"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.phoneby.me"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = version
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.activity:activity-compose:1.13.1")
}
