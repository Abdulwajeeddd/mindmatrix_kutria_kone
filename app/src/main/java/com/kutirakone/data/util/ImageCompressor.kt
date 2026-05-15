package com.kutirakone.data.util
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class ImageCompressor @Inject constructor(@ApplicationContext private val context: Context) {
    fun compressImage(uri: Uri, maxEdge: Int, quality: Int): ByteArray {
        val iStream = context.contentResolver.openInputStream(uri) ?: return ByteArray(0)
        var bitmap = BitmapFactory.decodeStream(iStream)
        iStream.close()

        val exifStream = context.contentResolver.openInputStream(uri)
        var rotation = 0
        if (exifStream != null) {
            val exif = ExifInterface(exifStream)
            rotation = when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
            exifStream.close()
        }

        if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val ratio = w / h
        val newW = if (w > h) minOf(w, maxEdge.toFloat()) else minOf(h, maxEdge.toFloat()) * ratio
        val newH = if (w > h) newW / ratio else minOf(h, maxEdge.toFloat())

        val scaled = Bitmap.createScaledBitmap(bitmap, newW.toInt(), newH.toInt(), true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }
}
