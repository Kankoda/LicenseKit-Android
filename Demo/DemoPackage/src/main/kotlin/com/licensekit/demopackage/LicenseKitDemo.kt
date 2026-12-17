package com.licensekit.demopackage

import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseCustomer
import com.kankoda.licensekit.LicensePlatform
import com.kankoda.licensekit.LicenseStore

/** The license store of the package, which has the license that the app registered. */
internal val demoLicenseStore = LicenseStore()

/** The license that the app registered, if any. */
internal val currentLicense: License? get() = demoLicenseStore.license

/** The license of the only customer of the package, which expires in an hour and only works for the demo app. */
internal fun packageLicense(method: String): License = License(
    licenseKey = DemoPackage.packageLicenseKey,
    customer = packageLicenseCustomer,
    expirationDate = System.currentTimeMillis() + 3_600_000,
    bundleIds = listOf("com.licensekit.demo"),
    platforms = LicensePlatform.all,
    additionalInfo = mapOf("registration-method" to method),
)

private val packageLicenseCustomer = LicenseCustomer(
    name = "Kankoda",
    contact = "Kankoda Support",
    address = "Stockholm, Sweden",
    email = "info@kankoda.com",
    website = "https://kankoda.com",
)
