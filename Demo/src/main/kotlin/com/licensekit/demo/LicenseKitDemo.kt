package com.licensekit.demo

import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseCustomer
import com.kankoda.licensekit.LicenseEngine
import com.kankoda.licensekit.LicensePlatform
import com.kankoda.licensekit.LicenseServiceType
import com.kankoda.licensekit.LicenseSource
import com.kankoda.licensekit.LicenseTier

/** Get the app license for a license key, with the license engine of the app. */
suspend fun LicenseEngine.Companion.getAppLicense(licenseKey: String): License {
    val engine = createAppSpecificEngine()
    return engine.getLicense(licenseKey)
}

/**
 * Create the license engine of the app, with a single license that is defined in code.
 *
 * The engine is created with the LicenseKit license key of the app, which decides which services the app can use.
 */
suspend fun LicenseEngine.Companion.createAppSpecificEngine(): LicenseEngine =
    LicenseEngine(licenseKey = DemoContext.PRODUCT_LICENSE_KEY) {
        LicenseServiceType.Binary(
            licenses = listOf(
                License(
                    licenseKey = DemoContext.APP_LICENSE_KEY,
                    customer = LicenseCustomer(name = "Demo app user"),
                    tier = LicenseTier.Gold,
                    expirationDate = System.currentTimeMillis() + 3_600_000,
                    platforms = listOf(LicensePlatform.Android),
                    additionalInfo = mapOf("source" to LicenseSource.Binary.id),
                ),
            ),
        )
    }
