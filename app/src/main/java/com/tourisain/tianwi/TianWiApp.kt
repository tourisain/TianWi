package com.tourisain.tianwi

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.tourisain.tianwi.data.Place
import com.tourisain.tianwi.data.WeatherRepository
import com.tourisain.tianwi.data.WeatherSnapshot
import com.tourisain.tianwi.data.WeatherStore
import com.tourisain.tianwi.ui.HomeScreen
import com.tourisain.tianwi.ui.LimestoneBackground
import com.tourisain.tianwi.ui.SettingsScreen
import com.tourisain.tianwi.widget.WidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.IOException

@Composable
fun TianWiApp() {
    val context = LocalContext.current
    val store = remember { WeatherStore(context) }
    val repository = remember { WeatherRepository() }
    val backdrop = rememberLayerBackdrop()

    var place by remember { mutableStateOf(store.place) }
    var useFahrenheit by remember { mutableStateOf(store.useFahrenheit) }
    var snapshot by remember { mutableStateOf<WeatherSnapshot?>(store.loadCached()) }
    var loading by remember { mutableStateOf(snapshot == null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var initialResume by remember { mutableStateOf(true) }
    var isResumed by remember { mutableStateOf(false) }

    LaunchedEffect(place, reloadKey) {
        loading = true
        error = null
        try {
            val fresh = repository.weather(place)
            snapshot = fresh
            store.saveCache(fresh)
            WidgetUpdater.updateAll(context)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = if (failure is IOException) {
                "网络连接失败，请稍后再试"
            } else {
                "天气服务暂时不可用，请稍后再试"
            }
        } finally {
            loading = false
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        isResumed = true
        if (initialResume) {
            initialResume = false
        } else {
            reloadKey += 1
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        isResumed = false
    }

    // Keep the visible age honest: while the app is in front, refresh every ten minutes.
    LaunchedEffect(isResumed) {
        if (!isResumed) return@LaunchedEffect
        while (true) {
            delay(10 * 60_000L)
            reloadKey += 1
        }
    }

    fun choosePlace(city: Place) {
        store.place = city
        place = city
        snapshot = store.loadCached(city)
        WidgetUpdater.updateAll(context)
        loading = true
        error = null
        showSettings = false
        reloadKey += 1
    }

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    Box(Modifier.fillMaxSize()) {
        LimestoneBackground(backdrop = backdrop)

        Crossfade(
            targetState = showSettings,
            animationSpec = tween(durationMillis = 260),
            label = "homeSettings"
        ) { settingsVisible ->
            if (settingsVisible) {
                SettingsScreen(
                    useFahrenheit = useFahrenheit,
                    backdrop = backdrop,
                    searchPlaces = { query -> repository.search(query) },
                    onSelectPlace = { city -> choosePlace(city) },
                    onUnitChange = { fahrenheit ->
                        useFahrenheit = fahrenheit
                        store.useFahrenheit = fahrenheit
                        WidgetUpdater.updateAll(context)
                    },
                    onClose = { showSettings = false }
                )
            } else {
                HomeScreen(
                    snapshot = snapshot,
                    useFahrenheit = useFahrenheit,
                    loading = loading,
                    error = error,
                    backdrop = backdrop,
                    onOpenSettings = { showSettings = true },
                    onRefresh = { reloadKey += 1 }
                )
            }
        }
    }
}