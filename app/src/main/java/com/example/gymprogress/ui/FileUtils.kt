package com.example.gymprogress.ui

// Puedes crear un archivo FileUtils.kt o similar
// En tu capa de UI o en un módulo de utilidades

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object FileUtils {


    fun copyUriToInternalStorage(context: Context, uri: Uri, desiredFileName: String? = null): String? {
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                return null
            }


            val sessionImagesDir = File(context.filesDir, "images/sessions")
            if (!sessionImagesDir.exists()) {
                sessionImagesDir.mkdirs()
            }


            val extension = context.contentResolver.getType(uri)?.substringAfterLast('/') ?: "jpg"
            val fileName = desiredFileName ?: "${UUID.randomUUID()}.$extension"
            val outputFile = File(sessionImagesDir, fileName)

            outputStream = FileOutputStream(outputFile)
            val buffer = ByteArray(4 * 1024) // 4k buffer
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            outputStream.flush()
            return outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            inputStream?.close()
            outputStream?.close()
        }

    }
}
