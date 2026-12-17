package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageCompressor {
    private const val MAX_EDGE_PX = 480
    private const val JPEG_QUALITY = 58
    private const val MAX_DATA_URI_CHARS = 140_000

    suspend fun compressUriToDataUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > MAX_EDGE_PX * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val scale = minOf(
                1f,
                MAX_EDGE_PX.toFloat() / decoded.width.toFloat(),
                MAX_EDGE_PX.toFloat() / decoded.height.toFloat()
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            var quality = JPEG_QUALITY
            var dataUri: String
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                dataUri = "data:image/jpeg;base64,$b64"
                quality -= 10
            } while (dataUri.length > MAX_DATA_URI_CHARS && quality >= 25)

            scaled.recycle()
            if (dataUri.length <= MAX_DATA_URI_CHARS) dataUri else null
        } catch (_: Exception) {
            null
        }
    }

    fun resolveCoilModel(imageRef: String): Any {
        return when {
            imageRef == "drawable:img_banner_pcmc" -> R.drawable.img_banner_pcmc
            imageRef == "drawable:img_prop_luxury_flat" -> R.drawable.img_prop_luxury_flat
            imageRef == "drawable:img_prop_modern_villa" -> R.drawable.img_prop_modern_villa
            imageRef == "drawable:img_prop_commercial_plot" -> R.drawable.img_prop_commercial_plot
            imageRef.startsWith("data:image/") -> {
                val commaIdx = imageRef.indexOf(',')
                if (commaIdx != -1) {
                    try {
                        Base64.decode(imageRef.substring(commaIdx + 1), Base64.DEFAULT)
                    } catch (_: Exception) {
                        R.drawable.img_prop_luxury_flat
                    }
                } else {
                    R.drawable.img_prop_luxury_flat
                }
            }
            imageRef.isBlank() -> R.drawable.img_prop_luxury_flat
            else -> imageRef
        }
    }
}
