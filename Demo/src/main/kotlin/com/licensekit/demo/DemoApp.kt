package com.licensekit.demo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.kankoda.licensekit.License
import com.kankoda.licensekit.apps.LicenseApp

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

/** This screen shows all information about a license, with the license info view of LicenseKit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LicenseScreen(license: License, onBack: () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(license.name ?: "License") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LicenseApp.LicenseInfoView(license, Modifier.padding(padding))
    }
}
