package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BlenderPipelineProgress
import com.example.viewmodel.ExplainerTarget
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ================= 1. FULLSCREEN 3D STUDIO EXPLAINER DIALOG =================

@Composable
fun Fullscreen3DExplainerDialog(
    target: ExplainerTarget,
    onDismiss: () -> Unit,
    onFeedbackToast: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val camController = remember(target.id) { Interactive3DCameraController() }
    var autoRotate by remember { mutableStateOf(true) }
    var wireframe by remember { mutableStateOf(false) }
    var clayMode by remember { mutableStateOf(false) }
    var panMode by remember { mutableStateOf(false) }
    var tapFocusMode by remember { mutableStateOf(false) }
    var activeStepIndex by remember(target.id) { mutableIntStateOf(0) }

    val steps = target.steps.ifEmpty { listOf(ExplainerStep(target.title, target.description)) }
    val currentStep = steps[activeStepIndex.coerceIn(0, steps.lastIndex)]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ViewInAr,
                                contentDescription = null,
                                tint = if (target.model3D.isBlender) BlenderOrange else SkyPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (target.model3D.isBlender) "BLENDER 3D SCENE" else "INTERACTIVE 3D EXPLAINER",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (target.model3D.isBlender) BlenderOrange else SkyPrimary
                            )
                        }
                        Text(
                            text = target.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SurfaceMuted)
                            .testTag("close_3d_explainer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = InkSlate
                        )
                    }
                }

                HorizontalDivider(color = BorderHairline)

                // Live 3D Stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Interactive3DStage(
                        modelConfig = target.model3D,
                        controller = camController,
                        autoRotate = autoRotate,
                        wireframe = wireframe,
                        clayMode = clayMode,
                        panMode = panMode,
                        tapFocusMode = tapFocusMode,
                        showStudioGrid = true,
                        onPointFocused = { msg ->
                            tapFocusMode = false
                            onFeedbackToast(msg)
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-Left Hint Pill
                    Surface(
                        color = SurfaceWhite.copy(alpha = 0.94f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BorderHairline),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CenterFocusStrong,
                                contentDescription = null,
                                tint = SkyPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Double-tap any node to focus",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateBody
                            )
                        }
                    }

                    // Top-Right Quick Focus Pills
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Surface(
                            onClick = {
                                applyCameraFocusCommand(camController, CameraFocusCommand.FACE_TOP, scope)
                                onFeedbackToast("Focused on Face / Top")
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SkyPrimary,
                            shadowElevation = 3.dp,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Face,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Face / Top",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                applyCameraFocusCommand(camController, CameraFocusCommand.CENTER, scope)
                                onFeedbackToast("Focused on Model Center")
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, BorderHairline),
                            shadowElevation = 2.dp,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Center",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSlate
                                )
                            }
                        }
                    }

                    // Bottom Floating 3D Toolbar
                    LazyRow(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            StudioToolChip(
                                label = "Tap Focus",
                                icon = Icons.Outlined.CenterFocusWeak,
                                selected = tapFocusMode,
                                onClick = {
                                    tapFocusMode = !tapFocusMode
                                    onFeedbackToast(if (tapFocusMode) "Tap any 3D spot to focus!" else "Tap Focus off")
                                }
                            )
                        }
                        item {
                            StudioToolChip(
                                label = if (panMode) "Pan" else "Orbit",
                                icon = Icons.Filled.OpenWith,
                                selected = panMode,
                                onClick = {
                                    panMode = !panMode
                                    onFeedbackToast(if (panMode) "Pan Mode active" else "Orbit Mode active")
                                }
                            )
                        }
                        item {
                            StudioToolChip(
                                label = "Rotate",
                                icon = Icons.Filled.Autorenew,
                                selected = autoRotate,
                                onClick = { autoRotate = !autoRotate }
                            )
                        }
                        item {
                            StudioToolChip(
                                label = "Wire",
                                icon = Icons.Filled.GridOn,
                                selected = wireframe,
                                onClick = { wireframe = !wireframe }
                            )
                        }
                        item {
                            StudioToolChip(
                                label = "Clay",
                                icon = Icons.Filled.Layers,
                                selected = clayMode,
                                onClick = { clayMode = !clayMode }
                            )
                        }
                        item {
                            StudioToolChip(
                                label = "Full Fit",
                                icon = Icons.Filled.FitScreen,
                                selected = false,
                                onClick = {
                                    applyCameraFocusCommand(camController, CameraFocusCommand.FULL_FIT, scope)
                                    onFeedbackToast("Full model view restored")
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderHairline)

                // Step-by-Step Science Explainer Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWhite)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SkyContainer.copy(alpha = 0.65f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFFBAE6FD))
                        ) {
                            Text(
                                text = "Step ${activeStepIndex + 1} of ${steps.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyPrimaryDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    activeStepIndex = (activeStepIndex - 1 + steps.size) % steps.size
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceMuted)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous step",
                                    tint = InkSlate
                                )
                            }
                            IconButton(
                                onClick = {
                                    activeStepIndex = (activeStepIndex + 1) % steps.size
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SkyPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next step",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    AnimatedContent(targetState = currentStep, label = "explainer_step") { step ->
                        Surface(
                            color = SurfaceSoft,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkSlate
                                )
                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBody
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioToolChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SkyPrimary else SurfaceWhite.copy(alpha = 0.95f),
        border = if (selected) null else BorderStroke(1.dp, BorderHairline),
        shadowElevation = 2.dp,
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else SlateBody,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else InkSlate
            )
        }
    }
}

// ================= 2. MULTI-MODE CREATE POST SHEET =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostBottomSheet(
    initialMode: CreateMode,
    blenderPipeline: BlenderPipelineProgress,
    imported3DModel: Model3DConfig?,
    onDismiss: () -> Unit,
    onImport3DFile: (Uri) -> Unit,
    onClearImported3D: () -> Unit,
    onPublish: (
        mode: CreateMode,
        category: String,
        title: String,
        description: String,
        mediaUri: Uri?,
        isVideoMedia: Boolean,
        selectedPreset: Model3DPreset,
        explainerStepsText: String,
        expMaterials: String,
        expSteps: String,
        expResult: String,
        discoverySource: String
    ) -> Unit,
    onToast: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var category by remember { mutableStateOf(if (initialMode == CreateMode.MODEL_3D) "3D Models" else "Physics") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var mediaUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoMedia by remember { mutableStateOf(false) }
    var selectedPreset by remember { mutableStateOf(Model3DPreset.ATOM) }
    var explainerStepsText by remember { mutableStateOf("") }
    var expMaterials by remember { mutableStateOf("") }
    var expSteps by remember { mutableStateOf("") }
    var expResult by remember { mutableStateOf("") }
    var discoverySource by remember { mutableStateOf("") }
    var isDictating by remember { mutableStateOf(false) }

    val previewCam = remember { Interactive3DCameraController() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaUri = uri
            isVideoMedia = false
            onToast("Photo attached!")
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaUri = uri
            isVideoMedia = true
            onToast("Video attached!")
        }
    }

    val doc3DLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImport3DFile(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = null,
                        tint = SkyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Create Science Post",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSlate
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            // 4-Way Mode Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceMuted,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val modes = listOf(
                        CreateMode.MEDIA to "Media",
                        CreateMode.MODEL_3D to "3D / Blend",
                        CreateMode.EXPERIMENT to "Lab Exp",
                        CreateMode.DISCOVERY to "Discovery"
                    )
                    modes.forEach { (m, label) ->
                        val active = mode == m
                        Surface(
                            onClick = {
                                mode = m
                                if (m == CreateMode.MODEL_3D) category = "3D Models"
                                else if (m == CreateMode.EXPERIMENT) category = "Experiments"
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) SurfaceWhite else Color.Transparent,
                            shadowElevation = if (active) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) SkyPrimary else SlateMuted
                                )
                            }
                        }
                    }
                }
            }

            // Category Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val cats = listOf("3D Models", "Physics", "Chemistry", "Biology", "Space", "Experiments")
                items(cats) { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("e.g., Blender Atom 3D") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_title_input")
            )

            // Description + Dictate Mic
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Science Notes / Caption",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateBody
                    )
                    Surface(
                        onClick = {
                            if (!isDictating) {
                                isDictating = true
                                onToast("Listening (Demo Mic)...")
                                scope.launch {
                                    delay(950)
                                    val sample = "Interactive 3D breakdown showing molecular symmetry and orbital energy levels."
                                    description = if (description.isBlank()) sample else "$description $sample"
                                    isDictating = false
                                    onToast("Voice transcribed!")
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDictating) SkyPrimary else SkyContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Dictate",
                                tint = if (isDictating) Color.White else SkyPrimaryDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isDictating) "Listening..." else "Dictate",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDictating) Color.White else SkyPrimaryDark
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Explain your discovery, Blender model, or observation...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_post_desc_input")
                )
            }

            // Mode-Specific Section
            when (mode) {
                CreateMode.MEDIA -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Photo", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = {
                                videoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Video", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (mediaUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
                        ) {
                            AsyncImage(
                                model = mediaUri,
                                contentDescription = "Selected media",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = { mediaUri = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceWhite.copy(alpha = 0.9f))
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove media", tint = InkSlate)
                            }
                        }
                    }
                }

                CreateMode.MODEL_3D -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SkyContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, Color(0xFFBAE6FD))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "UNIVERSAL 3D & BLENDER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyPrimaryDark
                                )
                                Button(
                                    onClick = { doc3DLauncher.launch(arrayOf("*/*")) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                                ) {
                                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Upload .blend / 3D", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            AnimatedVisibility(visible = blenderPipeline.isActive) {
                                Surface(
                                    color = SurfaceWhite,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFFFED7AA))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = blenderPipeline.stageText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnBlenderContainer
                                            )
                                            Text(
                                                text = "${(blenderPipeline.progress * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BlenderOrange
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { blenderPipeline.progress },
                                            color = BlenderOrange,
                                            trackColor = BlenderContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                            }

                            // Preset 3D Picker
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val presets = listOf(
                                    Model3DPreset.ATOM,
                                    Model3DPreset.DNA,
                                    Model3DPreset.H2O,
                                    Model3DPreset.SOLAR,
                                    Model3DPreset.NACL,
                                    Model3DPreset.BLENDER_STUDIO
                                )
                                items(presets) { preset ->
                                    FilterChip(
                                        selected = imported3DModel == null && selectedPreset == preset,
                                        onClick = {
                                            onClearImported3D()
                                            selectedPreset = preset
                                        },
                                        label = { Text(preset.badgeLabel, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            val previewConfig = imported3DModel ?: Model3DConfig(
                                preset = selectedPreset,
                                label = selectedPreset.badgeLabel,
                                isBlender = selectedPreset == Model3DPreset.BLENDER_STUDIO
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
                            ) {
                                Interactive3DStage(
                                    modelConfig = previewConfig,
                                    controller = previewCam,
                                    autoRotate = true,
                                    onPointFocused = onToast,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = SurfaceWhite.copy(alpha = 0.94f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, BorderHairline),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = previewConfig.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyPrimaryDark,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    listOf(
                                        "Face" to CameraFocusCommand.FACE_TOP,
                                        "Center" to CameraFocusCommand.CENTER,
                                        "Fit" to CameraFocusCommand.FULL_FIT
                                    ).forEach { (lbl, cmd) ->
                                        Surface(
                                            onClick = { applyCameraFocusCommand(previewCam, cmd, scope) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (cmd == CameraFocusCommand.FACE_TOP) SkyPrimary else SurfaceWhite,
                                            border = if (cmd == CameraFocusCommand.FACE_TOP) null else BorderStroke(1.dp, BorderHairline),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = lbl,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (cmd == CameraFocusCommand.FACE_TOP) Color.White else InkSlate,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = explainerStepsText,
                                onValueChange = { explainerStepsText = it },
                                label = { Text("3D Explainer Steps (one per line)") },
                                placeholder = { Text("Step 1: Inspect the core geometry\nStep 2: Observe orbital symmetry") },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                CreateMode.EXPERIMENT -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AmberContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "SCIENCE EXPERIMENT STRUCTURE",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnAmberContainer
                            )
                            OutlinedTextField(
                                value = expMaterials,
                                onValueChange = { expMaterials = it },
                                label = { Text("Materials") },
                                placeholder = { Text("Baking soda, Vinegar, Flask") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = expSteps,
                                onValueChange = { expSteps = it },
                                label = { Text("Steps") },
                                placeholder = { Text("1. Mix... 2. Pour... 3. Observe...") },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = expResult,
                                onValueChange = { expResult = it },
                                label = { Text("Result & Scientific Principle") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                CreateMode.DISCOVERY -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = IndigoContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "QUICK SCIENCE DISCOVERY",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnIndigoContainer
                            )
                            OutlinedTextField(
                                value = discoverySource,
                                onValueChange = { discoverySource = it },
                                label = { Text("Source / Journal") },
                                placeholder = { Text("e.g., NASA, Nature, CERN") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val effectiveTitle = title.ifBlank {
                        imported3DModel?.label?.substringBefore(" (") ?: selectedPreset.badgeLabel
                    }
                    val effectiveDesc = description.ifBlank {
                        "Shared from Life Particles mobile studio."
                    }
                    onPublish(
                        mode,
                        category,
                        effectiveTitle,
                        effectiveDesc,
                        mediaUri,
                        isVideoMedia,
                        selectedPreset,
                        explainerStepsText,
                        expMaterials,
                        expSteps,
                        expResult,
                        discoverySource
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_post_button")
            ) {
                Text(
                    text = "Publish to Life Particles",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

// ================= 3. COMMENTS & VOICE REPLIES SHEET =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: SciencePost,
    audioManager: VoiceAudioManager,
    onDismiss: () -> Unit,
    onPostComment: (String) -> Unit,
    onPostVoiceComment: (String, String?) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var commentText by remember { mutableStateOf("") }
    var playingId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var isDictating by remember { mutableStateOf(false) }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        audioManager.startRecording(granted)
        isRecording = true
        recordSeconds = 0
        if (!granted) onToast("Mic denied — using demo voice recorder")
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            recordSeconds++
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = SkyPrimary)
                    Text(
                        text = "Comments & Voice Replies",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSlate
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            HorizontalDivider(color = BorderHairline)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(SurfaceSoft),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (post.comments.isEmpty()) {
                    item {
                        Text(
                            text = "No comments yet. Type or send a voice reply!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            modifier = Modifier.padding(vertical = 28.dp)
                        )
                    }
                } else {
                    items(post.comments, key = { it.id }) { comment ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = comment.author,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyPrimaryDark
                                )
                                if (comment.isVoice) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (playingId == comment.id) {
                                                    audioManager.stopPlayback()
                                                    playingId = null
                                                } else {
                                                    playingId = comment.id
                                                    audioManager.playVoiceNote(comment.audioPath, scope) {
                                                        playingId = null
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(SkyContainer)
                                        ) {
                                            Icon(
                                                imageVector = if (playingId == comment.id) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Play comment voice note",
                                                tint = SkyPrimaryDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        WaveformBars(
                                            isPlaying = playingId == comment.id,
                                            barColor = SkyPrimary,
                                            barHeightMax = 14.dp
                                        )
                                        Text(
                                            text = comment.duration,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted
                                        )
                                    }
                                } else {
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isRecording) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoseContainer)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(10.dp).background(RoseHeart, CircleShape))
                        Text(
                            text = "0:${recordSeconds.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFBE123C)
                        )
                        WaveformBars(isPlaying = true, barColor = RoseHeart, barHeightMax = 16.dp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            audioManager.cancelRecording()
                            isRecording = false
                        }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val path = audioManager.stopRecording()
                                val dur = "0:${recordSeconds.coerceAtLeast(1).toString().padStart(2, '0')}"
                                isRecording = false
                                onPostVoiceComment(dur, path)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                        ) {
                            Text("Send Voice")
                        }
                    }
                }
            }

            if (!isRecording) {
                HorizontalDivider(color = BorderHairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (!isDictating) {
                                isDictating = true
                                onToast("Listening (Demo Mic)...")
                                scope.launch {
                                    delay(950)
                                    val sample = "Great breakdown! The 3D model makes this super intuitive."
                                    commentText = if (commentText.isBlank()) sample else "$commentText $sample"
                                    isDictating = false
                                    onToast("Voice transcribed!")
                                }
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDictating) SkyPrimary else SurfaceSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Dictate comment",
                            tint = if (isDictating) Color.White else SlateBody,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                audioManager.startRecording(true)
                                isRecording = true
                                recordSeconds = 0
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyContainer.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Record voice comment",
                            tint = SkyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Type or tap mic...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input_field")
                    )

                    Button(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                onPostComment(commentText)
                                commentText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                    ) {
                        Text("Post", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

// ================= 4. ASK QUESTION SHEET =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskQuestionBottomSheet(
    onDismiss: () -> Unit,
    onSubmitQuestion: (String, String, String) -> Unit,
    onToast: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Physics") }
    var body by remember { mutableStateOf("") }
    var isDictating by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ask Science Community",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSlate
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("What's your science question?") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Physics", "Chemistry", "Biology", "Space")) { t ->
                    FilterChip(
                        selected = tag == t,
                        onClick = { tag = t },
                        label = { Text(t, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = { Text("Add context or tap mic to dictate...") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                IconButton(
                    onClick = {
                        if (!isDictating) {
                            isDictating = true
                            onToast("Listening (Demo Mic)...")
                            scope.launch {
                                delay(950)
                                val sample = "How does wave-particle duality behave in double-slit experiments?"
                                body = if (body.isBlank()) sample else "$body $sample"
                                isDictating = false
                                onToast("Voice transcribed!")
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDictating) SkyPrimary else SkyContainer.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Dictate question",
                        tint = if (isDictating) Color.White else SkyPrimaryDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onSubmitQuestion(title, tag, body)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Post Question", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ================= 5. EDIT PROFILE SHEET =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    user: ScienceUser,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember(user) { mutableStateOf(user.name) }
    var handle by remember(user) { mutableStateOf(user.handle) }
    var bio by remember(user) { mutableStateOf(user.bio) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSlate
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it },
                label = { Text("Handle") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(name, handle, bio) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Changes", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ================= 6. NOTIFICATIONS DIALOG =================

@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSlate
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = SkyPrimary)
                    }
                }

                notifications.forEach { n ->
                    Surface(
                        color = if (n.isHighlight) SkyContainer.copy(alpha = 0.55f) else SurfaceSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (n.isHighlight) Color(0xFFBAE6FD) else BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (n.isHighlight) Icons.Filled.Face else Icons.Filled.Mic,
                                contentDescription = null,
                                tint = if (n.isHighlight) SkyPrimary else EmeraldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = n.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSlate
                                )
                                Text(
                                    text = n.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBody
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= 7. ZOOM & PAN IMAGE LIGHTBOX =================

@Composable
fun ImageLightboxDialog(
    imageUri: Uri?,
    jwstTitle: String?,
    title: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 16.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                HorizontalDivider(color = BorderHairline)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .background(SurfaceMuted)
                        .clip(RoundedCornerShape(0.dp))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = nextScale
                                if (nextScale > 1f) {
                                    offsetX = (offsetX + pan.x).coerceIn(-350f, 350f)
                                    offsetY = (offsetY + pan.y).coerceIn(-350f, 350f)
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val transformModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )

                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = transformModifier
                        )
                    } else if (jwstTitle != null) {
                        JwstGravitationalLensingCanvas(modifier = transformModifier)
                    }
                }

                HorizontalDivider(color = BorderHairline)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            scale = (scale - 0.4f).coerceIn(1f, 4f)
                            if (scale == 1f) { offsetX = 0f; offsetY = 0f }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("− Zoom")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { scale = 1f; offsetX = 0f; offsetY = 0f },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { scale = (scale + 0.4f).coerceIn(1f, 4f) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                    ) {
                        Text("+ Zoom")
                    }
                }
            }
        }
    }
}

// ================= 8. CREATOR ACCOUNT PROFILE SHEET =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorProfileBottomSheet(
    creator: CreatorProfile,
    creatorPosts: List<SciencePost>,
    isFollowing: Boolean,
    onDismiss: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit,
    onExplore3D: (SciencePost) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CreatorAvatarBadge(
                name = creator.name,
                accentColor = Color(creator.avatarColorHex),
                hairColor = Color(creator.hairColorHex),
                size = 84.dp,
                isOnline = creator.isOnline
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = creator.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkSlate
                    )
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified",
                        tint = SkyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "${creator.handle} • ${creator.role}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyPrimary
                )
            }

            Text(
                text = creator.bio,
                style = MaterialTheme.typography.bodySmall,
                color = SlateBody
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                creator.badges.forEach { b -> CategoryBadgePill(category = b) }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSoft,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${creator.postsCount}", style = MaterialTheme.typography.titleMedium, color = InkSlate)
                        Text("POSTS", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${creator.followersCount}", style = MaterialTheme.typography.titleMedium, color = InkSlate)
                        Text("FOLLOWERS", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (creator.isOnline) "Online" else "Away",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (creator.isOnline) EmeraldAccent else SlateMuted
                        )
                        Text("STATUS", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                }
            }

            // Follow & Message Account Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isFollowing) BorderHairline else SkyPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isFollowing) SurfaceMuted else SurfaceWhite,
                        contentColor = if (isFollowing) InkSlate else SkyPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("creator_profile_follow_button")
                ) {
                    Text(
                        text = if (isFollowing) "Following" else "+ Follow",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = onMessageClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("creator_profile_message_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Message", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (creatorPosts.isNotEmpty()) {
                HorizontalDivider(color = SurfaceMuted, modifier = Modifier.padding(top = 4.dp))
                Text(
                    text = "Recent Contributions",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSlate,
                    modifier = Modifier.align(Alignment.Start)
                )
                creatorPosts.forEach { p ->
                    Surface(
                        onClick = {
                            if (p.model3D != null) {
                                onDismiss()
                                onExplore3D(p)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceSoft,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, style = MaterialTheme.typography.labelLarge, color = InkSlate)
                                Text("${p.category} • ${p.likes} likes", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            }
                            if (p.model3D != null) {
                                Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = SkyPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

