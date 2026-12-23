package com.ardia.android.ui

import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.ardia.android.theme.LocalGlassDesign
import com.ardia.browser.Page
import kotlinx.coroutines.delay

class GlassBackdropState {
    var bitmap by mutableStateOf<ImageBitmap?>(null)
    var pageOrigin by mutableStateOf(Offset.Zero)
    var pageWidth by mutableStateOf(0)
    var pageHeight by mutableStateOf(0)
    var pageId: String? = null
}

val LocalGlassBackdrop = staticCompositionLocalOf<GlassBackdropState?> { null }

@Composable
fun GlassBackdropCapture(page: Page?, enabled: Boolean) {
    val state = LocalGlassBackdrop.current ?: return
    LaunchedEffect(page, enabled) {
        if (!enabled || page == null) return@LaunchedEffect
        var lastRevision = Long.MIN_VALUE
        var lastCapture = 0L
        while (true) {
            val now = System.currentTimeMillis()
            val revision = page.scrollRevision.value
            if (state.pageId != page.id || revision != lastRevision || now - lastCapture > 2000L) {
                val view = page.view.value
                val capture = runCatching { page.snapshot(320, windowCopy = false) }.getOrNull()
                if (capture != null && view != null && view.width > 0) {
                    val location = IntArray(2)
                    view.getLocationOnScreen(location)
                    state.pageOrigin = Offset(location[0].toFloat(), location[1].toFloat())
                    state.pageWidth = view.width
                    state.pageHeight = view.height
                    state.pageId = page.id
                    state.bitmap = capture.bitmap.asImageBitmap()
                    lastRevision = revision
                    lastCapture = now
                }
            }
            delay(220L)
        }
    }
}

@Composable
fun GlassBlurLayer(modifier: Modifier = Modifier, tint: Color) {
    val state = LocalGlassBackdrop.current
    val bitmap = state?.bitmap
    var origin by rememberOrigin()
    val fallback = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f)
    Box(modifier.clip(androidx.compose.ui.graphics.RectangleShape).background(fallback).onGloballyPositioned { origin = it.positionOnScreen() }) {
        if (bitmap != null && state != null && state.pageWidth > 0) {
            val density = LocalDensity.current
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (state.pageOrigin.x - origin.x).toInt(),
                            (state.pageOrigin.y - origin.y).toInt(),
                        )
                    }
                    .requiredSize(
                        with(density) { state.pageWidth.toDp() },
                        with(density) { state.pageHeight.toDp() },
                    )
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = androidx.compose.ui.graphics.BlurEffect(90f, 90f, TileMode.Clamp)
                        }
                    },
            )
        }
        Box(Modifier.fillMaxSize().background(tint))
    }
}

@Composable
private fun rememberOrigin() = androidx.compose.runtime.remember { mutableStateOf(Offset.Zero) }

@Composable
fun Modifier.glassPillEdge(): Modifier {
    val scheme = MaterialTheme.colorScheme
    return this
        .clip(CircleShape)
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.55f),
                    scheme.onSurface.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.28f),
                ),
            ),
            shape = CircleShape,
        )
}

@Composable
fun glassPillTint(): Brush {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surfaceContainer
    return Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.34f),
            base.copy(alpha = 0.55f),
            base.copy(alpha = 0.68f),
        ),
    )
}

@Composable
fun GlassWindowBlur(radius: Int = 90) {
    if (!LocalGlassDesign.current || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val view = LocalView.current
    SideEffect {
        var current: View? = view
        while (current != null) {
            if (current is DialogWindowProvider) {
                val window = current.window
                val params = window.attributes
                params.flags = params.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                params.blurBehindRadius = radius
                params.dimAmount = 0.18f
                window.attributes = params
                return@SideEffect
            }
            current = current.parent as? View
        }
        var root: View = view
        while ((root.parent as? ViewGroup) != null) root = root.parent as View
        val params = root.layoutParams as? WindowManager.LayoutParams ?: return@SideEffect
        if (params.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND == 0) {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            params.blurBehindRadius = radius
            val manager = view.context.getSystemService(WindowManager::class.java)
            runCatching { manager?.updateViewLayout(root, params) }
        }
    }
}
