# Demo Package

This library shows how an SDK can use LicenseKit to protect its features with a license.

`DemoPackage.setup` creates a license engine with the LicenseKit license of the package, then uses it to get the license for a customer license key. The license is stored in a license store, which `DemoPackageFeature` uses to validate that the app has a valid license.

Customer licenses are defined in code, or in the `licenses.txt` file in the assets of the package.
