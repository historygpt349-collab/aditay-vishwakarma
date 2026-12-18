package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CreateMode
import com.example.model.MainTab
import com.example.ui.components.AnimatedAtomLogo
import com.example.ui.components.VoiceAudioManager
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.LifeParticlesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            LifeParticlesTheme {
                LifeParticlesApp()
            }
        }
    }
}

@Composable
fun LifeParticlesApp(
    viewModel: LifeParticlesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val audioManager = remember(context) { VoiceAudioManager(context) }

    DisposableEffect(audioManager) {
        onDispose {
            audioManager.stopPlayback()
            audioManager.cancelRecording()
        }
    }

    fun sharePostTitle(title: String) {
        val shareText = "Explore \"$title\" on Life Particles — The Science Universe!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share Science Post"))
        } catch (_: Exception) {
            viewModel.showToast("Share ready: $title")
        }
    }

    fun messageAuthorByName(authorName: String) {
        val creator = state.creators.find { it.name == authorName }
        if (creator != null) {
            viewModel.openDirectChat(creator)
        } else {
            viewModel.showToast("Cannot message your own account")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        AnimatedContent(
            targetState = state.isSignedIn,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 8 }) togetherWith
                        (fadeOut(tween(280)) + slideOutVertically(tween(280)) { -it / 4 })
                } else {
                    (fadeIn(tween(320)) + slideInVertically(tween(320)) { -it / 6 }) togetherWith
                        fadeOut(tween(260))
                }
            },
            label = "auth_gate"
        ) { signedIn ->
            if (!signedIn) {
                SignInScreen(
                    isGoogleSigningIn = state.isGoogleSigningIn,
                    onGoogleSignIn = { viewModel.signInWithGoogle() },
                    onDemoSignIn = { viewModel.signInDemo() }
                )
            } else {
                // Back button handling
                BackHandler(
                    enabled = state.isSideAiOpen ||
                        state.activeDirectChatPeer != null ||
                        state.isSearchVisible ||
                        state.activeTab != MainTab.HOME
                ) {
                    when {
                        state.isSideAiOpen -> viewModel.closeSideAi()
                        state.activeDirectChatPeer != null -> viewModel.closeDirectChat()
                        state.isSearchVisible -> viewModel.clearSearch()
                        else -> viewModel.switchTab(MainTab.HOME)
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideScreen = maxWidth >= 700.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isWideScreen) {
                            WideNavigationRail(
                                activeTab = state.activeTab,
                                onSelectTab = viewModel::switchTab,
                                onOpenCreate = { viewModel.openCreateSheet(CreateMode.MEDIA) }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (isWideScreen) Modifier.widthIn(max = 640.dp).align(Alignment.TopCenter)
                                        else Modifier
                                    )
                            ) {
                                // Sticky Crisp UI8 Top Bar
                                TopAppHeader(
                                    isRefreshing = state.isRefreshing,
                                    hasUnreadNotifications = state.hasUnreadNotifications,
                                    onBrandClick = { viewModel.switchTab(MainTab.HOME) },
                                    onCreateClick = { viewModel.openCreateSheet(CreateMode.MEDIA) },
                                    onSearchClick = viewModel::toggleSearchBar,
                                    onRefreshClick = viewModel::triggerAnimatedRefresh,
                                    onNotificationsClick = viewModel::openNotifications
                                )

                                // Collapsible Quick Search Bar
                                AnimatedVisibility(visible = state.isSearchVisible) {
                                    Surface(
                                        color = SurfaceWhite,
                                        border = BorderStroke(1.dp, BorderHairline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = state.searchQuery,
                                                onValueChange = viewModel::updateSearchQuery,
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
                                                        text = "Search 3D models, .blend, physics...",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SlateSubtle
                                                    )
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                textStyle = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("global_search_input")
                                            )
                                            TextButton(onClick = viewModel::clearSearch) {
                                                Text("Close", color = SlateBody)
                                            }
                                        }
                                    }
                                }

                                // Main Directional Animated Content
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    AnimatedContent(
                                        targetState = state.activeTab,
                                        transitionSpec = {
                                            val forward = targetState.index >= initialState.index
                                            val enterOffset: (Int) -> Int = { if (forward) it / 8 else -it / 8 }
                                            val exitOffset: (Int) -> Int = { if (forward) -it / 10 else it / 10 }
                                            (fadeIn(tween(240)) + slideInHorizontally(tween(260), enterOffset)) togetherWith
                                                (fadeOut(tween(180)) + slideOutHorizontally(tween(200), exitOffset))
                                        },
                                        label = "main_tab_transition"
                                    ) { tab ->
                                        when (tab) {
                                            MainTab.HOME -> HomeFeedScreen(
                                                user = state.user,
                                                posts = state.posts,
                                                activeCategory = state.activeCategory,
                                                searchQuery = state.searchQuery,
                                                followedAuthors = state.followedAuthors,
                                                savedPostIds = state.savedPostIds,
                                                isRefreshing = state.isRefreshing,
                                                onSelectCategory = viewModel::setCategory,
                                                onAuthorClick = viewModel::openCreatorProfileByName,
                                                onMessageAuthorClick = ::messageAuthorByName,
                                                onToggleLike = { id -> viewModel.toggleLike(id, false) },
                                                onDoubleTapLike = { id -> viewModel.toggleLike(id, true) },
                                                onToggleFollow = viewModel::toggleFollow,
                                                onToggleSave = viewModel::toggleSave,
                                                onOpenComments = viewModel::openComments,
                                                onSharePost = ::sharePostTitle,
                                                onExplore3D = viewModel::open3DExplainerFromPost,
                                                onOpenImageLightbox = viewModel::openImageLightbox,
                                                onOpenJwstLightbox = viewModel::openJwstLightbox,
                                                onOpenCreate = { viewModel.openCreateSheet(CreateMode.MEDIA) },
                                                onOpenSideAi = viewModel::openSideAi,
                                                onOpenProfileTab = { viewModel.switchTab(MainTab.PROFILE) },
                                                onFeedbackToast = viewModel::showToast
                                            )

                                            MainTab.LAB_3D -> Lab3DScreen(
                                                posts = state.posts,
                                                labPresets = state.labPresets,
                                                onUploadBlenderClick = { viewModel.openCreateSheet(CreateMode.MODEL_3D) },
                                                onLaunchPost3D = viewModel::open3DExplainerFromPost,
                                                onLaunchPreset3D = viewModel::open3DExplainerFromLab
                                            )

                                            MainTab.PEOPLE -> PeopleScreen(
                                                creators = state.creators,
                                                subTab = state.peopleSubTab,
                                                searchQuery = state.peopleSearchQuery,
                                                followedAuthors = state.followedAuthors,
                                                onSelectSubTab = viewModel::setPeopleSubTab,
                                                onSearchChange = viewModel::updatePeopleSearch,
                                                onOpenCreatorProfile = viewModel::openCreatorProfile,
                                                onMessageCreator = viewModel::openDirectChat,
                                                onToggleFollow = viewModel::toggleFollow
                                            )

                                            MainTab.DISCUSS -> DiscussScreen(
                                                subTab = state.discussSubTab,
                                                creators = state.creators,
                                                directMessagesByPeer = state.directMessagesByPeer,
                                                activeDirectChatPeer = state.activeDirectChatPeer,
                                                typingPeerId = state.typingPeerId,
                                                chatMessages = state.chatMessages,
                                                isCommunityTyping = state.isCommunityTyping,
                                                discussions = state.discussions,
                                                audioManager = audioManager,
                                                onSelectSubTab = viewModel::setDiscussSubTab,
                                                onOpenDirectChat = viewModel::openDirectChat,
                                                onCloseDirectChat = viewModel::closeDirectChat,
                                                onSendDirectMessage = viewModel::sendDirectMessage,
                                                onSendDirectVoiceMessage = viewModel::sendDirectVoiceMessage,
                                                onSendChatMessage = viewModel::sendChatMessage,
                                                onSendVoiceChatMessage = viewModel::sendVoiceChatMessage,
                                                onToggleUpvote = viewModel::toggleUpvote,
                                                onAddReply = viewModel::addDiscussionReply,
                                                onOpenAskModal = viewModel::openAskModal,
                                                onToast = viewModel::showToast
                                            )

                                            MainTab.PROFILE -> ProfileScreen(
                                                user = state.user,
                                                posts = state.posts,
                                                profileSubTab = state.profileSubTab,
                                                followedAuthors = state.followedAuthors,
                                                savedPostIds = state.savedPostIds,
                                                onSelectSubTab = viewModel::setProfileSubTab,
                                                onSignOut = viewModel::signOut,
                                                onOpenEditProfile = viewModel::openEditProfile,
                                                onAuthorClick = viewModel::openCreatorProfileByName,
                                                onMessageAuthorClick = ::messageAuthorByName,
                                                onToggleLike = { id -> viewModel.toggleLike(id, false) },
                                                onDoubleTapLike = { id -> viewModel.toggleLike(id, true) },
                                                onToggleFollow = viewModel::toggleFollow,
                                                onToggleSave = viewModel::toggleSave,
                                                onOpenComments = viewModel::openComments,
                                                onSharePost = ::sharePostTitle,
                                                onExplore3D = viewModel::open3DExplainerFromPost,
                                                onOpenImageLightbox = viewModel::openImageLightbox,
                                                onOpenJwstLightbox = viewModel::openJwstLightbox,
                                                onFeedbackToast = viewModel::showToast
                                            )
                                        }
                                    }
                                }
                            }

                            // Handheld UI8 Minimal 5-Icon Bottom Navigation Bar
                            if (!isWideScreen) {
                                Ui8BottomNavBar(
                                    activeTab = state.activeTab,
                                    onSelectTab = viewModel::switchTab,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }

                            // Side Pollinations AI Quick-Dock Pill (always accessible on right edge)
                            androidx.compose.animation.AnimatedVisibility(
                                visible = !state.isSideAiOpen,
                                enter = fadeIn() + slideInHorizontally { it },
                                exit = fadeOut() + slideOutHorizontally { it },
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(top = 64.dp)
                            ) {
                                SideAiQuickPill(onClick = viewModel::openSideAi)
                            }
                        }
                    }
                }
            }
        }

        // Slide-In Side Pollinations AI Drawer
        if (state.isSignedIn) {
            SideAiDrawerOverlay(
                isOpen = state.isSideAiOpen,
                messages = state.aiMessages,
                isThinking = state.isAiThinking,
                useLivePollinations = state.useLivePollinations,
                onToggleLiveMode = viewModel::toggleLivePollinations,
                onSendPrompt = viewModel::sendAiMessage,
                onDismiss = viewModel::closeSideAi
            )
        }

        // Floating Toast Banner
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianDark,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = state.toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        // ================= MODALS & SHEETS =================
        state.selectedCreatorProfile?.let { creator ->
            CreatorProfileBottomSheet(
                creator = creator,
                creatorPosts = state.posts.filter { it.author == creator.name },
                isFollowing = creator.name in state.followedAuthors,
                onDismiss = viewModel::closeCreatorProfile,
                onToggleFollow = { viewModel.toggleFollow(creator.name) },
                onMessageClick = { viewModel.openDirectChat(creator) },
                onExplore3D = viewModel::open3DExplainerFromPost
            )
        }

        state.activeExplainerItem?.let { target ->
            Fullscreen3DExplainerDialog(
                target = target,
                onDismiss = viewModel::close3DExplainer,
                onFeedbackToast = viewModel::showToast
            )
        }

        if (state.isCreateSheetOpen) {
            CreatePostBottomSheet(
                initialMode = state.createMode,
                blenderPipeline = state.blenderPipeline,
                imported3DModel = state.imported3DModel,
                onDismiss = viewModel::closeCreateSheet,
                onImport3DFile = { uri -> viewModel.handleUniversal3DImport(context, uri) },
                onClearImported3D = viewModel::clearImported3D,
                onPublish = viewModel::publishPost,
                onToast = viewModel::showToast
            )
        }

        state.activeCommentPostId?.let { postId ->
            val targetPost = state.posts.find { it.id == postId }
            if (targetPost != null) {
                CommentsBottomSheet(
                    post = targetPost,
                    audioManager = audioManager,
                    onDismiss = viewModel::closeComments,
                    onPostComment = { text -> viewModel.addComment(postId, text) },
                    onPostVoiceComment = { dur, path -> viewModel.addVoiceComment(postId, dur, path) },
                    onToast = viewModel::showToast
                )
            }
        }

        if (state.isAskModalOpen) {
            AskQuestionBottomSheet(
                onDismiss = viewModel::closeAskModal,
                onSubmitQuestion = viewModel::submitQuestion,
                onToast = viewModel::showToast
            )
        }

        if (state.isEditProfileOpen) {
            EditProfileBottomSheet(
                user = state.user,
                onDismiss = viewModel::closeEditProfile,
                onSave = viewModel::saveProfile
            )
        }

        if (state.isNotificationsOpen) {
            NotificationsDialog(
                notifications = state.notifications,
                onDismiss = viewModel::closeNotifications
            )
        }

        if (state.lightboxImage != null || state.lightboxJwstTitle != null) {
            ImageLightboxDialog(
                imageUri = state.lightboxImage?.first,
                jwstTitle = state.lightboxJwstTitle,
                title = state.lightboxImage?.second ?: state.lightboxJwstTitle ?: "Image Viewer",
                onDismiss = viewModel::closeLightbox
            )
        }
    }
}

@Composable
private fun TopAppHeader(
    isRefreshing: Boolean,
    hasUnreadNotifications: Boolean,
    onBrandClick: () -> Unit,
    onCreateClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    val spinTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinDeg by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)),
        label = "refresh_angle"
    )

    Surface(
        color = SurfaceWhite,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onBrandClick)
                        .padding(end = 6.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SkyContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedAtomLogo(
                                modifier = Modifier.size(21.dp),
                                tint = SkyPrimary,
                                animateRotation = false
                            )
                        }
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSlate
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyPrimary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onCreateClick,
                        modifier = Modifier.testTag("top_create_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = stringResource(R.string.cd_create_post),
                            tint = SkyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("top_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = SlateBody,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = onRefreshClick,
                        modifier = Modifier.testTag("top_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh),
                            tint = SlateBody,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer(rotationZ = if (isRefreshing) spinDeg else 0f)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("top_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = SlateBody,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 11.dp, end = 11.dp)
                                    .size(8.dp)
                                    .background(SkyPrimary, CircleShape)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
        }
    }
}

@Composable
private fun Ui8BottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillSlot by animateFloatAsState(
        targetValue = activeTab.index.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.74f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ui8_nav_pill"
    )

    Surface(
        color = SurfaceWhite.copy(alpha = 0.98f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            val slotWidth = maxWidth / 5f

            // Subtle UI8 top pill highlight
            Box(
                modifier = Modifier
                    .offset(x = slotWidth * pillSlot)
                    .width(slotWidth)
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SkyContainer)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavSlot(
                    label = stringResource(R.string.nav_home),
                    selected = activeTab == MainTab.HOME,
                    activeIcon = Icons.Filled.Home,
                    inactiveIcon = Icons.Outlined.Home,
                    onClick = { onSelectTab(MainTab.HOME) },
                    testTag = "nav_home_button",
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_lab3d),
                    selected = activeTab == MainTab.LAB_3D,
                    activeIcon = Icons.Filled.ViewInAr,
                    inactiveIcon = Icons.Outlined.ViewInAr,
                    onClick = { onSelectTab(MainTab.LAB_3D) },
                    testTag = "nav_lab3d_button",
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = "People",
                    selected = activeTab == MainTab.PEOPLE,
                    activeIcon = Icons.Filled.People,
                    inactiveIcon = Icons.Outlined.People,
                    onClick = { onSelectTab(MainTab.PEOPLE) },
                    testTag = "nav_people_button",
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = "Chats",
                    selected = activeTab == MainTab.DISCUSS,
                    activeIcon = Icons.Filled.ChatBubble,
                    inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                    onClick = { onSelectTab(MainTab.DISCUSS) },
                    testTag = "nav_discuss_button",
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_profile),
                    selected = activeTab == MainTab.PROFILE,
                    activeIcon = Icons.Filled.Person,
                    inactiveIcon = Icons.Outlined.Person,
                    onClick = { onSelectTab(MainTab.PROFILE) },
                    testTag = "nav_profile_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (selected) activeIcon else inactiveIcon,
            contentDescription = label,
            tint = if (selected) SkyPrimary else SlateMuted,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) SkyPrimary else SlateMuted
        )
    }
}

@Composable
private fun WideNavigationRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenCreate: () -> Unit
) {
    NavigationRail(
        containerColor = SurfaceWhite,
        header = {
            FloatingActionButton(
                onClick = onOpenCreate,
                containerColor = SkyPrimary,
                contentColor = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_create_post))
            }
        }
    ) {
        val items = listOf(
            Triple(MainTab.HOME, stringResource(R.string.nav_home), Icons.Filled.Home),
            Triple(MainTab.LAB_3D, stringResource(R.string.nav_lab3d), Icons.Filled.ViewInAr),
            Triple(MainTab.PEOPLE, "People", Icons.Filled.People),
            Triple(MainTab.DISCUSS, "Chats", Icons.Filled.ChatBubble),
            Triple(MainTab.PROFILE, stringResource(R.string.nav_profile), Icons.Filled.Person)
        )
        items.forEach { (tab, label, icon) ->
            NavigationRailItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
