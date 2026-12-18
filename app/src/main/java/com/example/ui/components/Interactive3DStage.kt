package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.Model3DConfig
import com.example.model.Model3DPreset
import com.example.model.Vec3
import kotlinx.coroutines.launch
import kotlin.math.*

enum class CameraFocusCommand {
    FACE_TOP, CENTER, FULL_FIT
}

class Interactive3DCameraController {
    var yaw by mutableFloatStateOf(0.45f)
    var pitch by mutableFloatStateOf(0.28f)
    var zoom by mutableFloatStateOf(1.0f)
    var panX by mutableFloatStateOf(0f)
    var panY by mutableFloatStateOf(0f)
    var focusYOffset by mutableFloatStateOf(0f)

    internal val animYaw = Animatable(0.45f)
    internal val animPitch = Animatable(0.28f)
    internal val animZoom = Animatable(1.0f)
    internal val animPanX = Animatable(0f)
    internal val animPanY = Animatable(0f)
    internal val animFocusY = Animatable(0f)

    var lastTapReticle by mutableStateOf<Offset?>(null)
}

private sealed interface Drawable3D {
    val depth: Float
}

private data class Sphere3D(
    val sx: Float,
    val sy: Float,
    override val depth: Float,
    val radius: Float,
    val color: Color,
    val emissive: Boolean = false,
    val ringRadius: Float = 0f
) : Drawable3D

private data class Segment3D(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    override val depth: Float,
    val strokeWidth: Float,
    val color: Color
) : Drawable3D

private data class TriangleFace3D(
    val x1: Float, val y1: Float,
    val x2: Float, val y2: Float,
    val x3: Float, val y3: Float,
    override val depth: Float,
    val color: Color
) : Drawable3D

@Composable
fun Interactive3DStage(
    modelConfig: Model3DConfig,
    modifier: Modifier = Modifier,
    autoRotate: Boolean = true,
    wireframe: Boolean = false,
    clayMode: Boolean = false,
    panMode: Boolean = false,
    tapFocusMode: Boolean = false,
    showStudioGrid: Boolean = true,
    controller: Interactive3DCameraController = remember { Interactive3DCameraController() },
    onPointFocused: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var simTime by remember { mutableFloatStateOf(0f) }

    // Continuous 60fps simulation clock
    LaunchedEffect(autoRotate) {
        var lastNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                simTime += dt
                if (autoRotate) {
                    controller.yaw += dt * 0.55f
                }
            }
        }
    }

    // Store last projected spheres for tap-to-focus raycasting
    val projectedSpheres = remember { mutableListOf<Sphere3D>() }

    fun animateCameraTo(
        targetYaw: Float? = null,
        targetPitch: Float? = null,
        targetZoom: Float,
        targetPanX: Float = 0f,
        targetPanY: Float = 0f,
        targetFocusY: Float = 0f
    ) {
        scope.launch {
            launch {
                if (targetYaw != null) {
                    controller.animYaw.snapTo(controller.yaw)
                    controller.animYaw.animateTo(targetYaw, spring(stiffness = Spring.StiffnessMediumLow)) {
                        controller.yaw = value
                    }
                }
            }
            launch {
                if (targetPitch != null) {
                    controller.animPitch.snapTo(controller.pitch)
                    controller.animPitch.animateTo(targetPitch, spring(stiffness = Spring.StiffnessMediumLow)) {
                        controller.pitch = value
                    }
                }
            }
            launch {
                controller.animZoom.snapTo(controller.zoom)
                controller.animZoom.animateTo(targetZoom, spring(stiffness = Spring.StiffnessMediumLow)) {
                    controller.zoom = value
                }
            }
            launch {
                controller.animPanX.snapTo(controller.panX)
                controller.animPanX.animateTo(targetPanX, spring(stiffness = Spring.StiffnessMediumLow)) {
                    controller.panX = value
                }
            }
            launch {
                controller.animPanY.snapTo(controller.panY)
                controller.animPanY.animateTo(targetPanY, spring(stiffness = Spring.StiffnessMediumLow)) {
                    controller.panY = value
                }
            }
            launch {
                controller.animFocusY.snapTo(controller.focusYOffset)
                controller.animFocusY.animateTo(targetFocusY, spring(stiffness = Spring.StiffnessMediumLow)) {
                    controller.focusYOffset = value
                }
            }
        }
    }

    val stageBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFF8FAFC), Color(0xFFEEF4FA))
    )

    Box(
        modifier = modifier
            .background(stageBrush)
            .pointerInput(panMode) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    if (panMode) {
                        controller.panX = (controller.panX + pan.x).coerceIn(-320f, 320f)
                        controller.panY = (controller.panY + pan.y).coerceIn(-320f, 320f)
                    } else {
                        controller.yaw += pan.x * 0.011f
                        controller.pitch = (controller.pitch + pan.y * 0.011f).coerceIn(-1.35f, 1.35f)
                    }
                    if (gestureZoom != 1f) {
                        controller.zoom = (controller.zoom * gestureZoom).coerceIn(0.55f, 3.2f)
                    }
                }
            }
            .pointerInput(tapFocusMode) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        val nearest = projectedSpheres.minByOrNull { s ->
                            hypot(s.sx - tapOffset.x, s.sy - tapOffset.y)
                        }
                        if (nearest != null) {
                            controller.lastTapReticle = Offset(nearest.sx, nearest.sy)
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = (cx - nearest.sx) * 0.55f
                            val dy = (cy - nearest.sy) * 0.55f
                            animateCameraTo(
                                targetZoom = (controller.zoom * 1.45f).coerceIn(1.2f, 2.5f),
                                targetPanX = (controller.panX + dx).coerceIn(-240f, 240f),
                                targetPanY = (controller.panY + dy).coerceIn(-240f, 240f),
                                targetFocusY = controller.focusYOffset
                            )
                            onPointFocused("Focused directly on tapped node!")
                        }
                    },
                    onTap = { tapOffset ->
                        if (tapFocusMode) {
                            val nearest = projectedSpheres.minByOrNull { s ->
                                hypot(s.sx - tapOffset.x, s.sy - tapOffset.y)
                            }
                            if (nearest != null) {
                                controller.lastTapReticle = Offset(nearest.sx, nearest.sy)
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                animateCameraTo(
                                    targetZoom = (controller.zoom * 1.4f).coerceIn(1.25f, 2.4f),
                                    targetPanX = (controller.panX + (cx - nearest.sx) * 0.55f).coerceIn(-240f, 240f),
                                    targetPanY = (controller.panY + (cy - nearest.sy) * 0.55f).coerceIn(-240f, 240f),
                                    targetFocusY = controller.focusYOffset
                                )
                                onPointFocused("Focused on tapped 3D spot!")
                            }
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f + controller.panX
            val cy = h / 2f + controller.panY
            val baseScale = min(w, h) * 0.25f * controller.zoom
            val fov = 5.4f

            val cosY = cos(controller.yaw)
            val sinY = sin(controller.yaw)
            val cosP = cos(controller.pitch)
            val sinP = sin(controller.pitch)

            fun project(p: Vec3): Triple<Float, Float, Float> {
                val py = p.y - controller.focusYOffset
                // Rotate around Y
                val x1 = p.x * cosY + p.z * sinY
                val z1 = -p.x * sinY + p.z * cosY
                // Rotate around X (pitch)
                val y2 = py * cosP - z1 * sinP
                val z2 = py * sinP + z1 * cosP
                val dist = (fov + z2).coerceAtLeast(1.1f)
                val persp = fov / dist
                return Triple(
                    cx + x1 * baseScale * persp,
                    cy - y2 * baseScale * persp,
                    z2
                )
            }

            fun sphereSize(r: Float, zDepth: Float): Float {
                val persp = fov / (fov + zDepth).coerceAtLeast(1.1f)
                return (r * baseScale * persp).coerceAtLeast(2f)
            }

            // Subtle studio radial spotlight behind model
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55BAE6FD), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = min(w, h) * 0.55f
                ),
                center = Offset(cx, cy),
                radius = min(w, h) * 0.55f
            )

            // Studio Perspective Floor Grid
            if (showStudioGrid) {
                val gridY = -1.65f
                val gridColor = Color(0x3364748B)
                for (i in -3..3) {
                    val g = i * 0.55f
                    val (ax1, ay1, _) = project(Vec3(g, gridY, -1.65f))
                    val (ax2, ay2, _) = project(Vec3(g, gridY, 1.65f))
                    drawLine(gridColor, Offset(ax1, ay1), Offset(ax2, ay2), strokeWidth = 1.2f)

                    val (bx1, by1, _) = project(Vec3(-1.65f, gridY, g))
                    val (bx2, by2, _) = project(Vec3(1.65f, gridY, g))
                    drawLine(gridColor, Offset(bx1, by1), Offset(bx2, by2), strokeWidth = 1.2f)
                }
            }

            val drawQueue = mutableListOf<Drawable3D>()
            projectedSpheres.clear()

            fun addSphere(pos: Vec3, radius: Float, baseColor: Color, emissive: Boolean = false, ringRadius: Float = 0f) {
                val (sx, sy, z) = project(pos)
                val finalColor = if (clayMode) Color(0xFFCBD5E1) else baseColor
                val s = Sphere3D(sx, sy, z, sphereSize(radius, z), finalColor, emissive && !clayMode, if (ringRadius > 0f) sphereSize(ringRadius, z) else 0f)
                drawQueue.add(s)
                projectedSpheres.add(s)
            }

            fun addRing(radius: Float, tiltX: Float, tiltY: Float, color: Color, segments: Int = 34, stroke: Float = 2.4f) {
                val finalColor = if (clayMode) Color(0xFF94A3B8) else color
                val cTX = cos(tiltX)
                val sTX = sin(tiltX)
                val cTY = cos(tiltY)
                val sTY = sin(tiltY)
                fun transformRingPoint(angle: Float): Vec3 {
                    val lx = cos(angle) * radius
                    val lz = sin(angle) * radius
                    // Rotate X
                    val ry = -lz * sTX
                    val rz = lz * cTX
                    // Rotate Y
                    val fx = lx * cTY + rz * sTY
                    val fz = -lx * sTY + rz * cTY
                    return Vec3(fx, ry, fz)
                }
                for (i in 0 until segments) {
                    val a1 = (i.toFloat() / segments) * (2f * PI.toFloat())
                    val a2 = ((i + 1).toFloat() / segments) * (2f * PI.toFloat())
                    val p1 = transformRingPoint(a1)
                    val p2 = transformRingPoint(a2)
                    val (x1, y1, z1) = project(p1)
                    val (x2, y2, z2) = project(p2)
                    drawQueue.add(Segment3D(x1, y1, x2, y2, (z1 + z2) / 2f, stroke, finalColor))
                }
            }

            fun addBond(p1: Vec3, p2: Vec3, color: Color, stroke: Float = 6f) {
                val (x1, y1, z1) = project(p1)
                val (x2, y2, z2) = project(p2)
                drawQueue.add(
                    Segment3D(
                        x1, y1, x2, y2,
                        (z1 + z2) / 2f,
                        stroke * controller.zoom.coerceIn(0.7f, 1.8f),
                        if (clayMode) Color(0xFF94A3B8) else color
                    )
                )
            }

            when (modelConfig.preset) {
                Model3DPreset.ATOM -> {
                    val nucleons = listOf(
                        Vec3(0.16f, 0.12f, 0.1f), Vec3(-0.16f, -0.1f, 0.12f),
                        Vec3(0.12f, -0.16f, -0.1f), Vec3(-0.14f, 0.14f, -0.12f),
                        Vec3(0f, 0.22f, -0.05f), Vec3(0f, -0.22f, 0.06f),
                        Vec3(0.22f, 0f, -0.08f), Vec3(-0.22f, 0f, 0.08f),
                        Vec3(0.06f, 0.05f, 0.22f), Vec3(-0.06f, -0.05f, -0.22f),
                        Vec3(0.1f, -0.08f, 0.18f), Vec3(-0.1f, 0.08f, -0.18f)
                    )
                    nucleons.forEachIndexed { idx, pos ->
                        addSphere(
                            pos = pos,
                            radius = 0.20f,
                            baseColor = if (idx % 2 == 0) Color(0xFFEF4444) else Color(0xFF64748B)
                        )
                    }
                    // K-Shell (2 electrons)
                    addRing(1.0f, 0.38f, 0.22f, Color(0x660284C7), segments = 32, stroke = 2.6f)
                    for (i in 0 until 2) {
                        val angle = simTime * 1.8f + i * PI.toFloat()
                        val lx = cos(angle) * 1.0f
                        val lz = sin(angle) * 1.0f
                        val ry = -lz * sin(0.38f)
                        val rz = lz * cos(0.38f)
                        val fx = lx * cos(0.22f) + rz * sin(0.22f)
                        val fz = -lx * sin(0.22f) + rz * cos(0.22f)
                        addSphere(Vec3(fx, ry, fz), 0.11f, Color(0xFF0284C7), emissive = true)
                    }
                    // L-Shell (4 electrons)
                    addRing(1.52f, -0.55f, 0.42f, Color(0x550284C7), segments = 38, stroke = 2.4f)
                    for (i in 0 until 4) {
                        val angle = simTime * 1.15f + i * (PI.toFloat() / 2f)
                        val lx = cos(angle) * 1.52f
                        val lz = sin(angle) * 1.52f
                        val ry = -lz * sin(-0.55f)
                        val rz = lz * cos(-0.55f)
                        val fx = lx * cos(0.42f) + rz * sin(0.42f)
                        val fz = -lx * sin(0.42f) + rz * cos(0.42f)
                        addSphere(Vec3(fx, ry, fz), 0.11f, Color(0xFF0EA5E9), emissive = true)
                    }
                }

                Model3DPreset.DNA -> {
                    val rungColors = listOf(
                        Color(0xFF10B981), Color(0xFFF59E0B),
                        Color(0xFFEC4899), Color(0xFF0EA5E9)
                    )
                    val steps = 15
                    var prev1: Vec3? = null
                    var prev2: Vec3? = null
                    for (i in 0 until steps) {
                        val t = (i.toFloat() / (steps - 1)) * (PI.toFloat() * 2.5f) + simTime * 0.35f
                        val y = (i - (steps - 1) / 2f) * 0.21f
                        val r = 0.72f
                        val p1 = Vec3(cos(t) * r, y, sin(t) * r)
                        val p2 = Vec3(cos(t + PI.toFloat()) * r, y, sin(t + PI.toFloat()) * r)
                        addBond(p1, p2, rungColors[i % rungColors.size], stroke = 5.5f)
                        if (prev1 != null && prev2 != null) {
                            addBond(prev1, p1, Color(0xFF0284C7), stroke = 4.5f)
                            addBond(prev2, p2, Color(0xFF6366F1), stroke = 4.5f)
                        }
                        addSphere(p1, 0.11f, Color(0xFF0284C7))
                        addSphere(p2, 0.11f, Color(0xFF6366F1))
                        prev1 = p1
                        prev2 = p2
                    }
                }

                Model3DPreset.H2O -> {
                    val halfAngle = (52.25f * PI / 180.0).toFloat()
                    val dist = 1.15f
                    val oPos = Vec3(0f, 0.22f, 0f)
                    val h1 = Vec3(sin(halfAngle) * dist, 0.22f - cos(halfAngle) * dist, 0f)
                    val h2 = Vec3(-sin(halfAngle) * dist, 0.22f - cos(halfAngle) * dist, 0f)
                    addBond(oPos, h1, Color(0xFF94A3B8), stroke = 11f)
                    addBond(oPos, h2, Color(0xFF94A3B8), stroke = 11f)
                    addSphere(oPos, 0.52f, Color(0xFFEF4444))
                    addSphere(h1, 0.30f, Color(0xFFE2E8F0))
                    addSphere(h2, 0.30f, Color(0xFFE2E8F0))
                }

                Model3DPreset.SOLAR -> {
                    addSphere(Vec3(0f, 0f, 0f), 0.44f, Color(0xFFF59E0B), emissive = true)
                    val planets = listOf(
                        Triple(0.88f, 0.13f, Color(0xFF0EA5E9)) to 1.45f,
                        Triple(1.26f, 0.11f, Color(0xFFEF4444)) to 0.95f,
                        Triple(1.72f, 0.20f, Color(0xFFD97706)) to 0.62f
                    )
                    planets.forEachIndexed { idx, (spec, speed) ->
                        val (r, size, col) = spec
                        addRing(r, 0f, 0f, Color(0x5594A3B8), segments = 40, stroke = 1.8f)
                        val angle = simTime * speed + idx * 2.1f
                        addSphere(
                            pos = Vec3(cos(angle) * r, 0f, sin(angle) * r),
                            radius = size,
                            baseColor = col,
                            ringRadius = if (idx == 2) size * 1.85f else 0f
                        )
                    }
                }

                Model3DPreset.NACL -> {
                    val spacing = 0.56f
                    for (x in -1..1) {
                        for (y in -1..1) {
                            for (z in -1..1) {
                                val isNa = (x + y + z) % 2 == 0
                                val pos = Vec3(x * spacing, y * spacing, z * spacing)
                                addSphere(
                                    pos = pos,
                                    radius = if (isNa) 0.15f else 0.21f,
                                    baseColor = if (isNa) Color(0xFF0284C7) else Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }

                Model3DPreset.BLENDER_STUDIO -> {
                    // Parametric (p=2, q=3) Torus Knot
                    val steps = 84
                    var prevPt: Vec3? = null
                    for (i in 0..steps) {
                        val u = (i.toFloat() / steps) * (2f * PI.toFloat())
                        val r = 0.72f + 0.30f * cos(3f * u)
                        val x = r * cos(2f * u)
                        val y = 0.38f * sin(3f * u)
                        val z = r * sin(2f * u)
                        val pt = Vec3(x, y, z)
                        if (prevPt != null) {
                            val hueShift = i.toFloat() / steps
                            val segColor = if (hueShift < 0.5f) Color(0xFF0284C7) else Color(0xFF6366F1)
                            addBond(prevPt, pt, segColor, stroke = 14f)
                        }
                        if (i % 3 == 0) {
                            addSphere(pt, 0.16f, if (i % 6 == 0) Color(0xFF0EA5E9) else Color(0xFF6366F1))
                        }
                        prevPt = pt
                    }
                    addRing(1.36f, PI.toFloat() / 3.2f, simTime * 0.25f, Color(0xFFF97316), segments = 46, stroke = 4.2f)
                }

                Model3DPreset.CUSTOM_MESH -> {
                    val mesh = modelConfig.customMesh
                    if (mesh != null && mesh.triangles.isNotEmpty()) {
                        val lightDir = Vec3(0.45f, 0.75f, 0.5f)
                        val step = max(1, mesh.triangles.size / 650)
                        for (i in mesh.triangles.indices step step) {
                            val tri = mesh.triangles[i]
                            val (x1, y1, z1) = project(tri.v1)
                            val (x2, y2, z2) = project(tri.v2)
                            val (x3, y3, z3) = project(tri.v3)
                            val ux = tri.v2.x - tri.v1.x
                            val uy = tri.v2.y - tri.v1.y
                            val uz = tri.v2.z - tri.v1.z
                            val vx = tri.v3.x - tri.v1.x
                            val vy = tri.v3.y - tri.v1.y
                            val vz = tri.v3.z - tri.v1.z
                            val nx = uy * vz - uz * vy
                            val ny = uz * vx - ux * vz
                            val nz = ux * vy - uy * vx
                            val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
                            val dot = ((nx / len) * lightDir.x + (ny / len) * lightDir.y + (nz / len) * lightDir.z).coerceIn(0.15f, 1f)
                            val base = if (clayMode) Color(0xFFCBD5E1) else Color(0xFF0284C7)
                            val shaded = Color(
                                red = (base.red * (0.45f + 0.55f * dot)).coerceIn(0f, 1f),
                                green = (base.green * (0.45f + 0.55f * dot)).coerceIn(0f, 1f),
                                blue = (base.blue * (0.45f + 0.55f * dot)).coerceIn(0f, 1f),
                                alpha = 1f
                            )
                            drawQueue.add(TriangleFace3D(x1, y1, x2, y2, x3, y3, (z1 + z2 + z3) / 3f, shaded))
                        }
                    } else {
                        addRing(1.1f, 0.4f, 0.2f, Color(0xFF0284C7), segments = 32, stroke = 4f)
                        addSphere(Vec3(0f, 0f, 0f), 0.45f, Color(0xFFF97316))
                    }
                }
            }

            // Depth-sort Painter's Algorithm (back to front)
            drawQueue.sortByDescending { it.depth }

            drawQueue.forEach { item ->
                when (item) {
                    is Segment3D -> {
                        drawLine(
                            color = if (wireframe) item.color.copy(alpha = 0.75f) else item.color,
                            start = Offset(item.x1, item.y1),
                            end = Offset(item.x2, item.y2),
                            strokeWidth = if (wireframe) (item.strokeWidth * 0.45f).coerceAtLeast(1.4f) else item.strokeWidth,
                            cap = StrokeCap.Round
                        )
                    }
                    is Sphere3D -> {
                        drawShadedSphere(item, wireframe)
                    }
                    is TriangleFace3D -> {
                        val path = Path().apply {
                            moveTo(item.x1, item.y1)
                            lineTo(item.x2, item.y2)
                            lineTo(item.x3, item.y3)
                            close()
                        }
                        if (wireframe) {
                            drawPath(path, color = Color(0xFF0284C7), style = Stroke(width = 1.4f))
                        } else {
                            drawPath(path, color = item.color)
                        }
                    }
                }
            }

            // Focus reticle pulse when user double-taps a 3D spot
            controller.lastTapReticle?.let { reticle ->
                drawCircle(
                    color = Color(0x880284C7),
                    radius = 22f,
                    center = reticle,
                    style = Stroke(width = 3f)
                )
            }
        }
    }
}

private fun DrawScope.drawShadedSphere(s: Sphere3D, wireframe: Boolean) {
    val center = Offset(s.sx, s.sy)
    if (wireframe) {
        drawCircle(
            color = s.color,
            radius = s.radius,
            center = center,
            style = Stroke(width = 1.8f)
        )
        drawOval(
            color = s.color.copy(alpha = 0.55f),
            topLeft = Offset(s.sx - s.radius, s.sy - s.radius * 0.4f),
            size = androidx.compose.ui.geometry.Size(s.radius * 2f, s.radius * 0.8f),
            style = Stroke(width = 1.2f)
        )
        return
    }

    if (s.emissive) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(s.color.copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = s.radius * 2.1f
            ),
            center = center,
            radius = s.radius * 2.1f
        )
    }

    if (s.ringRadius > 0f) {
        drawOval(
            color = Color(0xFFFDE68A),
            topLeft = Offset(s.sx - s.ringRadius, s.sy - s.ringRadius * 0.34f),
            size = androidx.compose.ui.geometry.Size(s.ringRadius * 2f, s.ringRadius * 0.68f),
            style = Stroke(width = (s.radius * 0.25f).coerceAtLeast(3f))
        )
    }

    val highlightOffset = Offset(s.sx - s.radius * 0.32f, s.sy - s.radius * 0.32f)
    val darkShade = Color(
        red = (s.color.red * 0.58f).coerceIn(0f, 1f),
        green = (s.color.green * 0.58f).coerceIn(0f, 1f),
        blue = (s.color.blue * 0.68f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val brightHighlight = Color(
        red = (s.color.red + (1f - s.color.red) * 0.68f).coerceIn(0f, 1f),
        green = (s.color.green + (1f - s.color.green) * 0.68f).coerceIn(0f, 1f),
        blue = (s.color.blue + (1f - s.color.blue) * 0.68f).coerceIn(0f, 1f),
        alpha = 1f
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(brightHighlight, s.color, darkShade),
            center = highlightOffset,
            radius = s.radius * 1.45f
        ),
        center = center,
        radius = s.radius
    )
}

fun applyCameraFocusCommand(
    controller: Interactive3DCameraController,
    command: CameraFocusCommand,
    scope: kotlinx.coroutines.CoroutineScope
) {
    val targetZoom: Float
    val targetFocusY: Float
    val targetPitch: Float
    when (command) {
        CameraFocusCommand.FACE_TOP -> {
            targetZoom = 1.65f
            targetFocusY = 0.62f
            targetPitch = 0.14f
        }
        CameraFocusCommand.CENTER -> {
            targetZoom = 1.25f
            targetFocusY = 0f
            targetPitch = 0.25f
        }
        CameraFocusCommand.FULL_FIT -> {
            targetZoom = 1.0f
            targetFocusY = 0f
            targetPitch = 0.28f
            controller.lastTapReticle = null
        }
    }
    scope.launch {
        launch {
            controller.animZoom.snapTo(controller.zoom)
            controller.animZoom.animateTo(targetZoom, spring(stiffness = Spring.StiffnessMediumLow)) {
                controller.zoom = value
            }
        }
        launch {
            controller.animFocusY.snapTo(controller.focusYOffset)
            controller.animFocusY.animateTo(targetFocusY, spring(stiffness = Spring.StiffnessMediumLow)) {
                controller.focusYOffset = value
            }
        }
        launch {
            controller.animPitch.snapTo(controller.pitch)
            controller.animPitch.animateTo(targetPitch, spring(stiffness = Spring.StiffnessMediumLow)) {
                controller.pitch = value
            }
        }
        launch {
            controller.animPanX.snapTo(controller.panX)
            controller.animPanX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) {
                controller.panX = value
            }
        }
        launch {
            controller.animPanY.snapTo(controller.panY)
            controller.animPanY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) {
                controller.panY = value
            }
        }
    }
}
