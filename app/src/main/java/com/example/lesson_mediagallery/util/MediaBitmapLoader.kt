package com.example.lesson_mediagallery.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

/**
 * Готовая утилита стартовой «базы» для чтения и кэширования Bitmap из Uri (без сторонних библиотек).
 * Автоматически уменьшает огромные снимки с камеры, чтобы сетка не тормозила и не тратила лишнюю память.
 */
object MediaBitmapLoader {

    private val memoryCache = LruCache<String, ImageBitmap>(24)

    fun loadImageBitmap(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 1080
    ): ImageBitmap? {
        val cacheKey = "${uri}_$maxDimensionPx"
        memoryCache.get(cacheKey)?.let { return it }

        val bitmap = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val maxSide = maxOf(info.size.width, info.size.height)
                    if (maxSide > maxDimensionPx) {
                        val scale = maxDimensionPx.toFloat() / maxSide
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (_: Exception) {
            null
        }

        return bitmap?.asImageBitmap()?.also { imageBitmap ->
            memoryCache.put(cacheKey, imageBitmap)
        }
    }
}

@Composable
fun UriPhotoImage(
    uriString: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimensionPx: Int = 1080
) {
    val context = LocalContext.current
    val imageBitmap = remember(uriString, maxDimensionPx) {
        MediaBitmapLoader.loadImageBitmap(
            context = context,
            uri = uriString.toUri(),
            maxDimensionPx = maxDimensionPx
        )
    }

    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Нет доступа к фото",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
