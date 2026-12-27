package com.amupoti.resol.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.R
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.LearningProgress
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MIME = "application/json"

/** An export is a few kilobytes; anything much larger is some other file. */
private const val MAX_BYTES = 2_000_000

/** Saves the progress to a file the person chooses, or replaces it with one of those files. */
@Composable
fun ProgressTransfer(repository: LearningProgressRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current by repository.progress.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<Int?>(null) }
    var pending by remember { mutableStateOf<LearningProgress?>(null) }

    val export = rememberLauncherForActivityResult(CreateDocument(MIME)) { uri ->
        if (uri != null) scope.launch {
            val done = write(context, uri, repository.export())
            message = if (done) R.string.progress_exported else R.string.progress_export_failed
        }
    }
    val import = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            pending = read(context, uri)?.let(repository::read)
            message = if (pending == null) R.string.progress_import_failed else null
        }
    }

    val colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.progress_transfer_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        OutlinedButton(
            onClick = { export.launch("resol-${LocalDate.now()}.json") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("export"),
            shape = MaterialTheme.shapes.medium,
            colors = colors,
        ) { Text(stringResource(R.string.progress_export)) }
        OutlinedButton(
            // Some file managers do not know the type of a .json file.
            onClick = { import.launch(arrayOf(MIME, "text/plain", "application/octet-stream")) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("import"),
            shape = MaterialTheme.shapes.medium,
            colors = colors,
        ) { Text(stringResource(R.string.progress_import)) }
        message?.let {
            Text(
                stringResource(it),
                Modifier.testTag("transfer_message").semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }

    pending?.let { incoming ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.progress_replace_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.progress_replace_body,
                        completed(incoming), completed(current),
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.update { incoming }
                        pending = null
                        message = R.string.progress_imported
                    },
                    modifier = Modifier.testTag("confirm_import"),
                ) { Text(stringResource(R.string.progress_replace)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

private fun completed(progress: LearningProgress): String =
    progress.lessons.values.count { it.timesCompleted > 0 }.toString()

private suspend fun write(context: Context, uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
    try {
        // "wt" also empties a longer file that was already there.
        context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) } != null
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

private suspend fun read(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bytes = ByteArray(MAX_BYTES)
            var size = 0
            while (size < MAX_BYTES) {
                val count = input.read(bytes, size, MAX_BYTES - size)
                if (count < 0) break
                size += count
            }
            String(bytes, 0, size).takeIf { size < MAX_BYTES }
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
