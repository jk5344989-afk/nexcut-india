
plugins {
    id("com.android.application")
}

android {
    namespace = "com.nexcut.india"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nexcut.india"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val media3Version = "1.11.1"

    // Video playback
    implementation("androidx.media3:media3-exoplayer:$media3Version")

    // Video player UI
    implementation("androidx.media3:media3-ui:$media3Version")

    // Video editing and MP4 export engine
    implementation("androidx.media3:media3-transformer:$media3Version")

    // Media file support
    implementation("androidx.media3:media3-effect:$media3Version")
}
