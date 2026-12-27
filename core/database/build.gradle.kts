plugins {
    id("com.android.library")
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

    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
}
