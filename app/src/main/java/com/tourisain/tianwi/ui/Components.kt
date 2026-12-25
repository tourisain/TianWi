package com.tourisain.tianwi.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop

@Composable
fun TopBar(
    backdrop: LayerBackdrop,
    actionDescription: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.height(44.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicText("TianWi", style = T.brand)
        }
        Box(Modifier.weight(1f))
        GlassCircle(
            backdrop = backdrop,
            onClick = onAction,
            size = 44.dp,
            contentDescription = actionDescription
        ) {
            action()
        }
    }
}