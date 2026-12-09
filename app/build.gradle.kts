plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.kemzy.dlsconfig"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kemzy.dlsconfig"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.3"
        ndk { abiFilters += listOf("arm64-v8a") }
        externalNativeBuild { cmake { arguments += listOf("-DANDROID_STL=c++_static") } }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    ndkVersion = "27.2.12479018"
    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
}
dependencies {
    // Exclave is a separate installed VPN client. This companion app launches it
    // and DLS but does not run a second VPN backend.
}
