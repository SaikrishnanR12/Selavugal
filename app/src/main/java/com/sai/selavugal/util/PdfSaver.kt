package com.sai.selavugal.util

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

private fun writeToDownloads(context: Context, bytes: ByteArray, fileName: String, subFolder: String): Boolean {
    val safeName = PdfExport.sanitizeFileName(fileName)
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$safeName.pdf")
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/Selavugal/Reports/$subFolder")
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
            true
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Selavugal/Reports/$subFolder"
            )
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "$safeName.pdf")
            FileOutputStream(file).use { it.write(bytes) }
            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("application/pdf"), null)
            true
        }
    } catch (e: Exception) {
        false
    }
}

/**
 * Returns a `(bytes, fileName, subFolder) -> Unit` function that downloads a report PDF straight
 * to Downloads/Selavugal/Reports/<subFolder>/<fileName>.pdf, requesting the legacy storage
 * permission first on Android 9 and below (Android 10+ needs no permission for this via
 * MediaStore). Shows a toast confirming where the file landed.
 */
@Composable
fun rememberPdfDownloader(): (ByteArray, String, String) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<Triple<ByteArray, String, String>?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val job = pending
        pending = null
        if (job == null) return@rememberLauncherForActivityResult
        if (granted) {
            val ok = writeToDownloads(context, job.first, job.second, job.third)
            Toast.makeText(
                context,
                if (ok) "Saved to Downloads/Selavugal/Reports/${job.third}" else "Couldn't save the PDF",
                Toast.LENGTH_LONG
            ).show()
        } else {
            Toast.makeText(context, "Storage permission is needed to download", Toast.LENGTH_LONG).show()
        }
    }

    return { bytes, fileName, subFolder ->
        val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pending = Triple(bytes, fileName, subFolder)
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            val ok = writeToDownloads(context, bytes, fileName, subFolder)
            Toast.makeText(
                context,
                if (ok) "Saved to Downloads/Selavugal/Reports/$subFolder" else "Couldn't save the PDF",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
