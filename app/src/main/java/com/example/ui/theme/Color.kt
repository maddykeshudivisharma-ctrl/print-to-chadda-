package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Print to Chadda CMYK Brand Palette
val CrispCanvas = Color(0xFFF8FAFC)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceMuted = Color(0xFFF1F5F9)
val DeepNavy = Color(0xFF0F172A)
val SlateText = Color(0xFF334155)
val MutedText = Color(0xFF64748B)
val SubtleBorder = Color(0xFFE2E8F0)

val ElectricCyan = Color(0xFF00B4D8)
val ElectricCyanDark = Color(0xFF0077B6)
val ElectricCyanSoft = Color(0xFFE0F7FC)

val VibrantMagenta = Color(0xFFE63980)
val VibrantMagentaDark = Color(0xFFB5175B)
val VibrantMagentaSoft = Color(0xFFFCE7F0)

val SunshineYellow = Color(0xFFFFB703)
val SunshineYellowDark = Color(0xFFB45309)
val SunshineYellowSoft = Color(0xFFFFF8E1)

val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppGreenSoft = Color(0xFFDCFCE7)

// Dark surfaces (for hero badges / footer / optional dark mode)
val NavySurface = Color(0xFF1E293B)
val NavyCardBorder = Color(0xFF334155)

// Signature CMYK Brand Gradient Brush
val CmykGradientColors = listOf(ElectricCyan, VibrantMagenta, SunshineYellow)

fun cmykGradientBrush(): Brush = Brush.linearGradient(colors = CmykGradientColors)
