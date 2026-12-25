package com.tourisain.tianwi.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.tourisain.tianwi.BuildConfig
import com.tourisain.tianwi.data.Place
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    useFahrenheit: Boolean,
    backdrop: LayerBackdrop,
    searchPlaces: suspend (String) -> List<Place>,
    onSelectPlace: (Place) -> Unit,
    onUnitChange: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Place>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        val text = query.trim()
        results = emptyList()
        searched = false
        failed = false
        if (text.isEmpty()) {
            return@LaunchedEffect
        }
        delay(320)
        runCatching { searchPlaces(text) }
            .onSuccess {
                results = it
                searched = true
            }
            .onFailure {
                failed = true
                searched = true
            }
    }

    fun pick(city: Place) {
        query = ""
        results = emptyList()
        searched = false
        keyboard?.hide()
        focusManager.clearFocus()
        onSelectPlace(city)
    }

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
                .imePadding()
                .navigationBarsPadding()
        ) {
            TopBar(
                backdrop = backdrop,
                actionDescription = "关闭设置",
                onAction = onClose,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                CloseIcon(size = 12.dp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(26.dp))

                GlassSearchField(
                    backdrop = backdrop,
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "搜索城市",
                    onSearch = {
                        keyboard?.hide()
                        focusManager.clearFocus()
                    }
                )

                if (failed) {
                    Spacer(Modifier.height(12.dp))
                    BasicText("网络错误", style = T.microSerif.copy(color = Tertiary))
                } else if (searched && results.isEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    BasicText("无结果", style = T.microSerif.copy(color = Tertiary))
                }

                if (results.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    results.forEach { city ->
                        CityResult(city = city, onPick = { pick(city) })
                    }
                }

                Spacer(Modifier.height(30.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicText(
                        "单位",
                        style = T.microSerif.copy(letterSpacing = 1.8.sp)
                    )
                    Spacer(Modifier.weight(1f))
                    GlassPill(
                        backdrop = backdrop,
                        onClick = { onUnitChange(!useFahrenheit) },
                        height = 38.dp,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        contentDescription = if (useFahrenheit) "切换为摄氏度" else "切换为华氏度"
                    ) {
                        BasicText(
                            if (useFahrenheit) "°F" else "°C",
                            style = T.segmented.copy(color = Ink)
                        )
                    }
                }

                Spacer(Modifier.height(46.dp))
                BasicText(
                    "关于",
                    style = T.microSerif.copy(letterSpacing = 2.0.sp)
                )
                Spacer(Modifier.height(12.dp))
                BasicText(
                    "TianWi",
                    style = T.brand.copy(fontSize = 22.sp)
                )
                Spacer(Modifier.height(7.dp))
                BasicText(
                    "版本 ${BuildConfig.VERSION_NAME}",
                    style = T.microSerif.copy(color = Secondary)
                )
                Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText(
                        "开发者",
                        style = T.microSerif.copy(color = Tertiary)
                    )
                    Spacer(Modifier.width(12.dp))
                    BasicText(
                        "tourisain@163.com",
                        style = T.microSerif.copy(
                            fontFamily = SansFont,
                            color = Secondary
                        )
                    )
                }
                Spacer(Modifier.height(30.dp))
            }

        }
    }
}

@Composable
private fun CityResult(city: Place, onPick: () -> Unit) {
    Pressable(
        onClick = onPick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 2.dp)
        ) {
            BasicText(
                city.name,
                style = T.resultName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (city.subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                BasicText(
                    city.subtitle,
                    style = T.resultMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}