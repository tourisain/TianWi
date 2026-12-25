package com.tourisain.tianwi.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tourisain.tianwi.R

val Limestone = Color(0xFFF2EFE8)
val LimestoneLight = Color(0xFFF9F6F0)
val LimestoneDeep = Color(0xFFE8E2D7)
val Ink = Color(0xFF111111)
val Secondary = Color(0xFF6E685E)
val Tertiary = Color(0xFFA29A8D)
val Hairline = Color(0x17111111)
val GlassTint = Color(0x14FFFFFF)

val BrandFont = FontFamily(
    Font(R.font.bodoni_regular, FontWeight.Normal),
    Font(R.font.bodoni_medium, FontWeight.Medium)
)

val NumberFont = FontFamily(
    Font(R.font.cormorant_light, FontWeight.Light),
    Font(R.font.cormorant_regular, FontWeight.Normal),
    Font(R.font.cormorant_medium, FontWeight.Medium),
    Font(R.font.cormorant_italic, FontWeight.Normal, FontStyle.Italic)
)

val SansFont = FontFamily(
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium)
)

val CjkFont = FontFamily(
    Font(R.font.noto_serif_sc, FontWeight.Normal)
)

object T {
    val brand = TextStyle(
        fontFamily = BrandFont,
        fontWeight = FontWeight.Medium,
        fontSize = 27.sp,
        letterSpacing = 0.3.sp,
        color = Ink
    )

    val overline = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 9.5.sp,
        letterSpacing = 2.1.sp,
        color = Secondary
    )

    val section = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 2.0.sp,
        color = Secondary
    )

    val city = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 23.sp,
        lineHeight = 30.sp,
        letterSpacing = 1.2.sp,
        color = Ink
    )

    val clock = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Light,
        fontSize = 24.sp,
        letterSpacing = 0.4.sp,
        color = Ink
    )

    val hero = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Light,
        fontSize = 126.sp,
        lineHeight = 128.sp,
        letterSpacing = (-2.2).sp,
        color = Ink
    )

    val degree = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Light,
        fontSize = 50.sp,
        lineHeight = 56.sp,
        color = Ink
    )

    val condition = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = 1.0.sp,
        color = Ink
    )

    val body = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 23.sp,
        color = Secondary
    )

    val small = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 20.sp,
        color = Secondary
    )

    val micro = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 9.5.sp,
        letterSpacing = 0.7.sp,
        color = Tertiary
    )

    val microSerif = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 10.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.5.sp,
        color = Tertiary
    )

    val label = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.9.sp,
        color = Secondary
    )

    val value = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Normal,
        fontSize = 27.sp,
        lineHeight = 30.sp,
        color = Ink
    )

    val valueUnit = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        letterSpacing = 0.5.sp,
        color = Tertiary
    )

    val hourTime = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 9.5.sp,
        letterSpacing = 1.0.sp,
        color = Secondary
    )

    val hourTemp = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        color = Ink
    )

    val dayName = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        letterSpacing = 0.6.sp,
        color = Ink
    )

    val dayDate = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        letterSpacing = 1.0.sp,
        color = Tertiary
    )

    val dayTemp = TextStyle(
        fontFeatureSettings = "lnum",
        fontFamily = NumberFont,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        color = Ink
    )

    val button = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 1.0.sp,
        color = Ink
    )

    val settingTitle = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        letterSpacing = 1.2.sp,
        color = Ink
    )

    val input = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        letterSpacing = 0.6.sp,
        color = Ink
    )

    val resultName = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.6.sp,
        color = Ink
    )

    val resultMeta = TextStyle(
        fontFamily = CjkFont,
        fontWeight = FontWeight.Normal,
        fontSize = 10.5.sp,
        letterSpacing = 0.4.sp,
        color = Tertiary
    )

    val segmented = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 1.2.sp
    )
}