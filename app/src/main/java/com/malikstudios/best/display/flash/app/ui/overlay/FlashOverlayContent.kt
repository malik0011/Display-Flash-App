package com.malikstudios.best.display.flash.app.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun FlashOverlayContent(
    onRemove: () -> Unit
) {
    var opacityReduced by remember { mutableStateOf(false) }
    val flashAlpha = if (opacityReduced) 0.5f else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = flashAlpha))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { opacityReduced = !opacityReduced }
            ) {
                Text(if (opacityReduced) "Full opacity" else "Reduce opacity (50%)")
            }
            Button(
                onClick = onRemove
            ) {
                Text("Remove overlay")
            }
        }
    }
}
