
plugins {
    id("com.android.library")
}

android {
    namespace = "com.aminyaseri21.karshomar.core.common"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.github.mfathi91:persian-date-time:4.2.1")
}
