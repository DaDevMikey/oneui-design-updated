import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.oneui.Versions
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.rikka.refine) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.dokka.javadoc) apply false
}

subprojects {
    plugins.withType<com.android.build.gradle.api.AndroidBasePlugin> {
        plugins.apply("dev.rikka.tools.refine")
        val android = project.extensions.findByName("android")
        if (android is CommonExtension) {
            android.compileOptions.sourceCompatibility = JavaVersion.VERSION_24
            android.compileOptions.targetCompatibility = JavaVersion.VERSION_24
        }

        project.configurations.configureEach {
            exclude(group = "androidx.core", module = "core")
            exclude(group = "androidx.core", module = "core-ktx")
            exclude(group = "sesl.androidx.core", module = "core-ktx")
            exclude(group = "androidx.fragment", module = "fragment-ktx")
            exclude(group = "androidx.customview", module = "customview")
            exclude(group = "androidx.coordinatorlayout", module = "coordinatorlayout")
            exclude(group = "androidx.drawerlayout", module = "drawerlayout")
            exclude(group = "androidx.viewpager2", module = "viewpager2")
            exclude(group = "androidx.viewpager", module = "viewpager")
            exclude(group = "androidx.appcompat", module = "appcompat")
            exclude(group = "androidx.fragment", module = "fragment")
            exclude(group = "androidx.preference", module = "preference")
            exclude(group = "androidx.recyclerview", module = "recyclerview")
            exclude(group = "androidx.slidingpanelayout", module = "slidingpanelayout")
            exclude(group = "androidx.swiperefreshlayout", module = "swiperefreshlayout")
            exclude(group = "com.google.android.material", module = "material")
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_24)
        }
    }

    val artifact = project.name
    val artifactVersionInfo = Versions.metadata[artifact]
    if (artifactVersionInfo != null) {
        plugins.withType<com.android.build.gradle.api.AndroidBasePlugin> {
            val designVersion = Versions.metadata["oneui-design"]?.get(0).toString()
            val android = project.extensions.findByName("android")
            if (android is CommonExtension) {
                android.compileSdk = (artifactVersionInfo[2] as Number).toInt()
                android.defaultConfig.minSdk = (artifactVersionInfo[1] as Number).toInt()

                if (android is LibraryExtension) {
                    android.publishing {
                        singleVariant("release") {
                            withSourcesJar()
                            withJavadocJar()
                        }
                    }
                } else if (android is ApplicationExtension) {
                    android.defaultConfig.targetSdk = 36
                    android.defaultConfig.versionName = artifactVersionInfo[0].toString()
                    android.defaultConfig.versionCode = 1
                    android.defaultConfig.buildConfigField(
                        "String",
                        "ONEUI_DESIGN_VERSION",
                        "\"$designVersion\"",
                    )
                }

                android.buildFeatures.buildConfig = true
            }
        }
    }
}
