package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.ColorFormatValues
import com.example.model.ColorMath
import com.example.model.HsvColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val INITIAL_HEX = "#4A8A68"

data class ColorPickerUiState(
    val hsv: HsvColor,
    val hexInput: String,
    val isHexInvalid: Boolean = false,
    val formats: ColorFormatValues,
    val isFullscreenPreviewOpen: Boolean = false,
)

class ColorPickerViewModel : ViewModel() {

    private val initialHsv: HsvColor = ColorMath.parseHex(INITIAL_HEX)?.let { (r, g, b) ->
        ColorMath.rgbToHsv(r, g, b)
    } ?: HsvColor(hue = 148f, saturation = 0.46f, value = 0.54f)

    private val _uiState = MutableStateFlow(
        ColorPickerUiState(
            hsv = initialHsv,
            hexInput = INITIAL_HEX,
            formats = ColorMath.formatValues(initialHsv),
        ),
    )
    val uiState: StateFlow<ColorPickerUiState> = _uiState.asStateFlow()

    fun onSaturationValueChanged(saturation: Float, value: Float) {
        _uiState.update { state ->
            val updated = state.hsv.copy(
                saturation = saturation.coerceIn(0f, 1f),
                value = value.coerceIn(0f, 1f),
            )
            val formats = ColorMath.formatValues(updated)
            state.copy(
                hsv = updated,
                hexInput = formats.hex,
                isHexInvalid = false,
                formats = formats,
            )
        }
    }

    fun onHueChanged(hue: Float) {
        _uiState.update { state ->
            val updated = state.hsv.copy(hue = hue.coerceIn(0f, 360f))
            val formats = ColorMath.formatValues(updated)
            state.copy(
                hsv = updated,
                hexInput = formats.hex,
                isHexInvalid = false,
                formats = formats,
            )
        }
    }

    fun onHexInputChanged(input: String) {
        val sanitized = input
            .uppercase()
            .filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
            .let { raw ->
                val withoutHashes = raw.replace("#", "")
                "#${withoutHashes.take(6)}"
            }

        val parsed = ColorMath.parseHex(sanitized)
        _uiState.update { state ->
            if (parsed != null) {
                val updated = ColorMath.rgbToHsv(
                    red = parsed.first,
                    green = parsed.second,
                    blue = parsed.third,
                    fallbackHue = state.hsv.hue,
                )
                state.copy(
                    hsv = updated,
                    hexInput = sanitized,
                    isHexInvalid = false,
                    formats = ColorMath.formatValues(updated),
                )
            } else {
                state.copy(
                    hexInput = sanitized,
                    isHexInvalid = sanitized.length > 1,
                )
            }
        }
    }

    fun normalizeHexInputOnBlur() {
        _uiState.update { state ->
            state.copy(
                hexInput = state.formats.hex,
                isHexInvalid = false,
            )
        }
    }

    fun openFullscreenPreview() {
        _uiState.update { it.copy(isFullscreenPreviewOpen = true) }
    }

    fun closeFullscreenPreview() {
        _uiState.update { it.copy(isFullscreenPreviewOpen = false) }
    }
}
