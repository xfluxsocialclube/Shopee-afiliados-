package com.xflux.shopeeafiliados.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF0B1220)
private val Blue = Color(0xFF2878F0)
private val Surface = Color(0xFF141F31)

@Composable
fun XfluxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Blue, secondary = Color(0xFF38BDF8),
            background = Navy, surface = Surface,
            onBackground = Color(0xFFF4F7FB), onSurface = Color(0xFFF4F7FB)
        ),
        content = content
    )
}
