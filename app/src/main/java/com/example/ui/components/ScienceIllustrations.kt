package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun AnimatedAtomLogo(
    modifier: Modifier = Modifier,
    tint: Color = SkyPrimary,
    animateRotation: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "atom_spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing)
        ),
        label = "atom_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val rx = w * 0.42f
        val ry = h * 0.18f
        val strokeW = (w * 0.065f).coerceAtLeast(2.2f)

        val currentRot = if (animateRotation) angle else 0f

        rotate(degrees = currentRot, pivot = Offset(cx, cy)) {
            listOf(30f, -30f, 90f).forEach { tilt ->
                rotate(degrees = tilt, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = tint,
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = strokeW)
                    )
                }
            }
        }
        drawCircle(
            color = tint,
            radius = w * 0.105f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun GoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.19f
        val pad = stroke / 2f
        val arcSize = Size(w - stroke, h - stroke)
        val topLeft = Offset(pad, pad)

        // Blue arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Red arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Horizontal bar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w * 0.92f, h * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun JwstGravitationalLensingCanvas(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "jwst_twinkle")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.48f

            // Deep Space Gradient
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF0C4A6E)),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )

            // Nebula Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x7038BDF8), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = h * 0.68f
                ),
                center = Offset(cx, cy),
                radius = h * 0.68f
            )

            // Gravitational Lensing Einstein Arcs
            val topArc = Path().apply {
                moveTo(w * 0.34f, h * 0.28f)
                quadraticTo(w * 0.5f, h * 0.11f, w * 0.66f, h * 0.30f)
            }
            drawPath(
                path = topArc,
                color = Color(0xD9FDE68A),
                style = Stroke(width = 3.6f, cap = StrokeCap.Round)
            )

            val bottomArc = Path().apply {
                moveTo(w * 0.32f, h * 0.68f)
                quadraticTo(w * 0.5f, h * 0.88f, w * 0.68f, h * 0.66f)
            }
            drawPath(
                path = bottomArc,
                color = Color(0xCC7DD3FC),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )

            // Central JWST 6-point Diffraction Spike Star
            val spikeLen = h * 0.18f * pulse
            listOf(0f, 60f, 120f).forEach { deg ->
                rotate(deg, pivot = Offset(cx, cy)) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.9f),
                        start = Offset(cx - spikeLen, cy),
                        end = Offset(cx + spikeLen, cy),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
            }
            drawCircle(color = Color.White, radius = 9f * pulse, center = Offset(cx, cy))

            // Distant Galaxies & Stars
            val stars = listOf(
                Triple(0.16f, 0.24f, 3.2f) to Color.White,
                Triple(0.84f, 0.27f, 3.8f) to Color(0xFFFDE68A),
                Triple(0.22f, 0.72f, 2.8f) to Color(0xFFBAE6FD),
                Triple(0.79f, 0.74f, 3.0f) to Color.White,
                Triple(0.42f, 0.18f, 2.2f) to Color(0xFFFCA5A5),
                Triple(0.61f, 0.78f, 2.5f) to Color(0xFFFDE68A)
            )
            stars.forEach { (pos, col) ->
                drawCircle(
                    color = col.copy(alpha = pulse),
                    radius = pos.third,
                    center = Offset(w * pos.first, h * pos.second)
                )
            }
        }

        Surface(
            color = Color(0x660F172A),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = "JWST SMACS 0723 • Gravitational Lensing",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE0F2FE),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun SkeletonPostCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing)
        ),
        label = "shimmer_x"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFF1F5F9)),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 120f)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(shimmerBrush))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.width(128.dp).height(12.dp).clip(CircleShape).background(shimmerBrush))
                Box(modifier = Modifier.width(84.dp).height(10.dp).clip(CircleShape).background(shimmerBrush))
            }
        }
        Box(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp).clip(CircleShape).background(shimmerBrush))
        Box(modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)).background(shimmerBrush))
    }
}

@Composable
fun HeartBurstOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1.25f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "heart_burst_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(220),
        label = "heart_burst_alpha"
    )

    if (alpha > 0.01f) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = RoseHeart,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        alpha = alpha
                    )
            )
        }
    }
}

@Composable
fun WaveformBars(
    isPlaying: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier,
    barHeightMax: Dp = 18.dp
) {
    val heights = listOf(0.4f, 0.75f, 0.55f, 0.95f, 0.65f, 0.85f, 0.45f, 0.7f, 0.9f, 0.5f, 0.6f, 0.4f)
    val infiniteTransition = rememberInfiniteTransition(label = "wave")

    Row(
        modifier = modifier.height(barHeightMax),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEachIndexed { idx, baseFraction ->
            val animatedFactor by infiniteTransition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 480 + (idx % 4) * 90,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$idx"
            )
            val fraction = if (isPlaying) (baseFraction * animatedFactor).coerceIn(0.25f, 1f) else baseFraction
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(fraction)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun CreatorAvatarBadge(
    name: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isOnline: Boolean = false,
    hairColor: Color = Color(0xFF1E293B)
) {
    Box(modifier = modifier.size(size)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        ) {
            val w = this.size.width
            val h = this.size.height

            // Soft pastel studio backdrop
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.22f),
                        accentColor.copy(alpha = 0.08f)
                    )
                )
            )

            // Illustrated shoulders
            drawCircle(
                color = accentColor,
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.96f)
            )

            // Hair back silhouette
            drawCircle(
                color = hairColor,
                radius = w * 0.23f,
                center = Offset(w * 0.5f, h * 0.37f)
            )

            // Face oval
            drawCircle(
                color = Color(0xFFFDE2C8),
                radius = w * 0.19f,
                center = Offset(w * 0.5f, h * 0.41f)
            )

            // Subtle hair fringe
            drawArc(
                color = hairColor,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(w * 0.30f, h * 0.20f),
                size = Size(w * 0.40f, h * 0.24f)
            )
        }

        // Crisp subtle ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, accentColor.copy(alpha = 0.35f), CircleShape)
        )

        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.26f).coerceAtLeast(10.dp))
                    .clip(CircleShape)
                    .background(SurfaceWhite)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(EmeraldAccent)
            )
        }
    }
}

