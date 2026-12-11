/*
 * Metrolist Project (C) 2026
 * Adapted from Rhythm AmbientBackdrop & BeatSyncFluidBackground with API 24+ BlurCompat fallbacks (GPL-3.0)
 */

package com.metrolist.android.ui.rhythm.player

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.LiquidBackground
import com.metrolist.shared.ui.components.lyrics.LyricsContrastScrim
import com.metrolist.shared.ui.utils.supportsNativeBlur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader as AndroidShader

private const val FLOW_AGSL = """
uniform shader curArt;
uniform shader prevArt;
uniform float2 curSize;
uniform float2 prevSize;
uniform float2 viewSize;
uniform float3 angles;
uniform float3 motion;
uniform float3 lobes;
uniform float morph;
uniform float dim;
uniform float2 tone;

float2 rotateAt(float2 p, float2 c, float a) {
    float co = cos(a), s = sin(a);
    p -= c;
    return float2(co * p.x + s * p.y, -s * p.x + co * p.y) + c;
}

float2 cropQuadUv(float2 uv, float q) {
    if (q < 0.5) return uv;
    return uv * 0.5 + (q < 1.5 ? float2(0.0, 0.0) : float2(0.5, 0.5));
}

half3 blendCovers(float2 uv, float q) {
    float2 cropped = cropQuadUv(uv, q);
    half3 a = curArt.eval(clamp(cropped * curSize, float2(0.5), curSize - 0.5)).rgb;
    if (morph >= 0.999) return a;
    half3 b = prevArt.eval(clamp(cropped * prevSize, float2(0.5), prevSize - 0.5)).rgb;
    return mix(b, a, half(morph));
}

half4 main(float2 fragCoord) {
    float side = max(viewSize.x, viewSize.y);
    float2 center = viewSize * 0.5;
    float2 warp = float2(
        sin(fragCoord.y * 0.012 + angles.x),
        cos(fragCoord.x * 0.012 + angles.y)
    ) * (side * 0.03 * lobes.z);
    float2 p = (fragCoord + warp - center) / side;
    p /= max(0.35, motion.z);
    float2 uvBase = clamp(p + 0.5, float2(0.0), float2(1.0));
    half3 base = blendCovers(uvBase, 0.0);

    float2 pr = rotateAt(fragCoord, center, angles.z);
    float2 pTop = (pr - center * float2(0.65, 0.6)) / (side * 0.65) + 0.5;
    float2 pBot = (pr - center * float2(1.35, 1.4)) / (side * 0.65) + 0.5;
    half3 top = blendCovers(clamp(pTop, 0.0, 1.0), 1.0);
    half3 bot = blendCovers(clamp(pBot, 0.0, 1.0), 2.0);
    half3 col = mix(base, top, half(0.45));
    col = mix(col, bot, half(0.45));

    half lum = dot(col, half3(0.299, 0.587, 0.114));
    col = clamp(mix(half3(lum), col, half(tone.y)), half(0.0), half(1.0));
    col = clamp(col * half(tone.x * dim), half(0.0), half(1.0));
    return half4(col, half(1.0));
}
"""

/**
 * Full-player backdrop layer coordinating Rhythm's Ambient Blur (with API 24–30 CPU/SkSL fallback),
 * API 33+ AGSL Fluid shader mesh, Gradient/Animated Gradient washes, Solid theme surface, and canvas/video contrast scrims.
 */
@Composable
fun RhythmPlayerBackdrop(
    artworkUrl: String?,
    accentColor: Color?,
    gradientColors: List<Color>,
    baseColor: Color,
    isPlaying: Boolean,
    isVisible: Boolean,
    isActive: Boolean,
    isLyricsVisible: Boolean,
    isVideoSurfaceVisible: Boolean,
    isHorizontalLayout: Boolean,
    modifier: Modifier = Modifier,
    canvasOverlay: (@Composable BoxScope.() -> Unit)? = null,
) {
    val settings = Settings.shared
    val backgroundStyle = settings.playerBackgroundStyle
    val agslRequested = settings.rhythmAgslFluidBackdropEnabled || backgroundStyle == PlayerBackgroundStyle.LIQUID
    val ambientRequested = settings.rhythmAmbientBackdropEnabled || backgroundStyle == PlayerBackgroundStyle.BLURRED_ARTWORK
    val gradientRequested =
        backgroundStyle == PlayerBackgroundStyle.GRADIENT ||
            backgroundStyle == PlayerBackgroundStyle.ANIMATED_GRADIENT
    val useAnimatedGradient = backgroundStyle == PlayerBackgroundStyle.ANIMATED_GRADIENT
    val intensity = settings.rhythmAmbientBackdropIntensity.coerceIn(0f, 1f)
    val infiniteMotion = settings.rhythmAmbientInfiniteZoom && isPlaying && isActive
    val isLightSurface = baseColor.luminance() >= 0.5f
    val blurAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "rhythmBackdropAlpha",
    )

    val context = LocalContext.current
    val canLoadAgslBitmap = agslRequested && artworkUrl != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val agslCoverBitmap =
        if (canLoadAgslBitmap && isVisible) {
            produceState<Bitmap?>(null, artworkUrl) {
                value =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val request =
                                ImageRequest
                                    .Builder(context)
                                    .data(artworkUrl)
                                    .size(96, 96)
                                    .allowHardware(false)
                                    .build()
                            val result = context.imageLoader.execute(request) as? SuccessResult
                            result?.image?.toBitmap()
                        }.getOrNull()
                    }
            }.value
        } else {
            null
        }

    Box(modifier = modifier.fillMaxSize().background(baseColor)) {
        if (isVisible) {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && agslRequested && agslCoverBitmap != null -> {
                    RhythmAgslFluidBackdrop(
                        coverBitmap = agslCoverBitmap,
                        isPlaying = isPlaying,
                        isVisible = isActive,
                        dimAlpha = if (isLightSurface) 0.84f else 0.72f,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = blurAlpha },
                    )
                }

                agslRequested && artworkUrl != null -> {
                    LiquidBackground(
                        artworkUrl = artworkUrl,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = blurAlpha },
                        animate = infiniteMotion,
                    )
                }

                ambientRequested && artworkUrl != null -> {
                    RhythmAmbientBackdrop(
                        artworkUrl = artworkUrl,
                        accentColor = accentColor,
                        gradientColors = gradientColors,
                        intensity = intensity,
                        baseColor = baseColor,
                        blurAlpha = blurAlpha,
                        animateMotion = infiniteMotion,
                        clearArtworkVisible = !isLyricsVisible && !isVideoSurfaceVisible && canvasOverlay == null,
                        isHorizontalLayout = isHorizontalLayout,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                gradientRequested -> {
                    RhythmGradientBackdrop(
                        gradientColors = gradientColors,
                        baseColor = baseColor,
                        animate = useAnimatedGradient && infiniteMotion,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (canvasOverlay != null && !isLyricsVisible && !isVideoSurfaceVisible) {
                Box(modifier = Modifier.fillMaxSize()) {
                    canvasOverlay()
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.55f),
                                        0.28f to Color.Black.copy(alpha = 0.18f),
                                        0.6f to Color.Black.copy(alpha = 0.28f),
                                        1f to Color.Black.copy(alpha = 0.78f),
                                    ),
                                ),
                    )
                }
            }

            if (isLyricsVisible) {
                val contrastColors =
                    gradientColors.ifEmpty {
                        listOf(baseColor)
                    }
                LyricsContrastScrim(
                    backgroundColors = contrastColors,
                    artworkUrl = artworkUrl.takeIf { ambientRequested || agslRequested },
                    artworkScrimAlpha = 0.34f,
                    artworkWhiteAlpha = 0.12f,
                    isLiquid = agslRequested,
                    visible = true,
                    foregroundColor = if (isLightSurface && !ambientRequested && !agslRequested) Color.Black else Color.White,
                )
            }

            if (!isLightSurface || canvasOverlay != null || (isVideoSurfaceVisible && isLyricsVisible)) {
                val statusBarTop =
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
                        .asPaddingValues()
                        .calculateTopPadding()
                if (statusBarTop > 0.dp) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(statusBarTop + 20.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.42f),
                                        0.62f to Color.Black.copy(alpha = 0.20f),
                                        1.0f to Color.Transparent,
                                    ),
                                ),
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmAmbientBackdrop(
    artworkUrl: String?,
    accentColor: Color?,
    gradientColors: List<Color>,
    intensity: Float,
    baseColor: Color,
    blurAlpha: Float,
    animateMotion: Boolean,
    clearArtworkVisible: Boolean,
    isHorizontalLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val legacyBlurRadiusPx = with(density) { 120.dp.toPx() }
    val clampedIntensity = intensity.coerceIn(0f, 1f)
    val clampedBlurAlpha = blurAlpha.coerceIn(0f, 1f)
    val isLightSurface = baseColor.luminance() >= 0.5f
    val gc = if (isLightSurface) Color.White else Color.Black

    var phase = 0f
    var zoomScale = 1.0f
    if (animateMotion && clampedBlurAlpha > 0.002f) {
        val infiniteTransition = rememberInfiniteTransition(label = "rhythmAmbientDrift")
        val animatedPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 16_000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "rhythmAmbientPhase",
        )
        val animatedZoom by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.07f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 9_000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "rhythmAmbientZoom",
        )
        phase = animatedPhase
        zoomScale = animatedZoom
    }

    val clearMaskAlpha by animateFloatAsState(
        targetValue = if (clearArtworkVisible) 0.42f * clampedIntensity else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "rhythmClearMaskAlpha",
    )

    Box(modifier = modifier.background(baseColor)) {
        if (artworkUrl != null && clampedBlurAlpha > 0.002f) {
            if (supportsNativeBlur()) {
                val driftX = cos(phase.toDouble()).toFloat()
                val driftY = sin(phase.toDouble()).toFloat()
                val blurStrength = if (isLightSurface) 0.45f else 1f
                val request =
                    remember(artworkUrl, context) {
                        ImageRequest
                            .Builder(context)
                            .data(artworkUrl)
                            .size(96, 96)
                            .build()
                    }
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = clampedIntensity * clampedBlurAlpha * blurStrength }
                            .blur(80.dp),
                ) {
                    AsyncImage(
                        model = request,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.48f * zoomScale
                                    scaleY = 1.48f * zoomScale
                                    translationX = (-size.width * 0.14f) + (driftX * size.width * 0.08f)
                                    translationY = (-size.height * 0.16f) + (driftY * size.height * 0.08f)
                                    rotationZ = -8f + (driftY * 6f)
                                },
                    )
                    AsyncImage(
                        model = request,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = -1.62f * zoomScale
                                    scaleY = 1.62f * zoomScale
                                    translationX = (size.width * 0.18f) - (driftX * size.width * 0.10f)
                                    translationY = (size.height * 0.20f) - (driftY * size.height * 0.10f)
                                    rotationZ = 164f - (driftY * 7f)
                                    alpha = 0.72f
                                },
                    )
                }
            } else {
                // API 24-30 fallback via Metrolist's ArtworkTextureBlur / LegacyArtworkBackground.
                BlurredArtworkBackground(
                    url = artworkUrl,
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = clampedIntensity * clampedBlurAlpha },
                    blurRadiusPx = legacyBlurRadiusPx,
                    pendingScrimAlpha = if (isLightSurface) 0.25f else 0.48f,
                    crossfade = true,
                )
            }

            if (clearMaskAlpha > 0.01f) {
                AnimatedContent(
                    targetState = artworkUrl,
                    transitionSpec = { fadeIn(tween(700)).togetherWith(fadeOut(tween(500))) },
                    label = "rhythmClearMaskArtwork",
                ) { url ->
                    val halfModifier =
                        if (isHorizontalLayout) {
                            Modifier.fillMaxWidth(0.5f).fillMaxHeight()
                        } else {
                            Modifier.fillMaxWidth().fillMaxHeight(0.56f)
                        }
                    Box(
                        modifier =
                            halfModifier
                                .alpha(clearMaskAlpha)
                                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                .drawWithContent {
                                    drawContent()
                                    val maskBrush =
                                        if (isHorizontalLayout) {
                                            Brush.horizontalGradient(
                                                0.00f to gc,
                                                0.55f to gc,
                                                0.75f to gc.copy(alpha = 0.5f),
                                                1.00f to Color.Transparent,
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                0.00f to gc,
                                                0.62f to gc,
                                                0.84f to gc.copy(alpha = 0.4f),
                                                1.00f to Color.Transparent,
                                            )
                                        }
                                    drawRect(brush = maskBrush, blendMode = BlendMode.DstIn)
                                },
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        val resolvedAccent = accentColor ?: gradientColors.firstOrNull()
        if (resolvedAccent != null) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        resolvedAccent.copy(alpha = (if (isLightSurface) 0.26f else 0.44f) * clampedIntensity),
                                        resolvedAccent.copy(alpha = (if (isLightSurface) 0.12f else 0.20f) * clampedIntensity),
                                        Color.Transparent,
                                    ),
                            ),
                        ),
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                if (isLightSurface) {
                                    listOf(
                                        baseColor.copy(alpha = 0.70f),
                                        baseColor.copy(alpha = 0.56f),
                                        baseColor.copy(alpha = 0.86f),
                                    )
                                } else {
                                    listOf(
                                        baseColor.copy(alpha = 0.42f),
                                        baseColor.copy(alpha = 0.28f),
                                        baseColor.copy(alpha = 0.72f),
                                    )
                                },
                        ),
                    ),
        )
    }
}

@Composable
private fun RhythmGradientBackdrop(
    gradientColors: List<Color>,
    baseColor: Color,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.colorScheme
    val resolvedColors =
        remember(gradientColors, palette, baseColor) {
            if (gradientColors.size >= 2) {
                gradientColors
            } else {
                listOf(palette.primaryContainer, palette.tertiaryContainer, baseColor)
            }
        }
    val shift =
        if (animate) {
            val transition = rememberInfiniteTransition(label = "rhythmGradientShift")
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(durationMillis = 8_000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                label = "rhythmGradientFraction",
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }

    Box(
        modifier =
            modifier
                .drawBehind {
                    val t = shift.value
                    val top = lerp(resolvedColors.first(), resolvedColors.last(), t * 0.35f)
                    val middle = lerp(resolvedColors[resolvedColors.size / 2], resolvedColors.first(), t * 0.25f)
                    val bottom = lerp(resolvedColors.last(), baseColor, 0.45f)
                    drawRect(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to top,
                                    0.5f to middle,
                                    1.0f to bottom,
                                ),
                        ),
                    )
                }.background(Color.Black.copy(alpha = 0.18f)),
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun RhythmAgslFluidBackdrop(
    coverBitmap: Bitmap,
    isPlaying: Boolean,
    isVisible: Boolean,
    dimAlpha: Float,
    modifier: Modifier = Modifier,
) {
    if (coverBitmap.isRecycled) {
        Box(modifier = modifier.fillMaxSize())
        return
    }
    val shader = remember { runCatching { RuntimeShader(FLOW_AGSL) }.getOrNull() }
    if (shader == null) {
        Box(modifier = modifier.fillMaxSize())
        return
    }
    val paint = remember(shader) { Paint().apply { this.shader = shader } }
    var previousBitmap by remember { mutableStateOf(coverBitmap) }
    var morph by remember { mutableFloatStateOf(1f) }
    var phaseTime by remember { mutableDoubleStateOf(0.0) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }
    val shouldMove = isPlaying && isVisible
    val motionFactorAnim = remember { Animatable(0f) }

    LaunchedEffect(shouldMove) {
        motionFactorAnim.animateTo(
            targetValue = if (shouldMove) 1f else 0f,
            animationSpec =
                tween(
                    durationMillis = if (shouldMove) 900 else 950,
                    easing = FastOutSlowInEasing,
                ),
        )
    }

    LaunchedEffect(coverBitmap) {
        if (coverBitmap !== previousBitmap) {
            if (previousBitmap.isRecycled) {
                previousBitmap = coverBitmap
                morph = 1f
                return@LaunchedEffect
            }
            morph = 0f
            val startNanos = System.nanoTime()
            while (morph < 1f) {
                withFrameNanos { now ->
                    morph = ((now - startNanos).toFloat() / 900_000_000f).coerceIn(0f, 1f)
                }
            }
            previousBitmap = coverBitmap
        }
    }

    LaunchedEffect(shouldMove) {
        lastFrameNanos = 0L
        while (shouldMove || motionFactorAnim.value > 0.002f) {
            withFrameNanos { now ->
                val prev = lastFrameNanos
                lastFrameNanos = now
                if (prev > 0L) {
                    val dt = ((now - prev) / 1_000_000_000.0).coerceIn(0.0, 0.05)
                    phaseTime += dt * motionFactorAnim.value * 1.15
                }
            }
        }
    }

    val safePrevBitmap = if (previousBitmap.isRecycled) coverBitmap else previousBitmap
    val curBitmapShader = remember(coverBitmap) { BitmapShader(coverBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
    val prevBitmapShader = remember(safePrevBitmap) { BitmapShader(safePrevBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
    val blurEffect: RenderEffect =
        remember {
            AndroidRenderEffect.createBlurEffect(24f, 24f, AndroidShader.TileMode.CLAMP).asComposeRenderEffect()
        }

    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { renderEffect = blurEffect },
    ) {
        if (coverBitmap.isRecycled || safePrevBitmap.isRecycled) return@Canvas
        val curW = coverBitmap.width.coerceAtLeast(2).toFloat()
        val curH = coverBitmap.height.coerceAtLeast(2).toFloat()
        val prevW = safePrevBitmap.width.coerceAtLeast(2).toFloat()
        val prevH = safePrevBitmap.height.coerceAtLeast(2).toFloat()

        shader.setInputShader("curArt", curBitmapShader)
        shader.setInputShader("prevArt", prevBitmapShader)
        shader.setFloatUniform("curSize", curW, curH)
        shader.setFloatUniform("prevSize", prevW, prevH)
        shader.setFloatUniform("viewSize", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))

        val a1 = (phaseTime * 0.42) % (2.0 * PI)
        val a2 = (phaseTime * 0.25) % (2.0 * PI)
        val a3 = (-phaseTime * 0.20) % (2.0 * PI)
        val activeEnvelope = motionFactorAnim.value * 0.45f
        shader.setFloatUniform("angles", a1.toFloat(), a2.toFloat(), a3.toFloat())
        shader.setFloatUniform(
            "motion",
            cos(a1).toFloat() * activeEnvelope,
            sin(a2).toFloat() * activeEnvelope,
            1.0f + activeEnvelope * 0.10f,
        )
        shader.setFloatUniform("lobes", 0.5f, 0.5f, 0.40f + activeEnvelope * 0.4f)
        shader.setFloatUniform("morph", morph)
        shader.setFloatUniform("dim", dimAlpha)
        shader.setFloatUniform("tone", 1.06f, 1.48f)

        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint)
        }
    }
}
