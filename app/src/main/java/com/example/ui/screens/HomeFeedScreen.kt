package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SciencePost
import com.example.model.ScienceUser
import com.example.ui.components.CreatorAvatarBadge
import com.example.ui.components.SkeletonPostCard
import com.example.ui.theme.*

private data class StoryFilter(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color
)

@Composable
fun HomeFeedScreen(
    user: ScienceUser,
    posts: List<SciencePost>,
    activeCategory: String,
    searchQuery: String,
    followedAuthors: Set<String>,
    savedPostIds: Set<String>,
    isRefreshing: Boolean,
    onSelectCategory: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onMessageAuthorClick: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onDoubleTapLike: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onSharePost: (String) -> Unit,
    onExplore3D: (SciencePost) -> Unit,
    onOpenImageLightbox: (Uri, String) -> Unit,
    onOpenJwstLightbox: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenSideAi: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onFeedbackToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val stories = listOf(
        StoryFilter("All", "All Sci", Icons.Filled.AutoAwesome, SkyPrimary),
        StoryFilter("3D Models", "3D Lab", Icons.Filled.ViewInAr, SkyPrimary),
        StoryFilter("Physics", "Physics", Icons.Filled.Bolt, Color(0xFF2563EB)),
        StoryFilter("Chemistry", "Chemistry", Icons.Filled.Science, EmeraldAccent),
        StoryFilter("Biology", "Biology", Icons.Filled.Biotech, Color(0xFF16A34A)),
        StoryFilter("Space", "Space", Icons.Filled.Public, QuantumIndigo),
        StoryFilter("Experiments", "Lab Exp", Icons.Filled.LocalFireDepartment, AmberLab)
    )

    val q = searchQuery.trim().lowercase()
    val filtered = posts.filter { post ->
        val matchesCat = activeCategory == "All" ||
            post.category == activeCategory ||
            (activeCategory == "3D Models" && post.model3D != null)
        val matchesQuery = q.isEmpty() ||
            post.title.lowercase().contains(q) ||
            post.description.lowercase().contains(q) ||
            post.category.lowercase().contains(q)
        matchesCat && matchesQuery
    }

    val firstName = user.name.substringBefore(" ").ifBlank { user.name }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // UI8 Editorial Greeting Header ("Hello Aarav!")
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Hello $firstName!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = InkSlate
                    )
                    Text(
                        text = "Explore 3D science, experiments & creators",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }

                CreatorAvatarBadge(
                    name = user.name,
                    accentColor = SkyPrimary,
                    size = 46.dp,
                    isOnline = true,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenProfileTab)
                )
            }
        }

        // UI8 Obsidian Dark Contrast Highlight Card ("Your plans on this day" style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianDark,
                    shadowElevation = 6.dp,
                    modifier = Modifier.weight(1.4f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "12 3D Models",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateSubtle
                            )
                            Text(
                                text = "82%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }

                        Text(
                            text = "Science & 3D Lab",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )

                        LinearProgressIndicator(
                            progress = { 0.82f },
                            color = SkyPrimary,
                            trackColor = ObsidianCardAlt,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Carbon-12 Bohr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD1D5DB)
                                )
                                Text(
                                    text = "Blender .blend Studio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateSubtle
                                )
                            }

                            IconButton(
                                onClick = onOpenCreate,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SkyPrimary)
                                    .testTag("obsidian_create_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Create Science Post",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Quick Side AI Card right next to it (UI8 dual-card peek)
                Surface(
                    onClick = onOpenSideAi,
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderHairline),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp)
                        .testTag("home_ai_card_button")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = SkyContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Particle AI",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkSlate
                            )
                            Text(
                                text = "Pollinations Free AI • Tap to ask",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }
        }

        // Category Stories Filter Strip
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stories, key = { it.id }) { story ->
                    val isSelected = activeCategory == story.id
                    val ringBrush = if (isSelected) {
                        Brush.linearGradient(listOf(SkyPrimary, QuantumIndigo))
                    } else {
                        Brush.linearGradient(listOf(BorderHairline, BorderHairline))
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCategory(story.id) }
                            .padding(horizontal = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(ringBrush)
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SurfaceWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = story.icon,
                                    contentDescription = story.label,
                                    tint = story.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = story.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) SkyPrimary else SlateMuted
                        )
                    }
                }
            }
        }

        // Section Label ("Popular Shots")
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Popular Shots",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkSlate
                )
                Text(
                    text = "${filtered.size} posts",
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateMuted
                )
            }
        }

        if (isRefreshing) {
            items(3) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SkeletonPostCard()
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No science posts found",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSlate
                        )
                        Button(
                            onClick = onOpenCreate,
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                        ) {
                            Text("Create Science Post")
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { post ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SciencePostCard(
                        post = post,
                        isFollowing = post.author in followedAuthors,
                        isSaved = post.id in savedPostIds,
                        isOwnPost = post.author == user.name,
                        onAuthorClick = { onAuthorClick(post.author) },
                        onMessageAuthorClick = { onMessageAuthorClick(post.author) },
                        onToggleLike = { onToggleLike(post.id) },
                        onDoubleTapLike = { onDoubleTapLike(post.id) },
                        onToggleFollow = { onToggleFollow(post.author) },
                        onToggleSave = { onToggleSave(post.id) },
                        onOpenComments = { onOpenComments(post.id) },
                        onShare = { onSharePost(post.title) },
                        onExplore3D = { onExplore3D(post) },
                        onOpenImageLightbox = { post.mediaUri?.let { onOpenImageLightbox(it, post.title) } },
                        onOpenJwstLightbox = { onOpenJwstLightbox(post.title) },
                        onFeedbackToast = onFeedbackToast
                    )
                }
            }
        }
    }
}
