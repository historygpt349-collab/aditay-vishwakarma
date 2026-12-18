package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedAtomLogo
import com.example.ui.components.GoogleGLogo
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SignInScreen(
    isGoogleSigningIn: Boolean,
    onGoogleSignIn: () -> Unit,
    onDemoSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHero by remember { mutableStateOf(false) }
    var showPills by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showHero = true
        delay(120)
        showPills = true
        delay(120)
        showButtons = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ui8_login_orbit")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing)
        ),
        label = "orbit_phase"
    )
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circle_breathe"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        // UI8 Editorial Concentric Rings + Floating Pastel Circles (inspired by New Member & Radar screens)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.36f

            listOf(110f, 175f, 245f, 320f).forEach { r ->
                drawCircle(
                    color = BorderHairline.copy(alpha = 0.7f),
                    radius = r * breathe,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5f)
                )
            }

            // Floating UI8 circles (Royal Blue, Emerald Green, Coral Orange, Soft Indigo)
            val orbs = listOf(
                Triple(0.18f, 0.21f, 26f) to SkyPrimary.copy(alpha = 0.85f),
                Triple(0.83f, 0.24f, 30f) to BlenderOrange.copy(alpha = 0.85f),
                Triple(0.22f, 0.49f, 22f) to SkyPrimary.copy(alpha = 0.75f),
                Triple(0.80f, 0.47f, 20f) to EmeraldAccent.copy(alpha = 0.88f)
            )
            orbs.forEachIndexed { idx, (spec, color) ->
                val dx = cos(phase + idx * 1.5f) * 14f
                val dy = sin(phase + idx * 1.2f) * 12f
                drawCircle(
                    color = color,
                    radius = spec.third * breathe,
                    center = Offset(w * spec.first + dx, h * spec.second + dy)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Minimal UI8 Status Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SurfaceMuted,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(EmeraldAccent, CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.demo_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSlate
                            )
                        }
                    }

                    Surface(
                        color = SkyContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(R.string.demo_version),
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Center Hero Emblem + Editorial Typography
                AnimatedVisibility(
                    visible = showHero,
                    enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { 30 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(vertical = 24.dp)
                    ) {
                        // Central Emerald/Blue Glow Emblem inspired by UI8 "Say Hi" center badge
                        Surface(
                            modifier = Modifier.size(112.dp),
                            shape = CircleShape,
                            color = SurfaceWhite,
                            border = BorderStroke(2.dp, SkyContainer),
                            shadowElevation = 14.dp
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                AnimatedAtomLogo(
                                    modifier = Modifier.size(62.dp),
                                    tint = SkyPrimary
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 31.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = InkSlate
                            )
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyPrimary
                            )
                        }

                        Text(
                            text = stringResource(R.string.signin_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 310.dp)
                        )

                        AnimatedVisibility(
                            visible = showPills,
                            enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { 20 }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LoginFeatureChip("3D Lab", Icons.Filled.ViewInAr, SkyPrimary)
                                LoginFeatureChip("People Chat", Icons.Filled.Forum, EmeraldAccent)
                                LoginFeatureChip("Pollinations AI", Icons.Filled.AutoAwesome, QuantumIndigo)
                            }
                        }
                    }
                }

                // Bottom Sign-In Buttons
                AnimatedVisibility(
                    visible = showButtons,
                    enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { 40 }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedButton(
                            onClick = onGoogleSignIn,
                            enabled = !isGoogleSigningIn,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceWhite,
                                contentColor = InkSlate
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_signin_button")
                        ) {
                            if (isGoogleSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = SkyPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Signing in with Google...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                GoogleGLogo(modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.continue_with_google),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Button(
                            onClick = onDemoSignIn,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyPrimary,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("demo_login_button")
                        ) {
                            Text(
                                text = stringResource(R.string.instant_demo_login),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = stringResource(R.string.signin_footer),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateSubtle,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginFeatureChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color
) {
    Surface(
        color = SurfaceWhite,
        shape = CircleShape,
        border = BorderStroke(1.dp, BorderHairline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSlate
            )
        }
    }
}
