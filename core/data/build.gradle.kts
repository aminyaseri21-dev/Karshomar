
plugins {
    id("com.android.library")
}

android {
    namespace = "com.aminyaseri21.karshomar.core.data"

    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:database"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
}
