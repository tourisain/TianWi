package com.tourisain.tianwi.data

import android.content.Context
import org.json.JSONObject

class WeatherStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("tianwi", Context.MODE_PRIVATE)

    var place: Place
        get() = prefs.getString(KEY_PLACE, null)
            ?.let { runCatching { Place.fromJson(JSONObject(it)) }.getOrNull() }
            ?: Place.Shanghai
        set(value) {
            prefs.edit().putString(KEY_PLACE, value.toJson().toString()).apply()
        }

    var useFahrenheit: Boolean
        get() = prefs.getBoolean(KEY_FAHRENHEIT, false)
        set(value) {
            prefs.edit().putBoolean(KEY_FAHRENHEIT, value).apply()
        }

    fun saveCache(snapshot: WeatherSnapshot) {
        prefs.edit()
            .putString(KEY_CACHE, snapshot.rawJson)
            .putString(KEY_CACHE_PLACE, snapshot.place.toJson().toString())
            .putLong(KEY_CACHE_TIME, snapshot.fetchedAt)
            .apply()
    }

    fun loadCached(): WeatherSnapshot? = loadCached(place)

    fun loadCached(target: Place): WeatherSnapshot? {
        val raw = prefs.getString(KEY_CACHE, null) ?: return null
        val storedPlace = prefs.getString(KEY_CACHE_PLACE, null) ?: return null
        val parsedPlace = runCatching { Place.fromJson(JSONObject(storedPlace)) }.getOrNull() ?: return null
        if (!parsedPlace.sameAs(target)) return null
        val time = prefs.getLong(KEY_CACHE_TIME, 0L)
        return runCatching { OpenMeteo.parse(raw, parsedPlace, time) }.getOrNull()
    }

    private companion object {
        const val KEY_PLACE = "place"
        const val KEY_FAHRENHEIT = "fahrenheit"
        const val KEY_CACHE = "cache"
        const val KEY_CACHE_PLACE = "cache_place"
        const val KEY_CACHE_TIME = "cache_time"
    }
}