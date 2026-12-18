package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PostType
import com.example.model.SciencePost
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CategoryBadgePill(category: String, modifier: Modifier = Modifier) {
    val (bg, fg, border) = when (category) {
        "3D Models", "3D & Blender" -> Triple(SkyContainer, SkyPrimaryDark, Color(0xFFC7D2FE))
        "Physics" -> Triple(Color(0xFFEFF6FF), Color(0xFF1D4ED8), Color(0xFFBFDBFE))
        "Chemistry" -> Triple(EmeraldContainer, OnEmeraldContainer, Color(0xFFA7F3D0))
        "Biology" -> Triple(Color(0xFFF0FDF4), Color(0xFF15803D), Color(0xFFBBF7D0))
        "Space" -> Triple(IndigoContainer, OnIndigoContainer, Color(0xFFC7D2FE))
        "Experiments" -> Triple(AmberContainer, OnAmberContainer, Color(0xFFFDE68A))
        else -> Triple(SurfaceMuted, SlateBody, BorderHairline)
    }

    Surface(
        color = bg,
        shape = CircleShape,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SciencePostCard(
    post: SciencePost,
    isFollowing: Boolean,
    isSaved: Boolean,
    isOwnPost: Boolean,
    onAuthorClick: () -> Unit,
    onMessageAuthorClick: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onExplore3D: () -> Unit,
    onOpenImageLightbox: () -> Unit,
    onOpenJwstLightbox: () -> Unit,
    onFeedbackToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var showHeartBurst by remember { mutableStateOf(false) }

    val avatarAccent = when (post.category) {
        "Biology" -> SkyPrimary
        "Experiments", "Chemistry" -> AmberLab
        "Space" -> QuantumIndigo
        else -> SkyPrimary
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(post.id) {
                detectTapGestures(
                    onDoubleTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDoubleTapLike()
                        scope.launch {
                            showHeartBurst = true
                            delay(680)
                            showHeartBurst = false
                        }
                    }
                )
            }
            .testTag("post_card_${post.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row (UI8 Popular Shots Style + Tappable Author Account)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isOwnPost, onClick = onAuthorClick)
                            .padding(end = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CreatorAvatarBadge(
                            name = post.author,
                            accentColor = avatarAccent,
                            size = 42.dp,
                            isOnline = !isOwnPost
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = post.author,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                CategoryBadgePill(category = post.category)
                            }
                            Text(
                                text = "${post.handle} • ${post.time}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!isOwnPost) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onMessageAuthorClick,
                                modifier = Modifier.testTag("message_author_${post.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Chat,
                                    contentDescription = "Message ${post.author}",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            Surface(
                                onClick = onToggleFollow,
                                shape = CircleShape,
                                color = if (isFollowing) SurfaceMuted else SkyPrimary,
                                border = if (isFollowing) BorderStroke(1.dp, BorderHairline) else null,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (isFollowing) "Following" else "+ Follow",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isFollowing) SlateBody else Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "You",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateSubtle,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }

                // Title & Caption
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSlate
                    )
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBody
                    )
                }

                // Inline 3D Stage
                if (post.type == PostType.MODEL_3D && post.model3D != null) {
                    val camController = remember(post.id) { Interactive3DCameraController() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfaceSoft)
                            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                    ) {
                        Interactive3DStage(
                            modelConfig = post.model3D,
                            controller = camController,
                            autoRotate = true,
                            showStudioGrid = true,
                            onPointFocused = onFeedbackToast,
                            modifier = Modifier.fillMaxSize()
                        )

                        Surface(
                            color = SurfaceWhite.copy(alpha = 0.94f),
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (post.model3D.isBlender) Color(0xFFFED7AA) else BorderHairline
                            ),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ViewInAr,
                                    contentDescription = null,
                                    tint = if (post.model3D.isBlender) BlenderOrange else SkyPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = post.model3D.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (post.model3D.isBlender) OnBlenderContainer else InkSlate
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = {
                                    applyCameraFocusCommand(camController, CameraFocusCommand.FACE_TOP, scope)
                                    onFeedbackToast("Zoomed to Face / Top")
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite.copy(alpha = 0.95f),
                                border = BorderStroke(1.dp, BorderHairline),
                                shadowElevation = 2.dp,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CenterFocusStrong,
                                        contentDescription = "Focus Face",
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text("Face", style = MaterialTheme.typography.labelSmall, color = InkSlate)
                                }
                            }

                            Surface(
                                onClick = {
                                    applyCameraFocusCommand(camController, CameraFocusCommand.FULL_FIT, scope)
                                    onFeedbackToast("Full model view")
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite.copy(alpha = 0.95f),
                                border = BorderStroke(1.dp, BorderHairline),
                                shadowElevation = 2.dp,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Fit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSlate,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onExplore3D,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .testTag("explore_3d_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Explore 3D", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }

                // JWST Custom Space Illustration
                if (post.hasJwstIllustration) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(192.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenJwstLightbox)
                    ) {
                        JwstGravitationalLensingCanvas(modifier = Modifier.fillMaxSize())
                        Surface(
                            color = SurfaceWhite.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ZoomIn,
                                    contentDescription = "Zoom",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Tap to Zoom", style = MaterialTheme.typography.labelSmall, color = InkSlate)
                            }
                        }
                    }
                }

                // Imported Photo / Video Media
                if (post.mediaUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfaceMuted)
                            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                            .clickable(enabled = !post.isVideoMedia, onClick = onOpenImageLightbox)
                    ) {
                        AsyncImage(
                            model = post.mediaUri,
                            contentDescription = post.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = SurfaceWhite.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.isVideoMedia) Icons.Filled.PlayCircle else Icons.Filled.ZoomIn,
                                    contentDescription = null,
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (post.isVideoMedia) "Video Clip" else "Tap to Zoom",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSlate
                                )
                            }
                        }
                    }
                }

                // Structured Experiment Lab Card
                if (post.type == PostType.EXPERIMENT && post.experiment != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceSoft,
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AmberContainer)
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Science,
                                        contentDescription = null,
                                        tint = OnAmberContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Science Experiment",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnAmberContainer
                                    )
                                }
                                Surface(
                                    color = SurfaceWhite,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Text(
                                        text = "Lab Guide",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberLab,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExperimentSubBlock(
                                    label = "MATERIALS",
                                    labelColor = SkyPrimary,
                                    text = post.experiment.materials,
                                    bgColor = SurfaceWhite,
                                    borderColor = BorderHairline
                                )
                                ExperimentSubBlock(
                                    label = "STEPS",
                                    labelColor = EmeraldAccent,
                                    text = post.experiment.steps,
                                    bgColor = SurfaceWhite,
                                    borderColor = BorderHairline
                                )
                                ExperimentSubBlock(
                                    label = "RESULT & PRINCIPLE",
                                    labelColor = QuantumIndigo,
                                    text = post.experiment.result,
                                    bgColor = SkyContainer.copy(alpha = 0.6f),
                                    borderColor = Color(0xFFC7D2FE)
                                )
                            }
                        }
                    }
                }

                // Discovery Source Badge
                if (post.type == PostType.DISCOVERY && !post.discoverySource.isNullOrBlank()) {
                    Surface(
                        color = IndigoContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = QuantumIndigo,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Source: ${post.discoverySource}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnIndigoContainer
                            )
                        }
                    }
                }

                HorizontalDivider(color = SurfaceMuted, thickness = 1.dp)

                // UI8 Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleLike()
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("like_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_like),
                                tint = if (post.isLiked) RoseHeart else SlateMuted,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${post.likes} Like",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (post.isLiked) RoseHeart else SlateMuted
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenComments)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("comment_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = stringResource(R.string.cd_comment),
                                tint = SlateMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${post.comments.size} Comment",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                        }

                        IconButton(onClick = onShare) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share),
                                tint = SlateMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("save_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (isSaved) SkyPrimary else SlateSubtle,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HeartBurstOverlay(visible = showHeartBurst)
        }
    }
}

@Composable
private fun ExperimentSubBlock(
    label: String,
    labelColor: Color,
    text: String,
    bgColor: Color,
    borderColor: Color
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = labelColor
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = InkSlate
            )
        }
    }
}
