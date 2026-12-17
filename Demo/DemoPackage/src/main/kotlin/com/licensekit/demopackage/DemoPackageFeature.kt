package com.licensekit.demopackage

import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseError

/**
 * This feature can only be created if the package has been set up with a valid license.
 *
 * @throws LicenseError if the package has no license, or if the license isn't valid for the app.
 */
class DemoPackageFeature @Throws(LicenseError::class) constructor() {

    init {
        License.validate(currentLicense)
    }
}
