package com.tourisain.tianwi.data

import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime

enum class WeatherKind {
    CLEAR, PARTLY, CLOUDY, FOG, DRIZZLE, RAIN, SNOW, STORM
}

object WeatherCodes {
    fun kind(code: Int): WeatherKind = when (code) {
        0, 1 -> WeatherKind.CLEAR
        2 -> WeatherKind.PARTLY
        3 -> WeatherKind.CLOUDY
        45, 48 -> WeatherKind.FOG
        51, 53, 55, 56, 57 -> WeatherKind.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherKind.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherKind.SNOW
        95, 96, 99 -> WeatherKind.STORM
        else -> WeatherKind.CLOUDY
    }

    fun label(code: Int): String = when (code) {
        0 -> "晴朗"
        1 -> "大致晴朗"
        2 -> "局部多云"
        3 -> "阴"
        45 -> "雾"
        48 -> "雾凇"
        51, 53 -> "毛毛雨"
        55 -> "细雨"
        56, 57 -> "冻毛毛雨"
        61 -> "小雨"
        63 -> "中雨"
        65 -> "大雨"
        66, 67 -> "冻雨"
        71 -> "小雪"
        73 -> "中雪"
        75 -> "大雪"
        77 -> "米雪"
        80, 81 -> "阵雨"
        82 -> "强阵雨"
        85, 86 -> "阵雪"
        95 -> "雷暴"
        96 -> "雷暴伴冰雹"
        99 -> "强雷暴"
        else -> "多云"
    }

    fun english(code: Int): String = when (code) {
        0 -> "Clear"
        1 -> "Mostly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing Drizzle"
        61 -> "Light Rain"
        63 -> "Rain"
        65 -> "Heavy Rain"
        66, 67 -> "Freezing Rain"
        71, 73, 75 -> "Snow"
        77 -> "Snow Grains"
        80, 81 -> "Showers"
        82 -> "Heavy Showers"
        85, 86 -> "Snow Showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm"
        else -> "Cloudy"
    }
}

data class Place(
    val name: String,
    val admin: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String
) {
    val subtitle: String
        get() = listOf(admin, country)
            .filter { it.isNotBlank() && it != name }
            .distinct()
            .joinToString(" · ")

    fun sameAs(other: Place): Boolean =
        name == other.name &&
            kotlin.math.abs(latitude - other.latitude) < 0.01 &&
            kotlin.math.abs(longitude - other.longitude) < 0.01

    fun toJson(): JSONObject = JSONObject()
        .put("name", name)
        .put("admin", admin)
        .put("country", country)
        .put("latitude", latitude)
        .put("longitude", longitude)
        .put("timezone", timezone)

    companion object {
        fun fromJson(json: JSONObject): Place = Place(
            name = json.optString("name"),
            admin = json.optString("admin"),
            country = json.optString("country"),
            latitude = json.getDouble("latitude"),
            longitude = json.getDouble("longitude"),
            timezone = json.optString("timezone", "Asia/Shanghai")
        )

        val Shanghai = Place(
            name = "上海",
            admin = "上海市",
            country = "中国",
            latitude = 31.2304,
            longitude = 121.4737,
            timezone = "Asia/Shanghai"
        )
    }
}

data class CurrentWeather(
    val time: LocalDateTime,
    val temperature: Double,
    val apparent: Double,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val weatherCode: Int,
    val isDay: Boolean
)

data class HourlyWeather(
    val time: LocalDateTime,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val isDay: Boolean
)

data class DailyWeather(
    val date: LocalDate,
    val weatherCode: Int,
    val max: Double,
    val min: Double,
    val uvIndex: Double,
    val sunrise: LocalDateTime?,
    val sunset: LocalDateTime?
)

data class WeatherSnapshot(
    val place: Place,
    val timezone: String,
    val utcOffsetSeconds: Int,
    val current: CurrentWeather,
    val hours: List<HourlyWeather>,
    val days: List<DailyWeather>,
    val fetchedAt: Long,
    val rawJson: String = ""
) {
    val today: DailyWeather? get() = days.firstOrNull()
}