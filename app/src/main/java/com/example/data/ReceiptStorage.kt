package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Copies Photo Picker images into app-internal storage so payment proof receipts
 * and custom school logos remain viewable after app restarts without storage permissions.
 */
object ReceiptStorage {
    private const val MAX_BYTES = 10 * 1024 * 1024 // 10 MB safety cap

    suspend fun copyReceiptImage(context: Context, sourceUri: Uri): Result<String> =
        copyToSubdir(context, sourceUri, "receipts", "receipt")

    suspend fun copySchoolLogo(context: Context, sourceUri: Uri): Result<String> =
        copyToSubdir(context, sourceUri, "branding", "school_logo")

    private suspend fun copyToSubdir(
        context: Context,
        sourceUri: Uri,
        subdir: String,
        prefix: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(sourceUri)?.lowercase().orEmpty()
            if (mime.isNotEmpty() && !mime.startsWith("image/")) {
                throw IllegalArgumentException("Please select a valid image file.")
            }
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val targetDir = File(context.filesDir, subdir).apply { mkdirs() }
            val destFile = File(targetDir, "${prefix}_${System.currentTimeMillis()}.$ext")
            val canonicalRoot = targetDir.canonicalPath + File.separator
            require(destFile.canonicalPath.startsWith(canonicalRoot)) {
                "Invalid destination path."
            }
            val inputStream = resolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("Could not open the selected image.")
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_BYTES) {
                            output.close()
                            destFile.delete()
                            throw IllegalArgumentException("Image exceeds 10 MB limit.")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            destFile.absolutePath
        }
    }
}
