package com.licensekit.demo

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.kankoda.licensekit.License

/** This app shows the home screen, and the license screen for a license that is selected on the home screen. */
@Composable
fun DemoApp(context: DemoContext) {
    var selectedLicense by remember { mutableStateOf<License?>(null) }
    val license = selectedLicense

    BackHandler(enabled = license != null) { selectedLicense = null }

    if (license == null) {
        HomeScreen(context, onLicenseClick = { selectedLicense = it })
    } else {
        LicenseScreen(license, onBack = { selectedLicense = null })
    }
}
