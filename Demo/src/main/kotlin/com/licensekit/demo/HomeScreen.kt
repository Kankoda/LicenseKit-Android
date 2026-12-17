package com.licensekit.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kankoda.licensekit.License
import com.kankoda.licensekit.LicenseError
import com.kankoda.licensekit.LicenseFileGenerator
import java.text.DateFormat
import java.util.Date

/**
 * This screen has the demos of the demo app.
 *
 * It can validate your LicenseKit license key, fetch licenses from Gumroad, and parse encrypted license files with the
 * file generators that you add.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(context: DemoContext, onLicenseClick: (License) -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        topBar = { TopAppBar(title = { Text("LicenseKit Demo") }) },
    ) { padding ->
        // The column is focusable, to keep the first text field from being focused and showing the keyboard on launch
        Column(Modifier.padding(padding).fillMaxSize().focusable().verticalScroll(rememberScrollState())) {
            EngineSection(context, onLicenseClick)
            GumroadSection(context, onLicenseClick)
            FileSection(context, onLicenseClick)
        }
    }
}

@Composable
private fun EngineSection(context: DemoContext, onLicenseClick: (License) -> Unit) {
    val applicationId = LocalContext.current.packageName
    DemoSection(
        header = "LicenseKit License",
        footer = "This creates a license engine with your LicenseKit license key, which validates the key. Your " +
            "license must support the application ID of this app, which is $applicationId. You can change it in " +
            "the build.gradle.kts file of the demo.",
    ) {
        DemoField(context.engineLicenseKey, { context.engineLicenseKey = it }, "LicenseKit license key")
        DemoButtons { Button(onClick = context::validateEngineLicenseKey) { Text("Validate key") } }
        ResultView(context.engineResult, onLicenseClick)
    }
}

@Composable
private fun GumroadSection(context: DemoContext, onLicenseClick: (License) -> Unit) {
    DemoSection(
        header = "Gumroad",
        footer = "This fetches a license from Gumroad with a Gumroad license service, which your LicenseKit license " +
            "must unlock. Each fetch increases the number of uses that Gumroad counts for the license key.",
    ) {
        DemoField(context.gumroadProductId, { context.gumroadProductId = it }, "Product ID")
        DemoField(context.gumroadLicenseKey, { context.gumroadLicenseKey = it }, "License key")
        DemoButtons { Button(onClick = context::fetchGumroadLicense) { Text("Fetch license") } }
        ResultView(context.gumroadResult, onLicenseClick)
    }
}

@Composable
private fun FileSection(context: DemoContext, onLicenseClick: (License) -> Unit) {
    var isAddingGenerator by rememberSaveable { mutableStateOf(false) }
    val selectedGenerator = context.selectedFileGenerator

    DemoSection(
        header = "License File",
        footer = "This parses the content of an encrypted license file with the selected file generator. Add a " +
            "generator with the private key that the file was generated with. Generators are stored on this device.",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            context.fileGenerators.forEach { generator ->
                FilterChip(
                    selected = generator == selectedGenerator,
                    onClick = { context.select(generator) },
                    label = { Text(generator.name) },
                )
            }
            AssistChip(onClick = { isAddingGenerator = true }, label = { Text("Add generator") })
        }
        OutlinedTextField(
            value = context.fileContent,
            onValueChange = { context.fileContent = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            label = { Text("License file content") },
            minLines = 3,
            maxLines = 5,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        )
        DemoButtons {
            Button(onClick = context::parseLicenseFile, enabled = selectedGenerator != null) { Text("Parse file") }
            if (selectedGenerator != null) {
                TextButton(onClick = { context.removeFileGenerator(selectedGenerator) }) { Text("Remove ${selectedGenerator.name}") }
            }
        }
        ResultView(context.fileResult, onLicenseClick)
    }

    if (isAddingGenerator) {
        AddGeneratorDialog(context, onDismiss = { isAddingGenerator = false })
    }
}

/** This dialog adds a file generator with a name and a private key, which can be a new, unique key. */
@Composable
private fun AddGeneratorDialog(context: DemoContext, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var privateKey by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add generator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(
                    value = privateKey,
                    onValueChange = { privateKey = it },
                    label = { Text("Private key") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    maxLines = 3,
                )
                TextButton(onClick = { privateKey = LicenseFileGenerator.generateUniqueEncryptionKey() }) {
                    Text("Generate unique key")
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    error = context.addFileGenerator(name, privateKey)
                    if (error == null) onDismiss()
                },
                enabled = name.isNotBlank() && privateKey.isNotBlank(),
            ) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** This view shows the result of a demo, with the most important license information. */
@Composable
private fun ResultView(result: DemoResult, onLicenseClick: (License) -> Unit) {
    when (result) {
        DemoResult.Idle -> Unit
        DemoResult.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(16.dp))
        is DemoResult.Failure -> StatusRow(StatusColor.Failure, "Failed", displayName(result.error))
        is DemoResult.Success -> {
            val license = result.license
            val error = result.validationError
            if (error == null) {
                StatusRow(StatusColor.Success, "Valid for this app", null)
            } else {
                StatusRow(StatusColor.Warning, "Invalid for this app", displayName(error))
            }
            InfoRow("Name", license.name ?: "-")
            InfoRow("License key", license.licenseKey)
            InfoRow("Customer", listOfNotNull(license.customer?.name, license.customer?.email).distinct().joinToString(", ").ifEmpty { "-" })
            InfoRow("Tier", "${license.tier.name} (level ${license.tier.level})")
            InfoRow("Expiration date", license.expirationDate?.let(::formatted) ?: "-")
            InfoRow("Source", license.source?.name ?: "-")
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onLicenseClick(license) }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("All license information", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private enum class StatusColor(val color: Color) {
    Success(Color(0xFF2E9E4F)),
    Warning(Color(0xFFE08A00)),
    Failure(Color(0xFFD93025)),
}

@Composable
private fun StatusRow(status: StatusColor, title: String, text: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(status.color))
        Text(title, style = MaterialTheme.typography.bodyMedium)
        if (text != null) {
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoRow(title: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** This section has a header, demo content and a footer. */
@Composable
private fun DemoSection(header: String, footer: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = header,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
        Text(
            text = footer,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun DemoField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        label = { Text(label) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun DemoButtons(content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        content()
    }
}

/** The display name of an error, which is the name of the error case for license and license file errors. */
private fun displayName(error: Throwable): String = when (error) {
    is LicenseError -> error.displayName
    is License.EncryptedFileError -> "encryptedFileError: ${error.type.id}"
    else -> error.localizedMessage ?: error.toString()
}

/** Format a license date, which is in milliseconds since 1970. */
private fun formatted(date: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(date))
