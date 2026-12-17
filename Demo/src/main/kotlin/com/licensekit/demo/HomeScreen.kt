package com.licensekit.demo

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseError

/**
 * This screen shows the license of the demo package, which is registered on launch, and lets you register the license
 * of the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(context: DemoContext, onLicenseClick: (License) -> Unit) {
    var appLicenseKey by rememberSaveable { mutableStateOf(DemoContext.APP_LICENSE_KEY) }

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        topBar = { TopAppBar(title = { Text("LicenseKit demo") }) },
    ) { padding ->
        // The column is focusable, to keep the text field from being focused and showing the keyboard on launch
        Column(Modifier.padding(padding).fillMaxSize().focusable().verticalScroll(rememberScrollState())) {
            ListSection(
                header = "Demo Package License",
                footer = "This license is defined in the demo package. The app registers it on launch.",
            ) {
                StatusListItem(status = context.hasPackageLicense, title = "Has valid package license")
                StatusListItem(status = context.packageFeature != null, title = "Can access package feature")
                context.packageLicense?.let { LicenseLink(onClick = { onLicenseClick(it) }) }
                ErrorText(context.packageLicenseError)
            }
            ListSection(
                header = "App License",
                footer = "This license is defined in the app. Register it by tapping the button below.",
            ) {
                OutlinedTextField(
                    value = appLicenseKey,
                    onValueChange = { appLicenseKey = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Enter app license key") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
                StatusListItem(status = context.hasAppLicense, title = "Has valid app license")
                context.appLicense?.let { LicenseLink(onClick = { onLicenseClick(it) }) }
            }
            Button(
                onClick = { context.registerAppLicenseKey(appLicenseKey.trim()) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text("Register app license key")
            }
            ErrorText(context.appLicenseError)
        }
    }
}

@Composable
private fun ErrorText(error: Throwable?) {
    if (error == null) return
    val name = (error as? LicenseError)?.displayName ?: error.localizedMessage ?: error.toString()
    Text(
        text = "ERROR: $name",
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
    )
}
