package com.martinez.reportes.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File

/**
 * Crea archivos temporales para las fotos y genera los `content://` URI que se
 * comparten con la app de cámara a través del [FileProvider].
 */
object ImageFileHelper {

    private const val AUTHORITY = "com.martinez.reportes.fileprovider"

    /** Crea un archivo .jpg vacío dentro de `files/Pictures` (ver file_paths.xml). */
    fun createImageFile(context: Context): File {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "reporte_${System.currentTimeMillis()}.jpg")
    }

    /** URI compartible del archivo, válido para entregar a la cámara. */
    fun getUriForFile(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, AUTHORITY, file)
}
