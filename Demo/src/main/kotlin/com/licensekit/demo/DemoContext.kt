package com.licensekit.demo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseEngine
import com.kankoda.licensekit.LicenseSource
import com.licensekit.demopackage.DemoPackage
import com.licensekit.demopackage.DemoPackageFeature
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * This context keeps track of the licenses that the demo registers, and the errors that are thrown when it fails.
 *
 * It's a view model, so that it survives configuration changes like rotations.
 */
class DemoContext : ViewModel() {

    /** Where the demo package gets its licenses from. Change it to [LicenseSource.File] to use a CSV file. */
    private val packageLicenseSource: LicenseSource = LicenseSource.Binary

    /** The license of the demo package, which is registered on launch. */
    var packageLicense by mutableStateOf<License?>(null)
        private set

    /** The error that was thrown when registering the package license, if any. */
    var packageLicenseError by mutableStateOf<Throwable?>(null)
        private set

    /** The feature of the demo package, which can only be created with a valid package license. */
    var packageFeature by mutableStateOf<DemoPackageFeature?>(null)
        private set

    /** The license of the app, which is registered with the button on the home screen. */
    var appLicense by mutableStateOf<License?>(null)
        private set

    /** The error that was thrown when registering the app license, if any. */
    var appLicenseError by mutableStateOf<Throwable?>(null)
        private set

    val hasAppLicense: Boolean get() = appLicense != null
    val hasPackageLicense: Boolean get() = packageLicense != null

    init {
        setupDemoPackage()
    }

    /** Set up the demo package with the license key that the app has for it. */
    private fun setupDemoPackage() {
        viewModelScope.launch {
            try {
                packageLicense = DemoPackage.setup(licenseKey = PACKAGE_LICENSE_KEY, source = packageLicenseSource)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                packageLicenseError = error
            }
            packageFeature = try {
                DemoPackageFeature()
            } catch (error: Exception) {
                println("The package feature threw an error: $error.")
                null
            }
        }
    }

    /** Register an app license key, with the license engine of the app. */
    fun registerAppLicenseKey(licenseKey: String) {
        viewModelScope.launch {
            appLicense = null
            appLicenseError = null
            try {
                appLicense = LicenseEngine.getAppLicense(licenseKey)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                appLicenseError = error
            }
        }
    }

    companion object {
        /** The license key that unlocks the app. */
        const val APP_LICENSE_KEY = "4B142177-214B-447F-9E57-8E906DE6FCFC"

        /** The license key that the app has for the demo package. */
        const val PACKAGE_LICENSE_KEY = "6A34BED3-5A7F-44B9-A3C6-3415463C4D0B"

        /** The LicenseKit license key of the app, which is the license key of the LicenseKit demo. */
        const val PRODUCT_LICENSE_KEY = "299B33C6-061C-4285-8189-90525BCAF098"
    }
}
