package com.example.tappay.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Primary = Color(0xFF5B5CE2)
private val Dark = Color(0xFF171827)
private val LightBg = Color(0xFFF7F8FC)
private val TapPayColors = lightColorScheme(primary = Primary, background = LightBg, surface = Color.White, onBackground = Dark, onSurface = Dark)
@Composable fun TapPayTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = TapPayColors, typography = Typography(), content = content) }
