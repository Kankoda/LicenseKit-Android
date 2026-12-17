package com.licensekit.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kankoda.licensekit.License
import java.text.DateFormat
import java.util.Date

/** This screen shows information about a license and its customer. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseScreen(license: License, onBack: () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("License information") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            ListSection(header = "License") {
                InfoListItem(title = "License key", text = license.licenseKey)
                InfoListItem(title = "License tier", text = "${license.tier.name} (level ${license.tier.level})")
                InfoListItem(title = "Expiration date", text = license.expirationDate?.let(::formatted) ?: "-")
                InfoListItem(title = "Platforms", text = license.platforms.joinToString(", ") { it.id })
                InfoListItem(title = "Bundle IDs", text = license.bundleIds.joinToString(", ").ifEmpty { "-" })
                InfoListItem(title = "Registration method", text = license.additionalInfo["registration-method"] ?: "")
            }
            ListSection(header = "Customer") {
                InfoListItem(title = "Name", text = license.customer?.name ?: "-")
                InfoListItem(title = "Contact", text = license.customer?.contact ?: "-")
                InfoListItem(title = "Address", text = license.customer?.address ?: "-")
                InfoListItem(title = "Email", text = license.customer?.email ?: "-")
                InfoListItem(title = "Phone", text = license.customer?.phone ?: "-")
                InfoListItem(title = "Website", text = license.customer?.website ?: "-")
            }
        }
    }
}

/** Format a license date, which is in milliseconds since 1970. */
private fun formatted(date: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT).format(Date(date))
