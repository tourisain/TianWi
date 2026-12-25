package com.tourisain.tianwi.util

import java.time.LocalDate
import kotlin.math.roundToInt

fun Double.displayTemperature(useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) this * 9.0 / 5.0 + 32.0 else this
    return value.roundToInt().toString()
}

fun LocalDate.weekdayZh(): String = when (dayOfWeek.value) {
    1 -> "周一"
    2 -> "周二"
    3 -> "周三"
    4 -> "周四"
    5 -> "周五"
    6 -> "周六"
    else -> "周日"
}

fun LocalDate.monthDayZh(): String = "${monthValue}月${dayOfMonth}日"
