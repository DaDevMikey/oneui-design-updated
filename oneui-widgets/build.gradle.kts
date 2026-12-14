plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "dev.oneuiproject.oneui.widgets"
}

dependencies {
    api(project(":oneui-design"))
    testImplementation(libs.junit)
}
