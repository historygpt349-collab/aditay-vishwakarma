package com.example.model

import android.net.Uri
import androidx.compose.runtime.Immutable

enum class MainTab(val index: Int, val label: String) {
    HOME(0, "Home"),
    LAB_3D(1, "3D Lab"),
    PEOPLE(2, "People"),
    DISCUSS(3, "Chats"),
    PROFILE(4, "Profile")
}

enum class PeopleSubTab {
    FRIENDS, FOLLOWERS, NEAR_YOU
}

enum class DiscussSubTab {
    DIRECT_CHATS, LIVE_ROOM, QA
}

enum class ProfileSubTab {
    POSTS, LAB_3D, SAVED
}

enum class CreateMode {
    MEDIA, MODEL_3D, EXPERIMENT, DISCOVERY
}

enum class PostType {
    MODEL_3D, EXPERIMENT, PHOTO, DISCOVERY
}

enum class Model3DPreset(val displayName: String, val badgeLabel: String) {
    ATOM("Carbon-12 Atom (Bohr Model)", "Carbon-12 Atom"),
    DNA("DNA Double Helix", "DNA Double Helix"),
    H2O("Water Molecule (H2O)", "H2O Molecule"),
    SOLAR("Mini Solar System", "Mini Solar System"),
    NACL("NaCl Crystal Lattice", "NaCl Lattice"),
    BLENDER_STUDIO("Blender Studio Sci-Fi Knot", "studio_knot.blend (2.4 MB)"),
    CUSTOM_MESH("Custom Imported 3D Mesh", "Imported 3D")
}

@Immutable
data class Vec3(val x: Float, val y: Float, val z: Float)

@Immutable
data class CustomTriangle(
    val v1: Vec3,
    val v2: Vec3,
    val v3: Vec3
)

@Immutable
data class CustomMeshData(
    val triangles: List<CustomTriangle>,
    val fileName: String
)

@Immutable
data class Model3DConfig(
    val preset: Model3DPreset,
    val label: String,
    val isBlender: Boolean = false,
    val customMesh: CustomMeshData? = null
)

@Immutable
data class ExplainerStep(
    val title: String,
    val description: String
)

@Immutable
data class ExperimentDetails(
    val materials: String,
    val steps: String,
    val result: String
)

@Immutable
data class CommentItem(
    val id: String,
    val author: String,
    val text: String,
    val isVoice: Boolean = false,
    val duration: String = "0:04",
    val audioPath: String? = null
)

@Immutable
data class SciencePost(
    val id: String,
    val type: PostType,
    val authorId: String,
    val author: String,
    val handle: String,
    val avatar: String,
    val time: String,
    val category: String,
    val title: String,
    val description: String,
    val model3D: Model3DConfig? = null,
    val explainerSteps: List<ExplainerStep> = emptyList(),
    val experiment: ExperimentDetails? = null,
    val hasJwstIllustration: Boolean = false,
    val mediaUri: Uri? = null,
    val isVideoMedia: Boolean = false,
    val discoverySource: String? = null,
    val likes: Int,
    val isLiked: Boolean,
    val comments: List<CommentItem> = emptyList()
)

@Immutable
data class Lab3DItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val model3D: Model3DConfig,
    val explainerSteps: List<ExplainerStep>
)

@Immutable
data class CreatorProfile(
    val id: String,
    val name: String,
    val handle: String,
    val role: String,
    val bio: String,
    val avatarColorHex: Long,
    val hairColorHex: Long,
    val isOnline: Boolean,
    val distanceLabel: String,
    val followersCount: Int,
    val postsCount: Int,
    val badges: List<String>
)

@Immutable
data class DirectMessage(
    val id: String,
    val peerId: String,
    val isMe: Boolean,
    val text: String,
    val time: String,
    val isVoice: Boolean = false,
    val duration: String = "0:04",
    val audioPath: String? = null
)

@Immutable
data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val time: String,
    val sourceLabel: String = ""
)

@Immutable
data class ChatMessage(
    val id: String,
    val sender: String,
    val avatar: String,
    val isMe: Boolean,
    val time: String,
    val isVoice: Boolean = false,
    val text: String = "",
    val duration: String = "0:05",
    val label: String = "Voice Note",
    val audioPath: String? = null
)

@Immutable
data class DiscussionReply(
    val id: String,
    val author: String,
    val text: String
)

@Immutable
data class DiscussionThread(
    val id: String,
    val author: String,
    val tag: String,
    val time: String,
    val title: String,
    val body: String,
    val upvotes: Int,
    val isUpvoted: Boolean,
    val replies: List<DiscussionReply> = emptyList()
)

@Immutable
data class ScienceUser(
    val name: String,
    val handle: String,
    val avatar: String,
    val bio: String,
    val badges: List<String>,
    val followers: Int,
    val following: Int
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val actorName: String,
    val isHighlight: Boolean = false
)
