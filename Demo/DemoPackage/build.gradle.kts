plugins {
    id("com.android.library")
}

kotlin { jvmToolchain(17) }

android {
    namespace = "com.licensekit.demopackage"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    // The package returns LicenseKit licenses, so apps that use it need LicenseKit as well.
    api("com.kankoda:licensekit:1.0.0")
}
