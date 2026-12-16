package com.zenui.launcher.data

import android.provider.Settings
import java.math.BigDecimal
import java.math.MathContext

data class SmartSettingShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val settingsAction: String,
    val keywords: List<String>
)

data class SmartMathResult(
    val expression: String,
    val formattedResult: String
)

object SmartSearchEngine {

    private val allShortcuts = listOf(
        SmartSettingShortcut(
            id = "wifi",
            title = "Wi-Fi & Network",
            subtitle = "Manage wireless connections",
            settingsAction = Settings.ACTION_WIFI_SETTINGS,
            keywords = listOf("wifi", "wi-fi", "network", "internet", "wlan")
        ),
        SmartSettingShortcut(
            id = "bluetooth",
            title = "Bluetooth",
            subtitle = "Pair headphones and devices",
            settingsAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            keywords = listOf("bluetooth", "bt", "audio", "headphone", "pair")
        ),
        SmartSettingShortcut(
            id = "display",
            title = "Display & Brightness",
            subtitle = "Screen timeout, font size, brightness",
            settingsAction = Settings.ACTION_DISPLAY_SETTINGS,
            keywords = listOf("display", "screen", "brightness", "font", "wallpaper", "dark")
        ),
        SmartSettingShortcut(
            id = "sound",
            title = "Sound & Vibration",
            subtitle = "Ringtone, media volume, alerts",
            settingsAction = Settings.ACTION_SOUND_SETTINGS,
            keywords = listOf("sound", "volume", "ringtone", "vibrate", "audio")
        ),
        SmartSettingShortcut(
            id = "battery",
            title = "Battery & Power",
            subtitle = "Battery usage and power saving",
            settingsAction = Settings.ACTION_BATTERY_SAVER_SETTINGS,
            keywords = listOf("battery", "power", "charge", "saver", "energy")
        ),
        SmartSettingShortcut(
            id = "storage",
            title = "Storage & Memory",
            subtitle = "Internal space and cached files",
            settingsAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            keywords = listOf("storage", "memory", "space", "clean", "ram")
        ),
        SmartSettingShortcut(
            id = "apps",
            title = "Apps & Notifications",
            subtitle = "Manage installed applications",
            settingsAction = Settings.ACTION_APPLICATION_SETTINGS,
            keywords = listOf("apps", "applications", "uninstall", "permissions", "default")
        ),
        SmartSettingShortcut(
            id = "locale",
            title = "Language & Input",
            subtitle = "System language and keyboard",
            settingsAction = Settings.ACTION_LOCALE_SETTINGS,
            keywords = listOf("language", "locale", "keyboard", "persian", "english")
        ),
        SmartSettingShortcut(
            id = "datetime",
            title = "Date & Time",
            subtitle = "Time zone and clock format",
            settingsAction = Settings.ACTION_DATE_SETTINGS,
            keywords = listOf("date", "time", "clock", "zone")
        ),
        SmartSettingShortcut(
            id = "about",
            title = "About Phone",
            subtitle = "Model, Android version, build info",
            settingsAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            keywords = listOf("about", "phone", "zenfone", "device", "model", "android")
        )
    )

    fun matchSettings(query: String): List<SmartSettingShortcut> {
        val trimmed = query.trim().lowercase()
        if (trimmed.length < 2) return emptyList()
        return allShortcuts.filter { shortcut ->
            shortcut.title.lowercase().contains(trimmed) ||
                shortcut.keywords.any { it.contains(trimmed) || trimmed.contains(it) }
        }.take(3)
    }

    /**
     * Evaluates safe arithmetic expressions like "150*4", "(12+8)/5", "99.5-14.25".
     * Returns null unless the input is a valid math expression containing at least one operator.
     */
    fun evaluateMath(rawQuery: String): SmartMathResult? {
        val normalized = rawQuery
            .trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")

        if (normalized.length < 3) return null
        val hasOperator = normalized.any { it == '+' || it == '-' || it == '*' || it == '/' }
        if (!hasOperator) return null
        if (!normalized.all { it.isDigit() || it in "+-*/()." }) return null

        val parser = MathParser(normalized)
        val result = runCatching { parser.parse() }.getOrNull() ?: return null
        val formatted = if (result.compareTo(BigDecimal.ZERO) == 0) {
            "0"
        } else {
            result.stripTrailingZeros().toPlainString()
        }
        if (formatted.length > 18) return null
        return SmartMathResult(expression = rawQuery.trim(), formattedResult = formatted)
    }

    private class MathParser(private val input: String) {
        private var pos = 0

        fun parse(): BigDecimal {
            val value = parseExpression()
            if (pos != input.length) throw IllegalArgumentException("Unexpected trailing token")
            return value
        }

        private fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        left = left.add(parseTerm(), MathContext.DECIMAL64)
                    }
                    '-' -> {
                        pos++
                        left = left.subtract(parseTerm(), MathContext.DECIMAL64)
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): BigDecimal {
            var left = parseFactor()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> {
                        pos++
                        left = left.multiply(parseFactor(), MathContext.DECIMAL64)
                    }
                    '/' -> {
                        pos++
                        val right = parseFactor()
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Divide by zero")
                        }
                        left = left.divide(right, MathContext.DECIMAL64)
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseFactor(): BigDecimal {
            if (pos >= input.length) throw IllegalArgumentException("Unexpected end")
            val ch = input[pos]
            if (ch == '+') {
                pos++
                return parseFactor()
            }
            if (ch == '-') {
                pos++
                return parseFactor().negate()
            }
            if (ch == '(') {
                pos++
                val inner = parseExpression()
                if (pos >= input.length || input[pos] != ')') {
                    throw IllegalArgumentException("Unclosed parenthesis")
                }
                pos++
                return inner
            }
            val start = pos
            var dotSeen = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !dotSeen) {
                    dotSeen = true
                    pos++
                } else {
                    break
                }
            }
            if (pos == start) throw IllegalArgumentException("Expected number")
            return BigDecimal(input.substring(start, pos))
        }
    }
}
