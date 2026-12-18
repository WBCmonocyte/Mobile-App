package com.example.easysport.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SportsTennis
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.example.easysport.R

internal enum class MarkerSportKind(@DrawableRes val icon: Int, val color: Int) {
    FOOTBALL(R.drawable.ic_sport_football, 0xFF047857.toInt()),
    BADMINTON(R.drawable.ic_sport_badminton, 0xFF0369A1.toInt()),
    PICKLEBALL(R.drawable.ic_sport_pickleball, 0xFFB45309.toInt()),
    OTHER_BALL(0, 0xFF1D4ED8.toInt()),
}

internal fun resolveMarkerSportKind(sportType: String?): MarkerSportKind {
    val normalized = java.text.Normalizer
        .normalize(sportType.orEmpty().trim().lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace('đ', 'd')
    return when {
        normalized.contains("bong da") || normalized.contains("football") || normalized.contains("soccer") ->
            MarkerSportKind.FOOTBALL
        normalized.contains("cau long") || normalized.contains("badminton") ->
            MarkerSportKind.BADMINTON
        normalized.contains("pickleball") || normalized.contains("pickle") ->
            MarkerSportKind.PICKLEBALL
        else -> MarkerSportKind.OTHER_BALL
    }
}

@Composable
internal fun sportIcon(sport: String?): ImageVector {
    val kind = remember(sport) { resolveMarkerSportKind(sport) }
    return if (kind.icon == 0) Icons.Outlined.SportsTennis else ImageVector.vectorResource(kind.icon)
}

internal fun MarkerSportKind.drawOn(context: Context, canvas: Canvas, x: Float, y: Float, size: Float) {
    if (icon == 0) {
        canvas.drawCircle(x, y, size / 4, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE })
        return
    }
    val r = size / 2
    context.getDrawable(icon)?.mutate()?.apply {
        setTint(android.graphics.Color.WHITE)
        setBounds((x - r).toInt(), (y - r).toInt(), (x + r).toInt(), (y + r).toInt())
        draw(canvas)
    }
}

// Share bitmaps across venues, keeping separate drawable bounds per marker.
internal class SportPins(private val context: Context) {
    private val cache = mutableMapOf<Pair<MarkerSportKind, Boolean>, Bitmap>()

    fun marker(sport: String?, selected: Boolean): BitmapDrawable {
        val kind = resolveMarkerSportKind(sport)
        val bitmap = cache.getOrPut(kind to selected) {
            val size = ((if (selected) 42 else 31) * context.resources.displayMetrics.density).toInt()
            Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also {
                val canvas = Canvas(it)
                val mid = size / 2f
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                paint.color = android.graphics.Color.WHITE
                canvas.drawCircle(mid, mid, mid, paint)
                paint.color = kind.color
                canvas.drawCircle(mid, mid, mid * 0.88f, paint)
                kind.drawOn(context, canvas, mid, mid, size * 0.68f)
            }
        }
        return BitmapDrawable(context.resources, bitmap)
    }
}
