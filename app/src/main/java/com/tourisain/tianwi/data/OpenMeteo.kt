package com.tourisain.tianwi.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

object OpenMeteo {

    fun parse(raw: String, place: Place, fetchedAt: Long): WeatherSnapshot {
        val root = JSONObject(raw)
        val timezone = root.optString("timezone", place.timezone)
        val utcOffset = root.optInt("utc_offset_seconds", 0)

        val currentJson = root.getJSONObject("current")
        val current = CurrentWeather(
            time = LocalDateTime.parse(currentJson.getString("time")),
            temperature = currentJson.getDouble("temperature_2m"),
            apparent = currentJson.getDouble("apparent_temperature"),
            humidity = currentJson.optInt("relative_humidity_2m"),
            windSpeed = currentJson.optDouble("wind_speed_10m", 0.0),
            windDirection = currentJson.optInt("wind_direction_10m"),
            weatherCode = currentJson.optInt("weather_code"),
            isDay = currentJson.optInt("is_day", 1) == 1
        )

        val hourlyJson = root.getJSONObject("hourly")
        val hourTimes = hourlyJson.getJSONArray("time")
        val hourTemps = hourlyJson.getJSONArray("temperature_2m")
        val hourCodes = hourlyJson.optJSONArray("weather_code")
        val hourPrecip = hourlyJson.optJSONArray("precipitation_probability")
        val hourDay = hourlyJson.optJSONArray("is_day")

        val allHours = ArrayList<HourlyWeather>(hourTimes.length())
        for (i in 0 until hourTimes.length()) {
            allHours += HourlyWeather(
                time = LocalDateTime.parse(hourTimes.getString(i)),
                temperature = hourTemps.getDouble(i),
                weatherCode = hourCodes?.optInt(i, 0) ?: 0,
                precipitationProbability = hourPrecip?.optInt(i, 0) ?: 0,
                isDay = hourDay?.optInt(i, 1) != 0
            )
        }
        val start = current.time.truncatedTo(ChronoUnit.HOURS)
        val upcoming = allHours.filter { !it.time.isBefore(start) }.take(24)
        val hours = if (upcoming.isEmpty()) allHours.take(24) else upcoming

        val dailyJson = root.getJSONObject("daily")
        val dayTimes = dailyJson.getJSONArray("time")
        val dayCodes = dailyJson.optJSONArray("weather_code")
        val dayMax = dailyJson.getJSONArray("temperature_2m_max")
        val dayMin = dailyJson.getJSONArray("temperature_2m_min")
        val dayUv = dailyJson.optJSONArray("uv_index_max")
        val daySunrise = dailyJson.optJSONArray("sunrise")
        val daySunset = dailyJson.optJSONArray("sunset")

        val days = ArrayList<DailyWeather>(dayTimes.length())
        for (i in 0 until dayTimes.length()) {
            days += DailyWeather(
                date = LocalDate.parse(dayTimes.getString(i)),
                weatherCode = dayCodes?.optInt(i, 0) ?: 0,
                max = dayMax.getDouble(i),
                min = dayMin.getDouble(i),
                uvIndex = dayUv?.optDouble(i, 0.0) ?: 0.0,
                sunrise = daySunrise?.optString(i)?.takeIf { it.isNotBlank() }?.let {
                    runCatching { LocalDateTime.parse(it) }.getOrNull()
                },
                sunset = daySunset?.optString(i)?.takeIf { it.isNotBlank() }?.let {
                    runCatching { LocalDateTime.parse(it) }.getOrNull()
                }
            )
        }

        return WeatherSnapshot(
            place = place,
            timezone = timezone,
            utcOffsetSeconds = utcOffset,
            current = current,
            hours = hours,
            days = days,
            fetchedAt = fetchedAt,
            rawJson = raw
        )
    }

    fun parsePlaces(raw: String): List<Place> {
        val root = JSONObject(raw)
        val results: JSONArray = root.optJSONArray("results") ?: return emptyList()
        val places = ArrayList<Place>(results.length())
        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val name = item.optString("name").trim()
            if (name.isEmpty()) continue
            places += Place(
                name = name,
                admin = item.optString("admin1").trim(),
                country = item.optString("country").trim(),
                latitude = item.getDouble("latitude"),
                longitude = item.getDouble("longitude"),
                timezone = item.optString("timezone", "auto")
            )
        }
        return places
    }
}