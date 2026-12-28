plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.aminyaseri21.karshomar.core.database"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(project(":core:common"))

    // Room Runtime باید برای ماژول‌های مصرف‌کننده قابل دسترسی باشد.
    api("androidx.room:room-runtime:2.8.5")

    implementation("androidx.room:room-ktx:2.8.5")

    ksp("androidx.room:room-compiler:2.8.5")
}
