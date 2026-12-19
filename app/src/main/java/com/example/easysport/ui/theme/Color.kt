package com.example.easysport.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.easysport.ui.common.EsColors

// Các màn hình dùng nền sáng cố định, kể cả khi điện thoại bật chế độ tối.
internal val EasySportColorScheme = lightColorScheme(
    primary = EsColors.Primary,
    onPrimary = Color.White,
    primaryContainer = EsColors.SurfaceTint,
    onPrimaryContainer = Color.Black,
    secondary = EsColors.Primary,
    secondaryContainer = EsColors.SurfaceTint,
    onSecondaryContainer = Color.Black,
    background = EsColors.Surface,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    onSurfaceVariant = Color.Black,
)
