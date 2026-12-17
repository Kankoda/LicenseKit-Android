package com.licensekit.demopackage

import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseCustomer
import com.kankoda.licensekit.LicenseEngine
import com.kankoda.licensekit.LicenseServiceType
import com.kankoda.licensekit.LicenseSource

/**
 * This package shows how an SDK can use LicenseKit to protect its features with a license.
 *
 * Apps call [setup] with their license key for the package when they start, which unlocks the [DemoPackageFeature].
 */
object DemoPackage {

    /** The license key of the only customer of this package. */
    internal const val packageLicenseKey = "6A34BED3-5A7F-44B9-A3C6-3415463C4D0B"

    /** The LicenseKit license key of this package, which is the license key of the LicenseKit demo. */
    internal const val productLicenseKey = "299B33C6-061C-4285-8189-90525BCAF098"

    /**
     * Set up the package with a customer license key.
     *
     * @param licenseKey The customer license key to register.
     * @param source Where to get customer licenses from, which is [LicenseSource.Binary] or [LicenseSource.File].
     * @return The license for the license key, which is also stored in the license store of the package.
     */
    suspend fun setup(licenseKey: String, source: LicenseSource): License {
        val licenseEngine = LicenseEngine(
            licenseKey = productLicenseKey,
            licenseStore = demoLicenseStore,
        ) {
            licenseService(source)
        }
        return licenseEngine.getLicense(licenseKey)
    }

    private fun licenseService(source: LicenseSource): LicenseServiceType = when (source) {
        // Licenses that are defined in code
        LicenseSource.Binary -> LicenseServiceType.Binary(
            licenses = listOf(packageLicense(method = "local")),
        )
        // Licenses that are defined in the licenses.txt asset, which is merged into the assets of the app
        LicenseSource.File -> LicenseServiceType.CsvFile(
            fileName = "licenses",
            fileExtension = "txt",
        ) { row ->
            License(
                licenseKey = row[0],
                customer = LicenseCustomer(name = row[1]),
                additionalInfo = mapOf("registration-method" to "csv"),
            )
        }
        else -> error("Unhandled source")
    }
}
