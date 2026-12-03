package com.example.miniproyecto03.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.File

fun guardarImagen(
    context: Context,
    bitmap: Bitmap?,
    uri: Uri?
): String? {

    val archivo = File(
        context.filesDir,
        "foto_${System.currentTimeMillis()}.jpg"
    )

    return try {
        if (bitmap != null) {
            archivo.outputStream().use { output ->
                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output
                )
            }
        } else if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { input ->
                archivo.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
        } else {
            return null
        }

        archivo.absolutePath

    } catch (e: Exception) {
        null
    }
}