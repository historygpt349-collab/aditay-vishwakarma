package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreatorProfile
import com.example.model.PeopleSubTab
import com.example.ui.components.CreatorAvatarBadge
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PeopleScreen(
    creators: List<CreatorProfile>,
    subTab: PeopleSubTab,
    searchQuery: String,
    followedAuthors: Set<String>,
    onSelectSubTab: (PeopleSubTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenCreatorProfile: (CreatorProfile) -> Unit,
    onMessageCreator: (CreatorProfile) -> Unit,
    onToggleFollow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val q = searchQuery.trim().lowercase()
    val filtered = creators.filter { c ->
        q.isEmpty() ||
            c.name.lowercase().contains(q) ||
            c.handle.lowercase().contains(q) ||
            c.role.lowercase().contains(q)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // UI8 Editorial Header ("Friends" / "Scientists")
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                text = when (subTab) {
                    PeopleSubTab.FRIENDS -> "Friends"
                    PeopleSubTab.FOLLOWERS -> "Followers"
                    PeopleSubTab.NEAR_YOU -> "Friends near you"
                },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = InkSlate
            )
            Text(
                text = "Tap any creator to view account or start a chat",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
        }

        // UI8 Clean Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = SlateSubtle,
                    modifier = Modifier.size(18.dp)
                )
            },
            placeholder = {
                Text(
                    text = "Search friends, scientists...",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSubtle
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedBorderColor = SkyPrimary,
                unfocusedBorderColor = BorderHairline
            ),
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("people_search_input")
        )

        // Sub-Tab Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    PeopleSubTab.FRIENDS to "Friends",
                    PeopleSubTab.FOLLOWERS to "Followers",
                    PeopleSubTab.NEAR_YOU to "Near You"
                )
                tabs.forEach { (tab, label) ->
                    val selected = subTab == tab
                    Surface(
                        onClick = { onSelectSubTab(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SkyPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("people_tab_${tab.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else SlateBody
                            )
                        }
                    }
                }
            }
        }

        // Content Area
        when (subTab) {
            PeopleSubTab.FRIENDS -> {
                // UI8 3-Column Circular Avatar Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filtered, key = { it.id }) { creator ->
                        Surface(
                            onClick = { onOpenCreatorProfile(creator) },
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderSubtle),
                            shadowElevation = 1.dp,
                            modifier = Modifier.testTag("friend_card_${creator.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CreatorAvatarBadge(
                                    name = creator.name,
                                    accentColor = Color(creator.avatarColorHex),
                                    hairColor = Color(creator.hairColorHex),
                                    size = 64.dp,
                                    isOnline = creator.isOnline
                                )
                                Text(
                                    text = creator.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = creator.role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            PeopleSubTab.FOLLOWERS -> {
                // UI8 Followers Directory List with Follow & Message buttons
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { creator ->
                        val isFollowing = creator.name in followedAuthors
                        Surface(
                            onClick = { onOpenCreatorProfile(creator) },
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderSubtle),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CreatorAvatarBadge(
                                    name = creator.name,
                                    accentColor = Color(creator.avatarColorHex),
                                    hairColor = Color(creator.hairColorHex),
                                    size = 46.dp,
                                    isOnline = creator.isOnline
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = creator.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = creator.handle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted
                                    )
                                }

                                IconButton(
                                    onClick = { onMessageCreator(creator) },
                                    modifier = Modifier.testTag("follower_message_${creator.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = "Message ${creator.name}",
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Surface(
                                    onClick = { onToggleFollow(creator.name) },
                                    shape = CircleShape,
                                    color = if (isFollowing) SurfaceMuted else SkyPrimary,
                                    border = if (isFollowing) BorderStroke(1.dp, BorderHairline) else null,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isFollowing) "Following" else "Follow",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFollowing) SlateBody else Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            PeopleSubTab.NEAR_YOU -> {
                // UI8 Concentric Radar Screen ("Friends near you")
                FriendsNearYouRadar(
                    creators = filtered.take(6),
                    onSelectCreator = onOpenCreatorProfile,
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 96.dp)
                )
            }
        }
    }
}

@Composable
private fun FriendsNearYouRadar(
    creators: List<CreatorProfile>,
    onSelectCreator: (CreatorProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_pulse"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val boxW = maxWidth
                val boxH = maxHeight

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = minOf(size.width, size.height) * 0.44f
                    listOf(0.32f, 0.58f, 0.84f, 1.05f).forEach { factor ->
                        drawCircle(
                            color = BorderHairline,
                            radius = maxR * factor * pulse,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.8f)
                        )
                    }
                }

                // Center user avatar
                CreatorAvatarBadge(
                    name = "Aarav Sharma",
                    accentColor = SkyPrimary,
                    size = 54.dp,
                    isOnline = true,
                    modifier = Modifier.align(Alignment.Center)
                )

                // Orbiting nearby creator nodes
                val angles = listOf(0.4f, 1.6f, 2.7f, 3.8f, 4.9f, 5.7f)
                val radii = listOf(0.28f, 0.36f, 0.31f, 0.38f, 0.29f, 0.34f)
                creators.forEachIndexed { idx, creator ->
                    val angle = angles.getOrElse(idx) { idx * 1.1f }
                    val rad = radii.getOrElse(idx) { 0.32f }
                    val offsetX = (cos(angle) * rad * boxW.value).dp
                    val offsetY = (sin(angle) * rad * boxH.value).dp

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(x = offsetX, y = offsetY)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCreator(creator) }
                            .padding(4.dp)
                    ) {
                        CreatorAvatarBadge(
                            name = creator.name,
                            accentColor = Color(creator.avatarColorHex),
                            hairColor = Color(creator.hairColorHex),
                            size = 44.dp,
                            isOnline = creator.isOnline
                        )
                        Surface(
                            color = SurfaceWhite,
                            shape = CircleShape,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = creator.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSlate,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tap any nearby creator to chat",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSlate
                )
                Text(
                    text = "Meet scientists and 3D artists near you",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }
        }
    }
}
