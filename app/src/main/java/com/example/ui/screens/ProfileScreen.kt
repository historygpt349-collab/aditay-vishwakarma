package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.PostType
import com.example.model.ProfileSubTab
import com.example.model.SciencePost
import com.example.model.ScienceUser
import com.example.ui.components.CreatorAvatarBadge
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    user: ScienceUser,
    posts: List<SciencePost>,
    profileSubTab: ProfileSubTab,
    followedAuthors: Set<String>,
    savedPostIds: Set<String>,
    onSelectSubTab: (ProfileSubTab) -> Unit,
    onSignOut: () -> Unit,
    onOpenEditProfile: () -> Unit,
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
    onFeedbackToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val myPosts = posts.filter { it.author == user.name }
    val labPosts = posts.filter { it.type == PostType.MODEL_3D }
    val savedPosts = posts.filter { it.id in savedPostIds }

    val displayed = when (profileSubTab) {
        ProfileSubTab.POSTS -> myPosts
        ProfileSubTab.LAB_3D -> labPosts
        ProfileSubTab.SAVED -> savedPosts
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            color = RoseContainer,
                            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sign_out_button")
                        ) {
                            Text(
                                text = "Sign Out",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFBE123C),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }

                        Surface(
                            onClick = onOpenEditProfile,
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceSoft,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_profile_button")
                        ) {
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateBody,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    CreatorAvatarBadge(
                        name = user.name,
                        accentColor = SkyPrimary,
                        size = 82.dp,
                        isOnline = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkSlate
                    )
                    Text(
                        text = user.handle,
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyPrimary
                    )
                    Text(
                        text = user.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBody,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .padding(top = 6.dp)
                    )

                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        user.badges.forEach { badge ->
                            CategoryBadgePill(category = badge)
                        }
                    }

                    HorizontalDivider(
                        color = SurfaceMuted,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat("${myPosts.size}", "POSTS")
                        ProfileStat("${labPosts.size}", "3D LAB")
                        ProfileStat("${user.followers}", "FOLLOWERS")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        ProfileSubTab.POSTS to "My Posts",
                        ProfileSubTab.LAB_3D to "3D Lab",
                        ProfileSubTab.SAVED to "Saved"
                    )
                    tabs.forEach { (tab, label) ->
                        val selected = profileSubTab == tab
                        Surface(
                            onClick = { onSelectSubTab(tab) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SkyPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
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
        }

        if (displayed.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nothing saved here yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(28.dp)
                    )
                }
            }
        } else {
            items(displayed, key = { it.id }) { post ->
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

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = InkSlate
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted
        )
    }
}
