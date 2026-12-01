package com.thept.app.presentation.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.thept.app.core.theme.*
import com.thept.app.data.local.LocalDataExporter
import com.thept.app.data.local.LocalDataImporter
import com.thept.app.data.local.PreparedDataImport
import com.thept.app.data.local.ThePTDatabase
import com.thept.app.presentation.components.GlassmorphicCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import org.koin.compose.koinInject
import java.time.LocalDate

@Composable
fun LocalDataExportCard(database: ThePTDatabase = koinInject()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<PreparedDataImport?>(null) }
    var updateProfile by remember { mutableStateOf(false) }
    val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) scope.launch {
            status = try {
                withContext(Dispatchers.IO) {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Could not open the selected file")
                    LocalDataExporter.write(database, output)
                }
                "Your export is ready. The file stays where you saved it."
            } catch (error: Exception) {
                "Could not export data: ${error.localizedMessage ?: "please try again"}"
            }
        }
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            status = "Checking export…"
            try {
                pendingImport = withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri) ?: error("Could not open the selected file")
                    input.use {
                        val buffer = ByteArray(8 * 1024)
                        val output = ByteArrayOutputStream()
                        var totalBytes = 0
                        while (true) {
                            val count = it.read(buffer)
                            if (count < 0) break
                            totalBytes += count
                            require(totalBytes <= LocalDataImporter.MAX_IMPORT_BYTES) {
                                "This file is too large to import (maximum 10 MB)."
                            }
                            output.write(buffer, 0, count)
                        }
                        LocalDataImporter.prepare(output.toString(Charsets.UTF_8.name()))
                    }
                }
                updateProfile = false
                status = null
            } catch (error: Exception) {
                pendingImport = null
                status = "Could not read export: ${error.localizedMessage ?: "unsupported or invalid file"}"
            }
        }
    }

    GlassmorphicCard {
        Column {
            Text("Export your data", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text("Create a portable JSON copy of your profile and logs. Your health records stay on this device unless you choose to export them. If online food search is enabled, search terms may be sent to its provider.",
                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                status = null
                createFile.launch("thept-data-${LocalDate.now()}.json")
            }, colors = ButtonDefaults.buttonColors(containerColor = NeonLime), modifier = Modifier.fillMaxWidth()) {
                Text("Choose where to save", color = TextOnAccent)
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                status = null
                openFile.launch(arrayOf("application/json", "text/json", "application/octet-stream"))
            }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue), modifier = Modifier.fillMaxWidth()) {
                Text("Import from file", color = TextOnAccent)
            }
            Text("Imported logs are merged with this device. Matching entries are skipped; nothing is deleted.",
                style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            status?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall,
                    color = if (it.startsWith("Could not") || it.startsWith("Import failed")) ErrorCoral else SuccessMint)
            }
        }
    }

    pendingImport?.let { prepared ->
        val preview = prepared.preview
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Review import") },
            text = {
                Column {
                    Text("Found ${preview.weightCount} weight entries, ${preview.foodCount} food and supplement entries, and ${preview.exerciseCount} activities. Existing matching logs will be skipped; nothing is deleted.")
                    if (preview.includesProfile) {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Checkbox(checked = updateProfile, onCheckedChange = { updateProfile = it })
                            Text("Replace my current profile with the exported profile")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    scope.launch {
                        status = try {
                            val result = withContext(Dispatchers.IO) { LocalDataImporter.apply(database, prepared, updateProfile) }
                            val profileText = if (result.profileUpdated) " and updated your profile" else ""
                            "Imported ${result.weights + result.foods + result.exercises} entries$profileText; skipped ${result.duplicatesSkipped} matching entries."
                        } catch (error: Exception) {
                            "Import failed: ${error.localizedMessage ?: "please try again"}"
                        }
                    }
                }) { Text("Import data") }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancel") } }
        )
    }
}
