package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class HsvColor(
    val hue: Float,        // 0f..360f
    val saturation: Float, // 0f..1f
    val value: Float,      // 0f..1f
) {
    fun toColor(): Color {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)

        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c

        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f),
            alpha = 1f,
        )
    }

    fun pureHueColor(): Color = HsvColor(hue = hue, saturation = 1f, value = 1f).toColor()
}

enum class ColorFormatType {
    HEX,
    RGB,
    HSL,
    HSV,
    ARGB,
}

data class ColorFormatValues(
    val hex: String,
    val rgb: String,
    val hsl: String,
    val hsv: String,
    val argb: String,
    val contrastOnWhite: Float,
    val contrastOnBlack: Float,
)

object ColorMath {

    fun rgbToHsv(red: Int, green: Int, blue: Int, fallbackHue: Float = 0f): HsvColor {
        val r = red.coerceIn(0, 255) / 255f
        val g = green.coerceIn(0, 255) / 255f
        val b = blue.coerceIn(0, 255) / 255f

        val maxVal = max(r, max(g, b))
        val minVal = min(r, min(g, b))
        val delta = maxVal - minVal

        val hue = when {
            delta < 1e-5f -> fallbackHue
            maxVal == r -> 60f * (((g - b) / delta) % 6f)
            maxVal == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val saturation = if (maxVal < 1e-5f) 0f else delta / maxVal
        return HsvColor(
            hue = hue.coerceIn(0f, 360f),
            saturation = saturation.coerceIn(0f, 1f),
            value = maxVal.coerceIn(0f, 1f),
        )
    }

    fun parseHex(raw: String): Triple<Int, Int, Int>? {
        val cleaned = raw.trim().removePrefix("#").uppercase()
        val expanded = when (cleaned.length) {
            3 -> buildString(6) {
                cleaned.forEach { ch ->
                    append(ch)
                    append(ch)
                }
            }
            6 -> cleaned
            else -> return null
        }
        if (!expanded.all { it in '0'..'9' || it in 'A'..'F' }) return null

        return try {
            val r = expanded.substring(0, 2).toInt(16)
            val g = expanded.substring(2, 4).toInt(16)
            val b = expanded.substring(4, 6).toInt(16)
            Triple(r, g, b)
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun colorFromHexOrBlack(hex: String): Color {
        val rgb = parseHex(hex) ?: return Color.Black
        return Color(rgb.first, rgb.second, rgb.third)
    }

    fun formatValues(hsv: HsvColor): ColorFormatValues {
        val color = hsv.toColor()
        val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
        val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
        val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)

        val hex = String.format("#%02X%02X%02X", r, g, b)
        val argb = String.format("0xFF%02X%02X%02X", r, g, b)
        val rgbText = "rgb($r, $g, $b)"

        val (hslH, hslS, hslL) = rgbToHsl(r, g, b, hsv.hue)
        val hslText = "hsl(${hslH.roundToInt()}, ${(hslS * 100f).roundToInt()}%, ${(hslL * 100f).roundToInt()}%)"

        val hsvH = (((hsv.hue % 360f) + 360f) % 360f).let { if (it >= 359.5f) 0f else it }
        val hsvText = "hsv(${hsvH.roundToInt()}, ${(hsv.saturation * 100f).roundToInt()}%, ${(hsv.value * 100f).roundToInt()}%)"

        val lum = relativeLuminance(r, g, b)
        val onWhite = (1.05f / (lum + 0.05f))
        val onBlack = ((lum + 0.05f) / 0.05f)

        return ColorFormatValues(
            hex = hex,
            rgb = rgbText,
            hsl = hslText,
            hsv = hsvText,
            argb = argb,
            contrastOnWhite = onWhite,
            contrastOnBlack = onBlack,
        )
    }

    fun shouldUseLightContent(color: Color): Boolean {
        val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
        val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
        val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)
        return relativeLuminance(r, g, b) < 0.36f
    }

    fun formatContrastRatio(ratio: Float): String {
        return String.format("%.1f:1", ratio)
    }

    private fun rgbToHsl(red: Int, green: Int, blue: Int, fallbackHue: Float): Triple<Float, Float, Float> {
        val r = red / 255f
        val g = green / 255f
        val b = blue / 255f

        val maxVal = max(r, max(g, b))
        val minVal = min(r, min(g, b))
        val delta = maxVal - minVal
        val l = (maxVal + minVal) / 2f

        val h = when {
            delta < 1e-5f -> fallbackHue
            maxVal == r -> 60f * (((g - b) / delta) % 6f)
            maxVal == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val s = if (delta < 1e-5f) {
            0f
        } else {
            delta / (1f - abs(2f * l - 1f))
        }

        return Triple(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    private fun relativeLuminance(red: Int, green: Int, blue: Int): Float {
        fun channel(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return (0.2126 * channel(red) + 0.7152 * channel(green) + 0.0722 * channel(blue)).toFloat()
    }
}
