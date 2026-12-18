package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Lab3DItem
import com.example.model.Model3DConfig
import com.example.model.PostType
import com.example.model.SciencePost
import com.example.ui.theme.*

private sealed interface LabCardDisplay {
    val id: String
    val title: String
    val category: String
    val subtitle: String
    val model3D: Model3DConfig
}

private data class FeedLabDisplay(val post: SciencePost) : LabCardDisplay {
    override val id: String = post.id
    override val title: String = post.title
    override val category: String = post.category
    override val subtitle: String = post.model3D?.label ?: post.description
    override val model3D: Model3DConfig = post.model3D!!
}

private data class PresetLabDisplay(val item: Lab3DItem) : LabCardDisplay {
    override val id: String = item.id
    override val title: String = item.title
    override val category: String = item.category
    override val subtitle: String = item.model3D.label
    override val model3D: Model3DConfig = item.model3D
}

@Composable
fun Lab3DScreen(
    posts: List<SciencePost>,
    labPresets: List<Lab3DItem>,
    onUploadBlenderClick: () -> Unit,
    onLaunchPost3D: (SciencePost) -> Unit,
    onLaunchPreset3D: (Lab3DItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val combined: List<LabCardDisplay> =
        posts.filter { it.type == PostType.MODEL_3D && it.model3D != null }.map { FeedLabDisplay(it) } +
            labPresets.map { PresetLabDisplay(it) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Universal 3D & Blender Studio Header Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SkyContainer.copy(alpha = 0.65f), SurfaceWhite, BlenderContainer.copy(alpha = 0.65f))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color(0xFFFFEDD5),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "BLENDER & 3D STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnBlenderContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Universal 3D Science Lab",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkSlate
                        )
                        Text(
                            text = "Supports .blend, .glb, .gltf, .obj, .stl, and .fbx files with 3-point studio lighting & tap-to-focus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody
                        )
                    }

                    Button(
                        onClick = onUploadBlenderClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upload_3d_lab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Upload 3D / Blender (.blend) Model",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        items(combined, key = { it.id }) { card ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (card.model3D.isBlender) BlenderContainer else SkyContainer.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (card.model3D.isBlender) Color(0xFFFED7AA) else Color(0xFFBAE6FD)
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ViewInAr,
                                contentDescription = null,
                                tint = if (card.model3D.isBlender) BlenderOrange else SkyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        CategoryBadgePill(category = card.category)
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = card.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            when (card) {
                                is FeedLabDisplay -> onLaunchPost3D(card.post)
                                is PresetLabDisplay -> onLaunchPreset3D(card.item)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                        modifier = Modifier.testTag("launch_3d_${card.id}")
                    ) {
                        Text(
                            text = "Launch 3D",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
