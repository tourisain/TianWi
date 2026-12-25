package com.tourisain.tianwi.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.tourisain.tianwi.data.DailyWeather
import com.tourisain.tianwi.data.WeatherCodes
import com.tourisain.tianwi.data.WeatherSnapshot
import com.tourisain.tianwi.util.displayTemperature
import com.tourisain.tianwi.util.monthDayZh
import com.tourisain.tianwi.util.weekdayZh
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    snapshot: WeatherSnapshot?,
    useFahrenheit: Boolean,
    loading: Boolean,
    error: String?,
    backdrop: LayerBackdrop,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            TopBar(
                backdrop = backdrop,
                actionDescription = "设置",
                onAction = onOpenSettings,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                SlidersIcon(size = 17.dp)
            }

            if (snapshot == null) {
                EmptyOrLoading(
                    loading = loading,
                    backdrop = backdrop,
                    onRetry = onRefresh,
                    modifier = Modifier.weight(1f)
                )
            } else {
                WeatherContent(
                    snapshot = snapshot,
                    useFahrenheit = useFahrenheit,
                    offline = error != null,
                    onRefresh = onRefresh
                )
            }
        }
    }
}

@Composable
private fun WeatherContent(
    snapshot: WeatherSnapshot,
    useFahrenheit: Boolean,
    offline: Boolean,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(20.dp))
        LocationHeader(snapshot, offline, onRefresh)

        Spacer(Modifier.height(30.dp))
        Hero(snapshot, useFahrenheit)

        Spacer(Modifier.height(34.dp))
        HourlyStrip(snapshot, useFahrenheit)

        Spacer(Modifier.height(32.dp))
        Forecast(snapshot, useFahrenheit)

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun LocationHeader(
    snapshot: WeatherSnapshot,
    offline: Boolean,
    onRefresh: () -> Unit
) {
    val date = snapshot.current.time.toLocalDate()
    val caption = buildString {
        if (offline) append("离线 · ")
        append(date.monthDayZh())
        append(" ")
        append(date.weekdayZh())
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            BasicText(
                snapshot.place.name,
                style = T.city,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(12.dp))
            BasicText(
                caption,
                style = T.microSerif,
                modifier = Modifier.padding(bottom = 3.dp),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1f))
            UpdateStamp(snapshot, onRefresh)
        }
    }
}

@Composable
private fun Hero(snapshot: WeatherSnapshot, useFahrenheit: Boolean) {
    val current = snapshot.current
    val today = snapshot.today
    val temp = current.temperature.displayTemperature(useFahrenheit)

    Box(Modifier.fillMaxWidth()) {
        AnimatedWeatherGlyph(
            code = current.weatherCode,
            isDay = current.isDay,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 4.dp, y = (-4).dp),
            glyphSize = 200.dp,
            strokeWidth = 1.1.dp,
            alpha = 0.18f
        )

        Column(Modifier.padding(horizontal = 24.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                BasicText(temp, style = T.hero, maxLines = 1)
                BasicText(
                    "°",
                    style = T.degree,
                    modifier = Modifier.padding(top = 24.dp, start = 1.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            BasicText(WeatherCodes.label(current.weatherCode), style = T.condition)

            Spacer(Modifier.height(13.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BasicText(
                    "体感 ${current.apparent.displayTemperature(useFahrenheit)}°",
                    style = T.small
                )
                if (today != null) {
                    BasicText(
                        "最高 ${today.max.displayTemperature(useFahrenheit)}°   最低 ${today.min.displayTemperature(useFahrenheit)}°",
                        style = T.small.copy(color = Tertiary)
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyStrip(snapshot: WeatherSnapshot, useFahrenheit: Boolean) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        itemsIndexed(snapshot.hours) { index, hour ->
            val current = index == 0
            Column(
                modifier = Modifier.width(54.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText(
                    hour.time.hour.toString().padStart(2, '0'),
                    style = T.hourTime.copy(color = if (current) Ink else Tertiary)
                )
                Spacer(Modifier.height(12.dp))
                WeatherGlyph(
                    code = hour.weatherCode,
                    isDay = hour.isDay,
                    glyphSize = 22.dp,
                    strokeWidth = 1.05.dp,
                    alpha = if (current) 1f else 0.55f
                )
                Spacer(Modifier.height(11.dp))
                BasicText(
                    "${hour.temperature.displayTemperature(useFahrenheit)}°",
                    style = T.hourTemp.copy(color = if (current) Ink else Secondary)
                )
            }
        }
    }
}

@Composable
private fun Forecast(snapshot: WeatherSnapshot, useFahrenheit: Boolean) {
    val days = snapshot.days
    if (days.isEmpty()) return
    val today = snapshot.current.time.toLocalDate()

    Column(Modifier.padding(horizontal = 24.dp)) {
        days.forEach { day ->
            ForecastRow(
                day = day,
                today = today,
                useFahrenheit = useFahrenheit
            )
        }
    }
}

@Composable
private fun ForecastRow(
    day: DailyWeather,
    today: LocalDate,
    useFahrenheit: Boolean
) {
    val dayLabel = when (day.date) {
        today -> "今天"
        today.plusDays(1) -> "明天"
        else -> day.date.weekdayZh()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            dayLabel,
            style = T.dayName.copy(color = if (day.date == today) Ink else Ink.copy(alpha = 0.78f)),
            modifier = Modifier.width(54.dp)
        )
        WeatherGlyph(
            code = day.weatherCode,
            isDay = true,
            glyphSize = 21.dp,
            strokeWidth = 1.05.dp,
            alpha = 0.85f
        )
        Spacer(Modifier.weight(1f))
        BasicText(
            "${day.min.displayTemperature(useFahrenheit)}°",
            style = T.dayTemp.copy(color = Secondary)
        )
        Spacer(Modifier.width(16.dp))
        BasicText(
            "${day.max.displayTemperature(useFahrenheit)}°",
            style = T.dayTemp
        )
    }
}

@Composable
private fun EmptyOrLoading(
    loading: Boolean,
    backdrop: LayerBackdrop,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        if (loading) {
            LoadingArc(
                size = 24.dp,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText("天气暂不可用", style = T.settingTitle)
                Spacer(Modifier.height(26.dp))
                GlassPill(
                    backdrop = backdrop,
                    onClick = onRetry,
                    contentDescription = "重试",
                    contentPadding = PaddingValues(horizontal = 30.dp)
                ) {
                    BasicText("重试", style = T.button)
                }
            }
        }
    }
}

@Composable
private fun UpdateStamp(snapshot: WeatherSnapshot, onRefresh: () -> Unit) {
    val zone = remember(snapshot.timezone) {
        runCatching { ZoneId.of(snapshot.timezone) }.getOrDefault(ZoneId.systemDefault())
    }
    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val updated = remember(snapshot.fetchedAt, zone) {
        formatter.format(Instant.ofEpochMilli(snapshot.fetchedAt).atZone(zone))
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var active by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { active = true }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { active = false }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000L - now % 1_000L)
        }
    }
    val ageSeconds = (now - snapshot.fetchedAt).coerceAtLeast(0L) / 1_000L
    Pressable(
        onClick = onRefresh,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.semantics { contentDescription = "刷新天气" }
    ) {
        BasicText(
            "更新于 $updated · ${formatAge(ageSeconds)}",
            style = T.microSerif.copy(color = Secondary),
            modifier = Modifier.padding(vertical = 3.dp, horizontal = 2.dp),
            maxLines = 1
        )
    }
}

private fun formatAge(seconds: Long): String = when {
    seconds < 60L -> "${seconds}s"
    seconds < 3_600L -> "${seconds / 60}m ${(seconds % 60).toString().padStart(2, '0')}s"
    else -> "${seconds / 3_600}h ${((seconds % 3_600) / 60).toString().padStart(2, '0')}m ${(seconds % 60).toString().padStart(2, '0')}s"
}

@Composable
private fun LoadingArc(
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "loading")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loadingAngle"
    )
    Canvas(modifier.size(size)) {
        val stroke = 1.dp.toPx()
        val inset = stroke / 2f
        drawArc(
            color = Ink.copy(alpha = 0.14f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(width = stroke)
        )
        drawArc(
            color = Ink.copy(alpha = 0.72f),
            startAngle = angle,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}