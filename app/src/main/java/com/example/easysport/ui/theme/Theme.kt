package com.example.easysport.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun EasySportTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EasySportColorScheme,
        typography = Typography,
        content = content
    )
}
