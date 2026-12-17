<p align="center">
    <img src="Resources/Icon.png" alt="Project Icon" width="250" />
</p>

<p align="center">
    <img src="https://img.shields.io/github/v/release/Kankoda/LicenseKit-Android?color=forestgreen&sort=semver" alt="Version" />
    <a href="https://kankoda.github.io/LicenseKit"><img src="https://img.shields.io/badge/documentation-web-blue.svg" alt="Documentation" /></a>
    <a href="https://kankoda.com/licensekit"><img src="https://img.shields.io/badge/license-commercial-red.svg" alt="Commercially Licensed" /></a>
</p>


# LicenseKit for Android

LicenseKit is an SDK that lets you protect your software with commercial licenses on Android, as well as on [all major Apple platforms][Apple]. Use it to replace in-app purchases and subscriptions and to protect access to your SDKs.

LicenseKit lets you define and validate licenses, generate encrypted license files, integrate with 3rd party APIs like Gumroad, etc. Licenses can be validated on expiration date, bundle IDs, features, platforms, environments, etc.

LicenseKit can use caching to handle connectivity loss, and combine multiple sources for flexible license validation.



## Installation

LicenseKit's release binaries are attached to the releases in this repository. Add an Ivy repository that points to the release downloads to your `settings.gradle.kts`:
--tags
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository {
                ivy("https://github.com/Kankoda/LicenseKit-Android/releases/download") {
                    patternLayout { artifact("[revision]/[artifact].[ext]") }
                    metadataSources { gradleMetadata() }
                }
            }
            filter { includeGroup("com.kankoda") }
        }
    }
}
```

Then add LicenseKit to your app or library's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.kankoda:licensekit:1.0.0")
}
```

This package requires a license to be used. You can sign up for a free or paid license from the [website][Website], then register it as described below.



## Supported Platforms

LicenseKit requires Android 7.0 (API 24) or later, Java 17, and Kotlin 2.3 or later. It's also available for [all major Apple platforms][Apple].

The views and apps of the SDK use Jetpack Compose and Material 3, which are added to your app as dependencies of the SDK.



## Getting Started

You must first create a license engine with your LicenseKit license key, and a function that returns the license service that you want to use to manage your customer licenses:

```kotlin
import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseEngine
import com.kankoda.licensekit.LicenseServiceType
import com.kankoda.licensekit.LicenseStore

val engine = LicenseEngine(
    licenseKey = "your-license-key",
    licenseStore = LicenseStore.shared,
) { license ->
    LicenseServiceType.Binary(
        licenses = listOf(
            License(licenseKey = "customer-license-key-1"),
            License(licenseKey = "customer-license-key-2"),
        )
    )
}
```

This is a suspending function, which validates your license key and throws a `LicenseError` if the license is invalid for the app. Call it from a coroutine. Your license tier decides which license services you can use.

You can then use the engine to get the license for a customer license key:

```kotlin
val license = engine.getLicense("customer-license-key-1")
```

This is also a suspending function, which throws a `LicenseError` if the license key or its license is invalid. The license is stored in the license store that you passed to the engine, if any.

You can then validate the license wherever your product needs it:

```kotlin
License.validate(LicenseStore.shared.license) { license ->
    license.validateFeature(MyFeature.Premium)
}
```

This validates the license for the application ID of the app, the current date and the Android platform, and throws a `LicenseError` if there is no license, or if the license is invalid.



## Licenses

A `License` has a license key and can define a customer, a tier, activation, billing, renewal and expiration dates, as well as the bundle IDs, platforms, environments and features that it's valid for:

```kotlin
val license = License(
    licenseKey = "customer-license-key",
    customer = LicenseCustomer(name = "Customer Inc."),
    tier = LicenseTier.Gold,
    expirationDate = licenseDate(year = 2030, month = 1, day = 1),
    bundleIds = listOf("com.customer.app", "com.customer.app.*"),
    platforms = listOf(LicensePlatform.Android, LicensePlatform.IOS),
    featureIds = listOf("premium"),
)
```

Dates are in milliseconds since 1970, like `System.currentTimeMillis()`. A bundle ID is the application ID of an Android app, and can end with `.*` to match any suffix.

`LicensePlatform.Android` is a custom platform with the name `Android`. Use `.custom(name: "Android")` to define licenses that support Android with the Swift SDK.



## License Services

LicenseKit has many license services that you can use to manage your licenses:

| Service                          | Description                                                             |
|----------------------------------|-------------------------------------------------------------------------|
| `LicenseServiceType.Api`         | Fetch licenses from any REST API.                                       |
| `LicenseServiceType.Binary`      | Define licenses in code.                                                |
| `LicenseServiceType.Cached`      | Cache the licenses of another service, to handle connectivity loss.     |
| `LicenseServiceType.CsvFile`     | Read licenses from a CSV file in the app assets.                        |
| `LicenseServiceType.CsvFileUrl`  | Read licenses from a CSV file at a URL.                                 |
| `LicenseServiceType.Gumroad`     | Verify license keys with Gumroad.                                       |
| `LicenseServiceType.LicenseFile` | Read a license from an encrypted license file in the app assets.        |
| `LicenseServiceType.Proxy`       | Combine many services.                                                  |

For instance, this is how you verify license keys with Gumroad, and cache the result for a week:

```kotlin
val engine = LicenseEngine(licenseKey = "your-license-key") {
    LicenseServiceType.Cached(
        service = LicenseServiceType.Gumroad(productId = "your-product-id") { licenseKey, purchase ->
            purchase.license
        },
        maxAge = 7.days,
    )
}
```

LicenseKit adds the `INTERNET` permission to your app, since it's needed to verify license keys with remote services.



## License Files

You can generate encrypted license files that your customers add to their app, to use your product without having to register a license key:

```kotlin
val generator = LicenseFileGenerator(privateKey = "your-private-key")
val content = generator.generateEncryptedFileContent(license)
```

Use `LicenseFileGenerator.generateUniqueEncryptionKey()` to generate a private key for your product. Save the content to a file, e.g. `MyProduct.license`, which your customers add to the `assets` folder of their app. You can then read the license with a license file service:

```kotlin
val engine = LicenseEngine(licenseKey = "your-license-key") {
    LicenseServiceType.LicenseFile(
        fileName = "MyProduct",
        fileExtension = "license",
        fileGenerator = generator,
    )
}
val license = engine.getLicense()
```

License files are compatible with the Swift SDK. A file that is generated with a private key by one SDK can be read with the same key by the other.

You can also add your own LicenseKit license to your product as a `LicenseKit.license` asset, if you have received a license file instead of a license key.



## Views

LicenseKit has Compose views that register or validate a license before they display their content:

```kotlin
LicenseRegistrationView(
    licenseEngine = { engine },
    licenseKey = "customer-license-key",
    invalidContent = { Text("This feature requires a license.") },
) {
    Text("Licensed content")
}

LicenseValidationView(
    license = LicenseStore.shared.license,
    feature = MyFeature.Premium,
) {
    Text("Premium content")
}
```

The `LicenseManagerApp` and the views in `LicenseApp` can be used to build internal tools, where you can inspect your licenses, look up license keys with your license services, and decrypt license files.



## Documentation

The [online documentation][Documentation] has a [getting-started guide][Getting-Started] and various articles that discuss the license model, as well as available services, encrypted license files, and integrations.

> [!NOTE]
> The documentation covers the Apple SDK, which has very similar APIs. Android-specific documentation will be added later.



## Demo App

The `Demo` folder has a demo app, where you can validate your LicenseKit license key, fetch licenses from Gumroad, and parse encrypted license files with your own file generators. Open the folder in Android Studio to run it.

The demo has no license keys of its own, so you need a LicenseKit license to use it. Your license must support the application ID of the demo, which is `com.licensekit.demo`. Change the `applicationId` in `Demo/build.gradle.kts` to an ID that your license supports.



## Contact

This package is developed by [Kankoda][Kankoda] in Stockholm, Sweden. Feel free to [reach out][Email] if you have any questions or feedback, or if you need support integrating this package into your app.



## Commercial License

LicenseKit is closed source, and requires a license to be used. You can sign up on the [product website][Website]. See the [LICENSE][License] file for more info.



[Email]: mailto:info@kankoda.com
[Kankoda]: https://kankoda.com
[Website]: https://kankoda.com/licensekit
[Apple]: https://github.com/Kankoda/LicenseKit

[Documentation]: https://kankoda.github.io/LicenseKit/documentation/licensekit
[Getting-Started]: https://kankoda.github.io/LicenseKit/documentation/licensekit/getting-started-article
[License]: https://github.com/Kankoda/LicenseKit-Android/blob/main/LICENSE
