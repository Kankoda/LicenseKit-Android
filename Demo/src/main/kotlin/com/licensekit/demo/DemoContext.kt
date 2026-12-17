package com.licensekit.demo

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseEngine
import com.kankoda.licensekit.LicenseError
import com.kankoda.licensekit.LicenseFileGenerator
import com.kankoda.licensekit.LicenseServiceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The result of a demo. */
sealed class DemoResult {

    /** The demo hasn't run yet. */
    data object Idle : DemoResult()

    /** The demo is running. */
    data object Loading : DemoResult()

    /** The demo failed to get a license. */
    class Failure(val error: Throwable) : DemoResult()

    /**
     * The demo got a license.
     *
     * @property license The license.
     * @property validationError The error that validating the license for the demo app failed with, if any.
     */
    class Success(val license: License, val validationError: Throwable? = null) : DemoResult()
}

/** A license file generator that you have added to the demo, with the private key that it generates files with. */
class DemoFileGenerator(val name: String, val privateKey: String) {

    /** The LicenseKit file generator for the private key. */
    val generator: LicenseFileGenerator get() = LicenseFileGenerator(privateKey = privateKey)
}

/** The error that is thrown when a demo needs a license engine, but there is no LicenseKit license key. */
class MissingLicenseKeyException : Exception("Enter your LicenseKit license key first.")

/**
 * This context creates license engines with your LicenseKit license key, and keeps track of the input and results of
 * the demos. It has no license keys, products or generators of its own.
 *
 * Your input is stored in the private preferences of the app, so that you only have to enter it once.
 *
 * It's a view model, so that it survives configuration changes like rotations.
 */
class DemoContext(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences("com.licensekit.demo", Context.MODE_PRIVATE)

    /** Your LicenseKit license key, which license engines are created with. */
    var engineLicenseKey by mutableStateOf(stored("engineLicenseKey"))

    /** The LicenseKit license that the engine resolves for the [engineLicenseKey]. */
    var engineResult by mutableStateOf<DemoResult>(DemoResult.Idle)
        private set

    /** The Gumroad product ID to fetch a license for. */
    var gumroadProductId by mutableStateOf(stored("gumroadProductId"))

    /** The Gumroad license key to fetch a license for. */
    var gumroadLicenseKey by mutableStateOf(stored("gumroadLicenseKey"))

    /** The license that was fetched from Gumroad. */
    var gumroadResult by mutableStateOf<DemoResult>(DemoResult.Idle)
        private set

    /** The file generators that you have added. */
    var fileGenerators by mutableStateOf(storedFileGenerators())
        private set

    /** The file generator that license files are parsed with. */
    var selectedFileGenerator by mutableStateOf(fileGenerators.firstOrNull { it.name == stored("selectedFileGenerator") })
        private set

    /** The content of the license file to parse. */
    var fileContent by mutableStateOf("")

    /** The license that was parsed from a license file. */
    var fileResult by mutableStateOf<DemoResult>(DemoResult.Idle)
        private set

    /** Create a license engine with the [engineLicenseKey], which validates the key and resolves its license. */
    fun validateEngineLicenseKey() {
        store("engineLicenseKey", engineLicenseKey.trim())
        run({ engineResult = it }) {
            DemoResult.Success(engine { LicenseServiceType.Binary(emptyList()) }.engineLicense)
        }
    }

    /** Fetch the license for the [gumroadLicenseKey] from Gumroad. */
    fun fetchGumroadLicense() {
        val productId = gumroadProductId.trim()
        val licenseKey = gumroadLicenseKey.trim()
        store("gumroadProductId", productId)
        store("gumroadLicenseKey", licenseKey)
        run({ gumroadResult = it }) {
            val engine = engine { LicenseServiceType.Gumroad(productId = productId) { _, purchase -> purchase.license } }
            validated(engine.getLicense(licenseKey))
        }
    }

    /**
     * Add a file generator, and select it.
     *
     * @return An error message if the generator couldn't be added, e.g. if the private key is invalid.
     */
    fun addFileGenerator(name: String, privateKey: String): String? {
        val generator = DemoFileGenerator(name.replace(SEPARATORS, " ").trim(), privateKey.filterNot(Char::isWhitespace))
        if (generator.name.isEmpty()) return "Enter a name."
        if (fileGenerators.any { it.name == generator.name }) return "There is already a generator with this name."
        try {
            // A generator can only generate a file if its private key is valid
            generator.generator.generateEncryptedFileContent(License(licenseKey = "key"))
        } catch (_: Exception) {
            return "The private key is invalid."
        }
        fileGenerators = fileGenerators + generator
        storeFileGenerators()
        select(generator)
        return null
    }

    /** Remove a file generator. */
    fun removeFileGenerator(generator: DemoFileGenerator) {
        fileGenerators = fileGenerators - generator
        storeFileGenerators()
        if (selectedFileGenerator == generator) select(fileGenerators.firstOrNull())
    }

    /** Select the file generator that license files are parsed with. */
    fun select(generator: DemoFileGenerator?) {
        selectedFileGenerator = generator
        fileResult = DemoResult.Idle
        store("selectedFileGenerator", generator?.name ?: "")
    }

    /** Parse the [fileContent] with the [selectedFileGenerator]. */
    fun parseLicenseFile() {
        val generator = selectedFileGenerator ?: return
        val content = fileContent
        run({ fileResult = it }) {
            validated(generator.generator.decryptEncryptedFileContent(content))
        }
    }

    /** Create a license engine with the [engineLicenseKey] and a license service. */
    private suspend fun engine(service: (License) -> LicenseServiceType): LicenseEngine {
        val licenseKey = engineLicenseKey.trim()
        if (licenseKey.isEmpty()) throw MissingLicenseKeyException()
        return LicenseEngine(licenseKey = licenseKey, licenseService = service)
    }

    /** Validate a license for the demo app, and return a result with the validation error, if any. */
    private fun validated(license: License): DemoResult {
        val error = try {
            License.validate(license, isPreviewAllowed = false)
            null
        } catch (error: LicenseError) {
            error
        }
        return DemoResult.Success(license, error)
    }

    /** Run a demo in the background, and update its result. */
    private fun run(update: (DemoResult) -> Unit, demo: suspend () -> DemoResult) {
        update(DemoResult.Loading)
        viewModelScope.launch {
            val result = try {
                withContext(Dispatchers.Default) { demo() }
            } catch (error: Exception) {
                DemoResult.Failure(error)
            }
            update(result)
        }
    }

    private fun stored(key: String): String = preferences.getString(key, null) ?: ""

    private fun store(key: String, value: String) = preferences.edit().putString(key, value).apply()

    /** The stored file generators, which are stored as lines with a name, a tab and a private key. */
    private fun storedFileGenerators(): List<DemoFileGenerator> = stored("fileGenerators").lines().mapNotNull { line ->
        val components = line.split("\t")
        if (components.size == 2) DemoFileGenerator(components[0], components[1]) else null
    }

    private fun storeFileGenerators() =
        store("fileGenerators", fileGenerators.joinToString("\n") { "${it.name}\t${it.privateKey}" })

    private companion object {
        /** The characters that separate stored file generators and their properties. */
        val SEPARATORS = Regex("[\\t\\n\\r]")
    }
}
