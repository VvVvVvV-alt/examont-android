package com.examont.app.theme

import androidx.compose.foundation.text.FontFamily
import androidx.compose.ui.text.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.googlefonts.Roboto
import androidx.compose.ui.unit.sp

val RobotoFontFamily = FontFamily(Roboto)

val ExamontTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(fontFamily = RobotoFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontFamily = RobotoFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = RobotoFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = RobotoFontFamily, fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = RobotoFontFamily, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = RobotoFontFamily, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = RobotoFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium),
    caption = TextStyle(fontFamily = RobotoFontFamily, fontSize = 12.sp)
)
