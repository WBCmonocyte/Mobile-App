package com.example.easysport.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.easysport.data.remote.StaffOwnerApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

private object ProductImageCache {
    private val cache = object : LruCache<String, ImageBitmap>(64) {}

    fun get(url: String): ImageBitmap? = cache.get(url)
    fun put(url: String, bmp: ImageBitmap) {
        cache.put(url, bmp)
    }
}

@Composable
fun ProductThumbnail(
    imageUrl: String,
    category: String,
    size: Dp = 52.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val resolvedUrl = remember(imageUrl) { StaffOwnerApiClient.resolveMediaUrl(imageUrl) }
    var bitmap by remember(resolvedUrl) { mutableStateOf(if (resolvedUrl.isNotEmpty()) ProductImageCache.get(resolvedUrl) else null) }

    LaunchedEffect(resolvedUrl) {
        if (resolvedUrl.isEmpty() || bitmap != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(resolvedUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                conn.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
        if (loaded != null) {
            ProductImageCache.put(resolvedUrl, loaded)
            bitmap = loaded
        }
    }

    val (icon, tint, bg) = when (category.uppercase()) {
        "EQUIPMENT" -> Triple(Icons.Rounded.SportsSoccer, ProColors.Amber, ProColors.AmberBg)
        "ACCESSORY" -> Triple(Icons.Rounded.Checkroom, ProColors.Sky, ProColors.SkyBg)
        else -> Triple(Icons.Rounded.LocalDrink, ProColors.Emerald, ProColors.EmeraldBg)
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bg)
            .border(1.dp, ProColors.Border, shape),
        contentAlignment = Alignment.Center,
    ) {
        val img = bitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.48f),
            )
        }
    }
}

/**
 * Đọc ảnh từ Uri thư viện máy, thu gọn tối đa 640px và nén JPEG để upload nhanh.
 */
suspend fun compressPickedImage(context: Context, uri: Uri, maxDim: Int = 640): ByteArray? = withContext(Dispatchers.IO) {
    runCatching {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return@runCatching null

        val w = original.width
        val h = original.height
        val scaled = if (w > maxDim || h > maxDim) {
            val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
            Bitmap.createScaledBitmap(
                original,
                (w * scale).toInt().coerceAtLeast(1),
                (h * scale).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            original
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        if (scaled !== original) scaled.recycle()
        original.recycle()
        out.toByteArray()
    }.getOrNull()
}
