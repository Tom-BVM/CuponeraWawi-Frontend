package com.example.cuponerapapita.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object FotoHelper {

    fun crearUriTemporalCamara(context: Context): Uri {
        val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "prueba_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
    }

    fun comprimirImagenAJpeg(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1080,
        calidad: Int = 75
    ): ByteArray? {
        return try {
            val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val maxActual = maxOf(info.size.width, info.size.height)
                    if (maxActual > maxDimension) {
                        val escala = maxDimension.toFloat() / maxActual.toFloat()
                        decoder.setTargetSize(
                            (info.size.width * escala).toInt().coerceAtLeast(1),
                            (info.size.height * escala).toInt().coerceAtLeast(1)
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                } ?: return null
            }

            ByteArrayOutputStream().use { salida ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
                salida.toByteArray()
            }
        } catch (_: Exception) {
            null
        }
    }

    fun guardarFotoEnGaleria(
        context: Context,
        bytes: ByteArray,
        nombreArchivo: String
    ): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val valores = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, nombreArchivo)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/CuponeraPapita"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores)
                    ?: return false

                resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false

                valores.clear()
                valores.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, valores, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val carpeta = File(baseDir, "CuponeraPapita").apply { mkdirs() }
                val archivo = File(carpeta, nombreArchivo)
                FileOutputStream(archivo).use { it.write(bytes) }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(archivo.absolutePath),
                    arrayOf("image/jpeg"),
                    null
                )
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}