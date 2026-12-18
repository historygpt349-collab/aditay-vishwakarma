package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoScienceRepository
import com.example.model.*
import com.example.network.PollinationsAiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.max

@Immutable
data class BlenderPipelineProgress(
    val isActive: Boolean = false,
    val stageText: String = "",
    val progress: Float = 0f
)

@Immutable
data class ExplainerTarget(
    val id: String,
    val title: String,
    val description: String,
    val model3D: Model3DConfig,
    val steps: List<ExplainerStep>
)

@Immutable
data class LifeParticlesUiState(
    val isSignedIn: Boolean = false,
    val isGoogleSigningIn: Boolean = false,
    val isRefreshing: Boolean = false,
    val activeTab: MainTab = MainTab.HOME,
    val peopleSubTab: PeopleSubTab = PeopleSubTab.FRIENDS,
    val peopleSearchQuery: String = "",
    val discussSubTab: DiscussSubTab = DiscussSubTab.DIRECT_CHATS,
    val profileSubTab: ProfileSubTab = ProfileSubTab.POSTS,
    val activeCategory: String = "All",
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val user: ScienceUser = DemoScienceRepository.defaultUser,
    val creators: List<CreatorProfile> = DemoScienceRepository.creators,
    val posts: List<SciencePost> = DemoScienceRepository.initialPosts,
    val labPresets: List<Lab3DItem> = DemoScienceRepository.labPresets,
    val followedAuthors: Set<String> = setOf("Dr. Meera Nair", "Rohan Verma"),
    val savedPostIds: Set<String> = setOf("p1", "p3"),
    val directMessagesByPeer: Map<String, List<DirectMessage>> = DemoScienceRepository.initialDirectMessages,
    val activeDirectChatPeer: CreatorProfile? = null,
    val typingPeerId: String? = null,
    val selectedCreatorProfile: CreatorProfile? = null,
    val chatMessages: List<ChatMessage> = DemoScienceRepository.initialChatMessages,
    val isCommunityTyping: Boolean = false,
    val discussions: List<DiscussionThread> = DemoScienceRepository.initialDiscussions,
    val notifications: List<AppNotification> = DemoScienceRepository.initialNotifications,
    val hasUnreadNotifications: Boolean = true,
    val isSideAiOpen: Boolean = false,
    val useLivePollinations: Boolean = true,
    val isAiThinking: Boolean = false,
    val aiMessages: List<AiChatMessage> = DemoScienceRepository.initialAiMessages,
    val activeExplainerItem: ExplainerTarget? = null,
    val activeCommentPostId: String? = null,
    val isCreateSheetOpen: Boolean = false,
    val createMode: CreateMode = CreateMode.MEDIA,
    val blenderPipeline: BlenderPipelineProgress = BlenderPipelineProgress(),
    val imported3DModel: Model3DConfig? = null,
    val isAskModalOpen: Boolean = false,
    val isEditProfileOpen: Boolean = false,
    val isNotificationsOpen: Boolean = false,
    val lightboxImage: Pair<Uri?, String>? = null,
    val lightboxJwstTitle: String? = null,
    val toastMessage: String? = null
)

class LifeParticlesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LifeParticlesUiState())
    val uiState: StateFlow<LifeParticlesUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null

    fun signInWithGoogle() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleSigningIn = true) }
            delay(700)
            _uiState.update { it.copy(isGoogleSigningIn = false, isSignedIn = true) }
            showToast("Welcome back, ${_uiState.value.user.name}!")
        }
    }

    fun signInDemo() {
        _uiState.update { it.copy(isSignedIn = true) }
        showToast("Welcome back, ${_uiState.value.user.name}!")
    }

    fun signOut() {
        _uiState.update {
            it.copy(
                isSignedIn = false,
                activeTab = MainTab.HOME,
                activeDirectChatPeer = null,
                selectedCreatorProfile = null,
                isSideAiOpen = false
            )
        }
        showToast("Signed out")
    }

    fun switchTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                activeDirectChatPeer = null
            )
        }
    }

    fun setPeopleSubTab(subTab: PeopleSubTab) {
        _uiState.update { it.copy(peopleSubTab = subTab) }
    }

    fun updatePeopleSearch(query: String) {
        _uiState.update { it.copy(peopleSearchQuery = query) }
    }

    fun setDiscussSubTab(subTab: DiscussSubTab) {
        _uiState.update { it.copy(discussSubTab = subTab) }
    }

    fun setProfileSubTab(subTab: ProfileSubTab) {
        _uiState.update { it.copy(profileSubTab = subTab) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(activeCategory = category) }
    }

    fun toggleSearchBar() {
        _uiState.update { state ->
            val next = !state.isSearchVisible
            state.copy(
                isSearchVisible = next,
                activeTab = if (next) MainTab.HOME else state.activeTab,
                searchQuery = if (!next) "" else state.searchQuery
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, activeTab = MainTab.HOME) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "", isSearchVisible = false) }
    }

    fun triggerAnimatedRefresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(650)
            _uiState.update {
                LifeParticlesUiState(
                    isSignedIn = true,
                    activeTab = it.activeTab
                )
            }
            showToast("Demo refreshed & reset!")
        }
    }

    // ================= CREATOR PROFILE & 1-ON-1 DIRECT CHAT =================

    fun openCreatorProfileByName(authorName: String) {
        val creator = _uiState.value.creators.find { it.name == authorName } ?: return
        _uiState.update { it.copy(selectedCreatorProfile = creator) }
    }

    fun openCreatorProfile(creator: CreatorProfile) {
        _uiState.update { it.copy(selectedCreatorProfile = creator) }
    }

    fun closeCreatorProfile() {
        _uiState.update { it.copy(selectedCreatorProfile = null) }
    }

    fun openDirectChat(creator: CreatorProfile) {
        _uiState.update {
            it.copy(
                selectedCreatorProfile = null,
                activeDirectChatPeer = creator,
                activeTab = MainTab.DISCUSS,
                discussSubTab = DiscussSubTab.DIRECT_CHATS
            )
        }
    }

    fun closeDirectChat() {
        _uiState.update { it.copy(activeDirectChatPeer = null) }
    }

    fun sendDirectMessage(peer: CreatorProfile, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        val msg = DirectMessage(
            id = "dm_${System.currentTimeMillis()}",
            peerId = peer.id,
            isMe = true,
            text = clean,
            time = "Just now"
        )
        _uiState.update { state ->
            val currentList = state.directMessagesByPeer[peer.id].orEmpty()
            state.copy(
                directMessagesByPeer = state.directMessagesByPeer + (peer.id to (currentList + msg)),
                typingPeerId = peer.id
            )
        }

        viewModelScope.launch {
            delay(1150)
            val replyText = buildCreatorSmartReply(peer, clean)
            val reply = DirectMessage(
                id = "dm_rep_${System.currentTimeMillis()}",
                peerId = peer.id,
                isMe = false,
                text = replyText,
                time = "Just now"
            )
            _uiState.update { state ->
                val currentList = state.directMessagesByPeer[peer.id].orEmpty()
                state.copy(
                    directMessagesByPeer = state.directMessagesByPeer + (peer.id to (currentList + reply)),
                    typingPeerId = null
                )
            }
        }
    }

    fun sendDirectVoiceMessage(peer: CreatorProfile, duration: String, audioPath: String?) {
        val msg = DirectMessage(
            id = "dm_v_${System.currentTimeMillis()}",
            peerId = peer.id,
            isMe = true,
            text = "Voice Note",
            time = "Just now",
            isVoice = true,
            duration = duration,
            audioPath = audioPath
        )
        _uiState.update { state ->
            val currentList = state.directMessagesByPeer[peer.id].orEmpty()
            state.copy(
                directMessagesByPeer = state.directMessagesByPeer + (peer.id to (currentList + msg))
            )
        }
        showToast("Voice note sent to ${peer.name}!")
    }

    private fun buildCreatorSmartReply(peer: CreatorProfile, message: String): String {
        val low = message.lowercase()
        return when {
            "hi" in low || "hello" in low || "hey" in low ->
                "Hey Aarav! Glad you messaged — working on a new ${peer.badges.firstOrNull() ?: "Science"} model right now!"
            "3d" in low || "blend" in low || "model" in low ->
                "Yes! I can export the .blend & .glb file for you. Let's inspect it in the 3D Lab together!"
            else ->
                "Awesome point about \"$message\"! As a ${peer.role}, I'd love to collaborate with you on this in Life Particles."
        }
    }

    // ================= SIDE POLLINATIONS AI DRAWER =================

    fun openSideAi() {
        _uiState.update { it.copy(isSideAiOpen = true) }
    }

    fun closeSideAi() {
        _uiState.update { it.copy(isSideAiOpen = false) }
    }

    fun toggleLivePollinations() {
        val next = !_uiState.value.useLivePollinations
        _uiState.update { it.copy(useLivePollinations = next) }
        showToast(if (next) "Pollinations Live AI enabled" else "Fast Dummy AI mode enabled")
    }

    fun sendAiMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _uiState.value.isAiThinking) return

        val userMsg = AiChatMessage(
            id = "ai_u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean,
            time = "Just now"
        )
        _uiState.update {
            it.copy(
                aiMessages = it.aiMessages + userMsg,
                isAiThinking = true
            )
        }

        val useLive = _uiState.value.useLivePollinations
        viewModelScope.launch {
            val result = PollinationsAiService.askAi(clean, useLive)
            val botMsg = AiChatMessage(
                id = "ai_b_${System.currentTimeMillis()}",
                isUser = false,
                text = result.text,
                time = "Just now",
                sourceLabel = result.sourceLabel
            )
            _uiState.update {
                it.copy(
                    aiMessages = it.aiMessages + botMsg,
                    isAiThinking = false
                )
            }
        }
    }

    // ================= FEED & INTERACTIONS =================

    fun toggleLike(postId: String, forceLikeOnly: Boolean = false) {
        _uiState.update { state ->
            val updated = state.posts.map { post ->
                if (post.id == postId) {
                    if (forceLikeOnly && post.isLiked) post
                    else {
                        val nextLiked = if (forceLikeOnly) true else !post.isLiked
                        post.copy(
                            isLiked = nextLiked,
                            likes = post.likes + if (nextLiked) 1 else -1
                        )
                    }
                } else post
            }
            state.copy(posts = updated)
        }
    }

    fun toggleFollow(author: String) {
        val isFollowing = author in _uiState.value.followedAuthors
        _uiState.update { state ->
            val next = if (isFollowing) state.followedAuthors - author else state.followedAuthors + author
            state.copy(followedAuthors = next)
        }
        showToast(if (isFollowing) "Unfollowed $author" else "Following $author")
    }

    fun toggleSave(postId: String) {
        val isSaved = postId in _uiState.value.savedPostIds
        _uiState.update { state ->
            val next = if (isSaved) state.savedPostIds - postId else state.savedPostIds + postId
            state.copy(savedPostIds = next)
        }
        showToast(if (isSaved) "Removed from Saved" else "Saved to Profile!")
    }

    fun openComments(postId: String) {
        _uiState.update { it.copy(activeCommentPostId = postId) }
    }

    fun closeComments() {
        _uiState.update { it.copy(activeCommentPostId = null) }
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        val comment = CommentItem(
            id = "c_${System.currentTimeMillis()}",
            author = _uiState.value.user.name,
            text = text.trim()
        )
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) p.copy(comments = p.comments + comment) else p
                }
            )
        }
        showToast("Comment posted!")
    }

    fun addVoiceComment(postId: String, duration: String, audioPath: String?) {
        val comment = CommentItem(
            id = "vc_${System.currentTimeMillis()}",
            author = _uiState.value.user.name,
            text = "Voice Note ($duration)",
            isVoice = true,
            duration = duration,
            audioPath = audioPath
        )
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) p.copy(comments = p.comments + comment) else p
                }
            )
        }
        showToast("Voice comment posted!")
    }

    fun open3DExplainerFromPost(post: SciencePost) {
        val model = post.model3D ?: return
        val steps = post.explainerSteps.ifEmpty {
            listOf(ExplainerStep("3D Science Model", post.description))
        }
        _uiState.update {
            it.copy(
                activeExplainerItem = ExplainerTarget(
                    id = post.id,
                    title = post.title,
                    description = post.description,
                    model3D = model,
                    steps = steps
                )
            )
        }
    }

    fun open3DExplainerFromLab(item: Lab3DItem) {
        val steps = item.explainerSteps.ifEmpty {
            listOf(ExplainerStep("3D Science Model", item.description))
        }
        _uiState.update {
            it.copy(
                activeExplainerItem = ExplainerTarget(
                    id = item.id,
                    title = item.title,
                    description = item.description,
                    model3D = item.model3D,
                    steps = steps
                )
            )
        }
    }

    fun close3DExplainer() {
        _uiState.update { it.copy(activeExplainerItem = null) }
    }

    fun openCreateSheet(mode: CreateMode = CreateMode.MEDIA) {
        _uiState.update {
            it.copy(
                isCreateSheetOpen = true,
                createMode = mode,
                imported3DModel = null,
                blenderPipeline = BlenderPipelineProgress()
            )
        }
    }

    fun closeCreateSheet() {
        _uiState.update { it.copy(isCreateSheetOpen = false) }
    }

    fun clearImported3D() {
        _uiState.update { it.copy(imported3DModel = null, blenderPipeline = BlenderPipelineProgress()) }
    }

    fun handleUniversal3DImport(context: Context, uri: Uri) {
        viewModelScope.launch {
            val fileInfo = queryFileNameAndSize(context, uri)
            val fileName = fileInfo.first
            val sizeMb = String.format("%.2f", fileInfo.second / (1024f * 1024f))
            val ext = fileName.substringAfterLast('.', "").lowercase()

            if (ext == "blend" || ext == "fbx" || ext == "glb" || ext == "gltf" || ext.isBlank()) {
                val stages = listOf(
                    0.30f to "Blender Pipeline — Reading $fileName...",
                    0.68f to "Extracting Mesh & PBR Materials...",
                    1.0f to "Ready for 3D Studio!"
                )
                for ((prog, msg) in stages) {
                    _uiState.update {
                        it.copy(
                            blenderPipeline = BlenderPipelineProgress(
                                isActive = true,
                                stageText = msg,
                                progress = prog
                            )
                        )
                    }
                    delay(420)
                }
                _uiState.update {
                    it.copy(
                        imported3DModel = Model3DConfig(
                            preset = Model3DPreset.BLENDER_STUDIO,
                            label = "$fileName ($sizeMb MB)",
                            isBlender = true
                        )
                    )
                }
                delay(450)
                _uiState.update { it.copy(blenderPipeline = BlenderPipelineProgress(isActive = false)) }
                showToast("Blender scene ready in 3D!")
            } else if (ext == "obj") {
                val mesh = withContext(Dispatchers.IO) { parseObjFile(context, uri, fileName) }
                _uiState.update {
                    it.copy(
                        imported3DModel = Model3DConfig(
                            preset = if (mesh != null) Model3DPreset.CUSTOM_MESH else Model3DPreset.BLENDER_STUDIO,
                            label = "$fileName ($sizeMb MB)",
                            isBlender = false,
                            customMesh = mesh
                        )
                    )
                }
                showToast("OBJ 3D model loaded!")
            } else {
                _uiState.update {
                    it.copy(
                        imported3DModel = Model3DConfig(
                            preset = Model3DPreset.BLENDER_STUDIO,
                            label = "$fileName ($sizeMb MB)",
                            isBlender = true
                        )
                    )
                }
                showToast("${ext.uppercase()} 3D model loaded!")
            }
        }
    }

    private fun queryFileNameAndSize(context: Context, uri: Uri): Pair<String, Long> {
        var name = "science_model.blend"
        var size = 2_400_000L
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx).coerceAtLeast(1024L)
                }
            }
        } catch (_: Exception) {}
        return name to size
    }

    private fun parseObjFile(context: Context, uri: Uri, fileName: String): CustomMeshData? {
        return try {
            val vertices = mutableListOf<Vec3>()
            val triangles = mutableListOf<CustomTriangle>()
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).useLines { lines ->
                    lines.forEach { raw ->
                        val line = raw.trim()
                        if (line.startsWith("v ")) {
                            val parts = line.split(Regex("\\s+"))
                            if (parts.size >= 4) {
                                val x = parts[1].toFloatOrNull() ?: 0f
                                val y = parts[2].toFloatOrNull() ?: 0f
                                val z = parts[3].toFloatOrNull() ?: 0f
                                vertices.add(Vec3(x, y, z))
                            }
                        } else if (line.startsWith("f ")) {
                            val parts = line.split(Regex("\\s+")).drop(1)
                            val indices = parts.mapNotNull { token ->
                                token.substringBefore('/').toIntOrNull()?.let { idx ->
                                    if (idx > 0) idx - 1 else vertices.size + idx
                                }
                            }
                            if (indices.size >= 3) {
                                for (i in 1 until indices.size - 1) {
                                    val a = vertices.getOrNull(indices[0])
                                    val b = vertices.getOrNull(indices[i])
                                    val c = vertices.getOrNull(indices[i + 1])
                                    if (a != null && b != null && c != null) {
                                        triangles.add(CustomTriangle(a, b, c))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (vertices.isEmpty() || triangles.isEmpty()) return null
            val minX = vertices.minOf { it.x }
            val maxX = vertices.maxOf { it.x }
            val minY = vertices.minOf { it.y }
            val maxY = vertices.maxOf { it.y }
            val minZ = vertices.minOf { it.z }
            val maxZ = vertices.maxOf { it.z }
            val cx = (minX + maxX) / 2f
            val cy = (minY + maxY) / 2f
            val cz = (minZ + maxZ) / 2f
            val maxDim = max(maxX - minX, max(maxY - minY, maxZ - minZ)).coerceAtLeast(0.001f)
            val scale = 2.2f / maxDim
            val normTris = triangles.map { t ->
                CustomTriangle(
                    Vec3((t.v1.x - cx) * scale, (t.v1.y - cy) * scale, (t.v1.z - cz) * scale),
                    Vec3((t.v2.x - cx) * scale, (t.v2.y - cy) * scale, (t.v2.z - cz) * scale),
                    Vec3((t.v3.x - cx) * scale, (t.v3.y - cy) * scale, (t.v3.z - cz) * scale)
                )
            }
            CustomMeshData(normTris, fileName)
        } catch (_: Exception) {
            null
        }
    }

    fun publishPost(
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
    ) {
        val state = _uiState.value
        val postType = when (mode) {
            CreateMode.MODEL_3D -> PostType.MODEL_3D
            CreateMode.EXPERIMENT -> PostType.EXPERIMENT
            CreateMode.DISCOVERY -> PostType.DISCOVERY
            CreateMode.MEDIA -> PostType.PHOTO
        }

        val modelConfig = if (mode == CreateMode.MODEL_3D) {
            state.imported3DModel ?: Model3DConfig(
                preset = selectedPreset,
                label = selectedPreset.badgeLabel,
                isBlender = selectedPreset == Model3DPreset.BLENDER_STUDIO
            )
        } else null

        val parsedSteps = if (mode == CreateMode.MODEL_3D) {
            explainerStepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.mapIndexed { i, line ->
                ExplainerStep("Step ${i + 1}", line)
            }.ifEmpty { listOf(ExplainerStep(title.trim(), description.trim())) }
        } else emptyList()

        val expDetails = if (mode == CreateMode.EXPERIMENT) {
            ExperimentDetails(
                materials = expMaterials.ifBlank { "Student lab materials" },
                steps = expSteps.ifBlank { "Follow standard lab procedure." },
                result = expResult.ifBlank { "Clear scientific observation." }
            )
        } else null

        val newPost = SciencePost(
            id = "p_${System.currentTimeMillis()}",
            type = postType,
            authorId = "self",
            author = state.user.name,
            handle = state.user.handle,
            avatar = state.user.avatar,
            time = "Just now",
            category = category,
            title = title.trim(),
            description = description.trim(),
            model3D = modelConfig,
            explainerSteps = parsedSteps,
            experiment = expDetails,
            mediaUri = if (mode == CreateMode.MEDIA) mediaUri else null,
            isVideoMedia = if (mode == CreateMode.MEDIA) isVideoMedia else false,
            discoverySource = if (mode == CreateMode.DISCOVERY) discoverySource.ifBlank { "Science Journal" } else null,
            likes = 1,
            isLiked = true
        )

        _uiState.update {
            it.copy(
                posts = listOf(newPost) + it.posts,
                activeCategory = "All",
                isCreateSheetOpen = false,
                activeTab = MainTab.HOME,
                imported3DModel = null
            )
        }
        showToast("Published to Feed & 3D Lab!")
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val userMsg = ChatMessage(
            id = "m_${System.currentTimeMillis()}",
            sender = _uiState.value.user.name,
            avatar = _uiState.value.user.avatar,
            isMe = true,
            time = "Just now",
            text = clean
        )
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                isCommunityTyping = true
            )
        }
        viewModelScope.launch {
            delay(1200)
            val reply = ChatMessage(
                id = "m_rep_${System.currentTimeMillis()}",
                sender = "Dr. Meera Nair",
                avatar = "MN",
                isMe = false,
                time = "Just now",
                text = "Awesome point! Feel free to attach a 3D model or ask Particle AI on the side!"
            )
            _uiState.update {
                it.copy(
                    chatMessages = it.chatMessages + reply,
                    isCommunityTyping = false
                )
            }
        }
    }

    fun sendVoiceChatMessage(duration: String, audioPath: String?) {
        val msg = ChatMessage(
            id = "vm_${System.currentTimeMillis()}",
            sender = _uiState.value.user.name,
            avatar = _uiState.value.user.avatar,
            isMe = true,
            time = "Just now",
            isVoice = true,
            duration = duration,
            label = "Voice Note",
            audioPath = audioPath
        )
        _uiState.update { it.copy(chatMessages = it.chatMessages + msg) }
        showToast("Voice note sent!")
    }

    fun toggleUpvote(threadId: String) {
        _uiState.update { state ->
            state.copy(
                discussions = state.discussions.map { d ->
                    if (d.id == threadId) {
                        val next = !d.isUpvoted
                        d.copy(isUpvoted = next, upvotes = d.upvotes + if (next) 1 else -1)
                    } else d
                }
            )
        }
    }

    fun addDiscussionReply(threadId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val reply = DiscussionReply(
            id = "r_${System.currentTimeMillis()}",
            author = _uiState.value.user.name,
            text = clean
        )
        _uiState.update { state ->
            state.copy(
                discussions = state.discussions.map { d ->
                    if (d.id == threadId) d.copy(replies = d.replies + reply) else d
                }
            )
        }
        showToast("Answer posted!")
    }

    fun openAskModal() { _uiState.update { it.copy(isAskModalOpen = true) } }
    fun closeAskModal() { _uiState.update { it.copy(isAskModalOpen = false) } }

    fun submitQuestion(title: String, tag: String, body: String) {
        val newThread = DiscussionThread(
            id = "d_${System.currentTimeMillis()}",
            author = _uiState.value.user.name,
            tag = tag,
            time = "Just now",
            title = title.trim(),
            body = body.trim(),
            upvotes = 1,
            isUpvoted = true
        )
        _uiState.update {
            it.copy(
                discussions = listOf(newThread) + it.discussions,
                isAskModalOpen = false
            )
        }
        showToast("Question posted!")
    }

    fun openEditProfile() { _uiState.update { it.copy(isEditProfileOpen = true) } }
    fun closeEditProfile() { _uiState.update { it.copy(isEditProfileOpen = false) } }

    fun saveProfile(name: String, handle: String, bio: String) {
        val oldName = _uiState.value.user.name
        val cleanName = name.trim().ifBlank { oldName }
        val cleanHandle = handle.trim().ifBlank { _uiState.value.user.handle }
        val cleanBio = bio.trim()
        val avatar = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "LP" }

        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    name = cleanName,
                    handle = cleanHandle,
                    bio = cleanBio,
                    avatar = avatar
                ),
                posts = state.posts.map { p ->
                    if (p.author == oldName) p.copy(author = cleanName, handle = cleanHandle, avatar = avatar) else p
                },
                isEditProfileOpen = false
            )
        }
        showToast("Profile updated!")
    }

    fun openNotifications() {
        _uiState.update { it.copy(isNotificationsOpen = true, hasUnreadNotifications = false) }
    }

    fun closeNotifications() {
        _uiState.update { it.copy(isNotificationsOpen = false) }
    }

    fun openImageLightbox(uri: Uri, title: String) {
        _uiState.update { it.copy(lightboxImage = uri to title, lightboxJwstTitle = null) }
    }

    fun openJwstLightbox(title: String) {
        _uiState.update { it.copy(lightboxJwstTitle = title, lightboxImage = null) }
    }

    fun closeLightbox() {
        _uiState.update { it.copy(lightboxImage = null, lightboxJwstTitle = null) }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2400)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
