package com.gmvp.parayan.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.gmvp.parayan.R

/**
 * Full-bleed serene Mandir sanctuary backdrop rendered behind screens using
 * the bundled atmospheric temple image (`R.drawable.mandir_bg`) layered under
 * a gentle readability scrim so Marathi & English text remain crisp.
 */
@Composable
fun MandirBackground(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    scrimAlpha: Float = if (darkTheme) 0.72f else 0.34f,
    content: @Composable BoxScope.() -> Unit
) {
    val scrimTop = if (darkTheme) Color(0xFF1A100A).copy(alpha = scrimAlpha + 0.08f)
    else Color(0xFFFFF6E8).copy(alpha = scrimAlpha)
    val scrimBottom = if (darkTheme) Color(0xFF120B07).copy(alpha = scrimAlpha + 0.14f)
    else Color(0xFFFFF1DC).copy(alpha = scrimAlpha + 0.08f)

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.mandir_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(colors = listOf(scrimTop, scrimBottom))
                )
        )
        content()
    }
}
