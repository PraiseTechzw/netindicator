package com.praisetechzw.netindicator.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.NeumorphicColors

/**
 * Dual-shadow soft extruded (raised) neumorphic surface drawn with hardware-safe BlurMaskFilter.
 * Renders smoothly on API 24–36 without software rendering fallbacks.
 */
fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 7.dp,
    blur: Dp = 14.dp,
    neuColors: NeumorphicColors,
    surfaceColor: Color = neuColors.base,
    showRim: Boolean = true
): Modifier = this.drawWithCache {
    val radiusPx = cornerRadius.toPx()
    val offsetPx = elevation.toPx()
    val blurPx = blur.toPx().coerceAtLeast(1f)

    val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = neuColors.lightShadow.copy(alpha = if (neuColors.isDark) 0.72f else 0.92f).toArgb()
        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }
    val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = neuColors.darkShadow.copy(alpha = if (neuColors.isDark) 0.95f else 0.85f).toArgb()
        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            surfaceColor.copy(alpha = 1f),
            neuColors.base.copy(alpha = 1f)
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            neuColors.rimHighlight.copy(alpha = if (neuColors.isDark) 0.45f else 0.85f),
            Color.Transparent,
            neuColors.darkShadow.copy(alpha = if (neuColors.isDark) 0.35f else 0.22f)
        )
    )

    val lightRect = RectF(-offsetPx, -offsetPx, size.width - offsetPx, size.height - offsetPx)
    val darkRect = RectF(offsetPx, offsetPx, size.width + offsetPx, size.height + offsetPx)

    onDrawBehind {
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            native.drawRoundRect(darkRect, radiusPx, radiusPx, darkPaint)
            native.drawRoundRect(lightRect, radiusPx, radiusPx, lightPaint)
        }
        drawRoundRect(
            brush = fillBrush,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx)
        )
        if (showRim) {
            drawRoundRect(
                brush = rimBrush,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

/**
 * Dual-shadow carved (inset / recessed) neumorphic cavity drawn using clipped inner strokes.
 */
fun Modifier.neumorphicInset(
    cornerRadius: Dp = 18.dp,
    depth: Dp = 4.dp,
    blur: Dp = 8.dp,
    neuColors: NeumorphicColors,
    floorColor: Color = neuColors.insetFloor
): Modifier = this.drawWithCache {
    val radiusPx = cornerRadius.toPx()
    val depthPx = depth.toPx()
    val blurPx = blur.toPx().coerceAtLeast(1f)
    val strokePx = (depthPx * 2.2f).coerceAtLeast(2f)

    val clipPath = Path().apply {
        addRoundRect(
            RectF(0f, 0f, size.width, size.height),
            radiusPx,
            radiusPx,
            Path.Direction.CW
        )
    }
    val darkStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        color = neuColors.darkShadow.copy(alpha = if (neuColors.isDark) 0.92f else 0.72f).toArgb()
        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }
    val lightStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        color = neuColors.lightShadow.copy(alpha = if (neuColors.isDark) 0.52f else 0.92f).toArgb()
        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
    }
    val darkRect = RectF(
        depthPx * 0.6f,
        depthPx * 0.6f,
        size.width + strokePx * 0.7f,
        size.height + strokePx * 0.7f
    )
    val lightRect = RectF(
        -strokePx * 0.7f,
        -strokePx * 0.7f,
        size.width - depthPx * 0.6f,
        size.height - depthPx * 0.6f
    )

    onDrawBehind {
        drawRoundRect(
            color = floorColor,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx)
        )
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            native.save()
            native.clipPath(clipPath)
            native.drawRoundRect(darkRect, radiusPx, radiusPx, darkStrokePaint)
            native.drawRoundRect(lightRect, radiusPx, radiusPx, lightStrokePaint)
            native.restore()
        }
    }
}

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 7.dp,
    blur: Dp = 14.dp,
    contentPadding: Dp = 20.dp,
    surfaceColor: Color = LocalNeumorphicColors.current.surfaceElevated,
    content: @Composable BoxScope.() -> Unit
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .neumorphicRaised(
                cornerRadius = cornerRadius,
                elevation = elevation,
                blur = blur,
                neuColors = neu,
                surfaceColor = surfaceColor
            )
            .clip(RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NeumorphicInsetWell(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    depth: Dp = 4.dp,
    blur: Dp = 8.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .neumorphicInset(
                cornerRadius = cornerRadius,
                depth = depth,
                blur = blur,
                neuColors = neu
            )
            .clip(RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NeumorphicIconWell(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
    inset: Boolean = false,
    contentDescription: String? = null
) {
    val neu = LocalNeumorphicColors.current
    val radius = size / 2
    val surfaceModifier = if (inset) {
        Modifier.neumorphicInset(cornerRadius = radius, depth = 3.dp, blur = 6.dp, neuColors = neu)
    } else {
        Modifier.neumorphicRaised(
            cornerRadius = radius,
            elevation = 4.dp,
            blur = 9.dp,
            neuColors = neu,
            surfaceColor = neu.surfaceElevated
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .then(surfaceModifier)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
