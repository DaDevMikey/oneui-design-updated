plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "dev.oneuiproject.oneui.sample"

    defaultConfig {
        applicationId = "dev.oneuiproject.oneui.sample"
    }

    buildFeatures {
        compose = true
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(project(":oneui-design"))
    implementation(project(":oneui-compose"))
    implementation(project(":oneui-widgets"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activityKtx)
}
