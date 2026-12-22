package com.examont.app.theme

import androidx.compose.ui.graphics.Color

/**
 * Оригинальная палитра бренда «Экзамент».
 * Не пересекается с палитрой Duolingo (зелёный + голубой).
 */
object ExamontColor {
    val Primary = Color(0xFF5B4AEC)      // индиго-фиолетовый
    val PrimaryContainer = Color(0xFFE8EDFF)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryVariant = Color(0xFF4533C8)

    val Secondary = Color(0xFFF6A700)    // оранжевый-акцент маскота Бобрсвета
    val SecondaryContainer = Color(0xFFFFEFD2)
    val OnSecondary = Color(0xFF3A2700)
    val SecondaryDark = Color(0xFF9A6400) // оранжевый для текста на светлом фоне

    val Background = Color(0xFFFCFAFF)
    val OnBackground = Color(0xFF1E1B2B)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF3EEFF)
    val OnSurface = Color(0xFF1E1B2B)
    val OnSurfaceVariant = Color(0xFF6E6680)

    val Error = Color(0xFFC62828)
    val ErrorContainer = Color(0xFFFFEBEE)
    val OnError = Color(0xFFFFFFFF)

    val Success = Color(0xFF2E7D32)
    val SuccessContainer = Color(0xFFE8F5E9)
    val OnSuccess = Color(0xFFFFFFFF)

    val HintText = Color(0xFF8A84A0)
    val Divider = Color(0xFFE8E4FF)
    val CardBg = Color(0xFFFFFFFF)
    val Stroke = Color(0xFFD8D2FF)

    val MascotAccent = Secondary
    val BrandPrimary = Primary
}
