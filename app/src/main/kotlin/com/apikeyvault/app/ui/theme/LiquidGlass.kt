package com.apikeyvault.app.ui.theme

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apikeyvault.app.ui.theme.backdrop.Backdrop
import com.apikeyvault.app.ui.theme.backdrop.backdrops.layerBackdrop
import com.apikeyvault.app.ui.theme.backdrop.backdrops.rememberLayerBackdrop
import com.apikeyvault.app.ui.theme.backdrop.drawBackdrop
import com.apikeyvault.app.ui.theme.backdrop.effects.blur
import com.apikeyvault.app.ui.theme.backdrop.effects.colorControls
import com.apikeyvault.app.ui.theme.backdrop.effects.lens
import com.apikeyvault.app.ui.theme.backdrop.highlight.Highlight
import com.apikeyvault.app.ui.theme.backdrop.shadow.Shadow

val LocalAppBackdrop = compositionLocalOf<Backdrop?> { null }

private const val GLASS_VIBRANCY = 1f
private const val GLASS_BLUR_RADIUS_DP = 10f
private const val GLASS_LENS_HEIGHT_DP = 24f
private const val GLASS_LENS_AMOUNT_DP = 24f
private const val GLASS_RESOLUTION_SCALE = 0.35f

@Composable
fun LiquidGlassMeshCanvas(
  modifier: Modifier = Modifier,
  darkTheme: Boolean = LocalVaultDarkTheme.current,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val baseGradient = if (darkTheme) {
      listOf(Color(0xFF020105), Color(0xFF070310), Color(0xFF030107))
    } else {
      listOf(Color(0xFFFFF8F3), Color(0xFFFCEEE4), Color(0xFFF6E6DA))
    }
    drawRect(
      brush = Brush.linearGradient(
        colors = baseGradient,
        start = Offset.Zero,
        end = Offset(size.width, size.height),
      )
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = if (darkTheme) {
          listOf(Color(0xFF6B21A8).copy(alpha = 0.28f), Color.Transparent)
        } else {
          listOf(Color(0xFFEA580C).copy(alpha = 0.36f), Color.Transparent)
        },
        center = Offset(size.width * 0.14f, size.height * 0.10f),
        radius = size.width * 0.85f,
      ),
      center = Offset(size.width * 0.14f, size.height * 0.10f),
      radius = size.width * 0.85f,
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = if (darkTheme) {
          listOf(Color(0xFF86198F).copy(alpha = 0.18f), Color.Transparent)
        } else {
          listOf(Color(0xFFC2410C).copy(alpha = 0.26f), Color.Transparent)
        },
        center = Offset(size.width * 0.90f, size.height * 0.38f),
        radius = size.width * 0.78f,
      ),
      center = Offset(size.width * 0.90f, size.height * 0.38f),
      radius = size.width * 0.78f,
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = if (darkTheme) {
          listOf(Color(0xFF4C1D95).copy(alpha = 0.24f), Color.Transparent)
        } else {
          listOf(Color(0xFFF97316).copy(alpha = 0.28f), Color.Transparent)
        },
        center = Offset(size.width * 0.34f, size.height * 0.56f),
        radius = size.width * 0.68f,
      ),
      center = Offset(size.width * 0.34f, size.height * 0.56f),
      radius = size.width * 0.68f,
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = if (darkTheme) {
          listOf(Color(0xFF581C87).copy(alpha = 0.20f), Color.Transparent)
        } else {
          listOf(Color(0xFFFB923C).copy(alpha = 0.34f), Color.Transparent)
        },
        center = Offset(size.width * 0.22f, size.height * 0.88f),
        radius = size.width * 0.82f,
      ),
      center = Offset(size.width * 0.22f, size.height * 0.88f),
      radius = size.width * 0.82f,
    )
  }
}

/**
 * Atmospheric fluid mesh backdrop recorded into a [LayerBackdrop] so foreground Liquid Glass
 * surfaces refract and blur real color gradients and content behind them (BitChord / Kyant0 style).
 */
@Composable
fun LiquidGlassBackdrop(
  modifier: Modifier = Modifier,
  darkTheme: Boolean = LocalVaultDarkTheme.current,
  content: @Composable BoxScope.() -> Unit,
) {
  val bgBackdrop = rememberLayerBackdrop()

  Box(modifier = modifier.fillMaxSize()) {
    LiquidGlassMeshCanvas(
      darkTheme = darkTheme,
      modifier = Modifier
        .fillMaxSize()
        .layerBackdrop(bgBackdrop),
    )

    CompositionLocalProvider(LocalAppBackdrop provides bgBackdrop) {
      content()
    }
  }
}

/**
 * BitChord-style real GPU Liquid Glass modifier using RenderEffect blur, vibrancy color controls,
 * AGSL rounded-rect lens refraction + chromatic aberration (API 33+), directional specular
 * [Highlight], and ambient [Shadow]. Falls back cleanly on API 26-30.
 */
@Composable
fun Modifier.liquidGlassSurface(
  shape: CornerBasedShape,
  surfaceTint: Color? = null,
  surfaceBrush: Brush? = null,
  blurRadiusDp: Float = GLASS_BLUR_RADIUS_DP,
  lensHeightDp: Float = GLASS_LENS_HEIGHT_DP,
  lensAmountDp: Float = GLASS_LENS_AMOUNT_DP,
  enableLens: Boolean = true,
  highlightWidth: Dp = 0.8.dp,
  highlightAlpha: Float = if (LocalVaultDarkTheme.current) 0.78f else 0.92f,
): Modifier {
  val backdrop = LocalAppBackdrop.current
  val darkTheme = LocalVaultDarkTheme.current
  val defaultTint = if (darkTheme) {
    Color(0xFF140B22).copy(alpha = 0.44f)
  } else {
    Color(0xFFFFFAF7).copy(alpha = 0.46f)
  }
  val resolvedTint = surfaceTint ?: defaultTint

  if (backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
    val borderColor = if (darkTheme) Color(0xFFD8B4FE).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.92f)
    val baseMod = this.clip(shape)
    val filledMod = if (surfaceBrush != null) {
      baseMod.background(surfaceBrush, shape)
    } else {
      baseMod.background(resolvedTint, shape)
    }
    return filledMod.border(1.dp, borderColor, shape)
  }

  val density = LocalDensity.current
  val blurPx = with(density) { blurRadiusDp.dp.toPx() } * GLASS_RESOLUTION_SCALE
  val lensHeightPx = with(density) { lensHeightDp.dp.toPx() } * GLASS_RESOLUTION_SCALE
  val lensAmountPx = with(density) { lensAmountDp.dp.toPx() } * GLASS_RESOLUTION_SCALE

  return drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
      colorControls(saturation = 1f + 0.5f * GLASS_VIBRANCY)
      blur(blurPx)
      if (enableLens && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        lens(
          refractionHeight = lensHeightPx,
          refractionAmount = lensAmountPx,
          depthEffect = true,
          chromaticAberration = true,
        )
      }
    },
    highlight = { Highlight(width = highlightWidth, alpha = highlightAlpha) },
    shadow = { Shadow.Default },
    onDrawSurface = {
      if (surfaceBrush != null) {
        drawRect(brush = surfaceBrush, size = size)
      } else {
        drawRect(color = resolvedTint, size = size)
      }
    },
    backdropScale = GLASS_RESOLUTION_SCALE,
  )
}

/**
 * Translucent Liquid Glass card powered by real backdrop blur + AGSL lens refraction (when not
 * inside a separate opaque Dialog window).
 */
@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: CornerBasedShape = RoundedCornerShape(26.dp),
  elevation: Dp = 12.dp,
  tint: Color? = null,
  opaqueGlass: Boolean = false,
  darkTheme: Boolean = LocalVaultDarkTheme.current,
  content: @Composable BoxScope.() -> Unit,
) {
  if (!opaqueGlass && LocalAppBackdrop.current != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val glassTint = if (darkTheme) {
      (tint ?: Color(0xFF160D28)).copy(alpha = 0.42f)
    } else {
      (tint ?: Color(0xFFFFFAF7)).copy(alpha = 0.46f)
    }
    Box(
      modifier = modifier.liquidGlassSurface(
        shape = shape,
        surfaceTint = glassTint,
      ),
      content = content,
    )
    return
  }

  val fillBrush = if (darkTheme) {
    val base = tint ?: Color(0xFF1A102E)
    Brush.verticalGradient(
      colors = listOf(
        base.copy(alpha = if (opaqueGlass) 0.94f else 0.58f),
        base.copy(alpha = if (opaqueGlass) 0.88f else 0.34f),
      )
    )
  } else {
    val base = tint ?: Color.White
    Brush.verticalGradient(
      colors = listOf(
        base.copy(alpha = if (opaqueGlass) 0.96f else 0.76f),
        base.copy(alpha = if (opaqueGlass) 0.90f else 0.46f),
      )
    )
  }

  val rimBrush = if (darkTheme) {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFFE9D5FF).copy(alpha = 0.55f),
        Color.White.copy(alpha = 0.12f),
        Color(0xFFA855F7).copy(alpha = 0.38f),
      ),
      start = Offset.Zero,
      end = Offset(720f, 720f),
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.98f),
        Color.White.copy(alpha = 0.45f),
        Color(0xFFFB923C).copy(alpha = 0.50f),
      ),
      start = Offset.Zero,
      end = Offset(720f, 720f),
    )
  }

  val shadowColor = if (darkTheme) {
    Color(0xFFA855F7).copy(alpha = 0.30f)
  } else {
    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
  }

  Box(
    modifier = modifier
      .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = shadowColor,
        spotColor = shadowColor,
      )
      .clip(shape)
      .background(brush = fillBrush)
      .border(width = 1.25.dp, brush = rimBrush, shape = shape),
    content = content,
  )
}

/**
 * Recessed frosted glass well with subtle inner rim and translucent fill.
 */
@Composable
fun LiquidGlassWell(
  modifier: Modifier = Modifier,
  shape: CornerBasedShape = RoundedCornerShape(18.dp),
  darkTheme: Boolean = LocalVaultDarkTheme.current,
  content: @Composable BoxScope.() -> Unit,
) {
  val fillBrush = if (darkTheme) {
    Brush.verticalGradient(
      listOf(
        Color(0xFF140B24).copy(alpha = 0.56f),
        Color(0xFF090512).copy(alpha = 0.42f),
      )
    )
  } else {
    Brush.verticalGradient(
      listOf(
        Color.White.copy(alpha = 0.62f),
        Color(0xFFF6E7DC).copy(alpha = 0.48f),
      )
    )
  }
  val borderBrush = if (darkTheme) {
    Brush.linearGradient(
      listOf(Color(0xFFD8B4FE).copy(alpha = 0.38f), Color(0xFF9333EA).copy(alpha = 0.16f))
    )
  } else {
    Brush.linearGradient(
      listOf(Color.White.copy(alpha = 0.96f), Color(0xFFFDBA74).copy(alpha = 0.45f))
    )
  }

  Box(
    modifier = modifier
      .clip(shape)
      .background(brush = fillBrush)
      .border(width = 1.dp, brush = borderBrush, shape = shape),
    content = content,
  )
}

fun accentGradientColors(darkTheme: Boolean): List<Color> =
  if (darkTheme) {
    listOf(Color(0xFF9333EA), Color(0xFFC026D3))
  } else {
    listOf(Color(0xFFC2410C), Color(0xFFEA580C))
  }
