package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.*
import com.example.ui.components.CreatorAvatarBadge
import com.example.ui.components.VoiceAudioManager
import com.example.ui.components.WaveformBars
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DiscussScreen(
    subTab: DiscussSubTab,
    creators: List<CreatorProfile>,
    directMessagesByPeer: Map<String, List<DirectMessage>>,
    activeDirectChatPeer: CreatorProfile?,
    typingPeerId: String?,
    chatMessages: List<ChatMessage>,
    isCommunityTyping: Boolean,
    discussions: List<DiscussionThread>,
    audioManager: VoiceAudioManager,
    onSelectSubTab: (DiscussSubTab) -> Unit,
    onOpenDirectChat: (CreatorProfile) -> Unit,
    onCloseDirectChat: () -> Unit,
    onSendDirectMessage: (CreatorProfile, String) -> Unit,
    onSendDirectVoiceMessage: (CreatorProfile, String, String?) -> Unit,
    onSendChatMessage: (String) -> Unit,
    onSendVoiceChatMessage: (String, String?) -> Unit,
    onToggleUpvote: (String) -> Unit,
    onAddReply: (String, String) -> Unit,
    onOpenAskModal: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeDirectChatPeer != null) {
        DirectChatConversationView(
            peer = activeDirectChatPeer,
            messages = directMessagesByPeer[activeDirectChatPeer.id].orEmpty(),
            isPeerTyping = typingPeerId == activeDirectChatPeer.id,
            audioManager = audioManager,
            onBack = onCloseDirectChat,
            onSendMessage = { text -> onSendDirectMessage(activeDirectChatPeer, text) },
            onSendVoice = { dur, path -> onSendDirectVoiceMessage(activeDirectChatPeer, dur, path) },
            onToast = onToast,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                text = "Chats",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = InkSlate
            )
            Text(
                text = "Message any creator directly or join live science rooms",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
        }

        // 3-Way UI8 Segmented Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    DiscussSubTab.DIRECT_CHATS to "Messages",
                    DiscussSubTab.LIVE_ROOM to "Live Room",
                    DiscussSubTab.QA to "Q&A"
                )
                tabs.forEach { (tab, label) ->
                    val selected = tab == subTab
                    Surface(
                        onClick = { onSelectSubTab(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SkyPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("discuss_tab_${tab.name.lowercase()}")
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

        when (subTab) {
            DiscussSubTab.DIRECT_CHATS -> {
                DirectMessagesInbox(
                    creators = creators,
                    directMessagesByPeer = directMessagesByPeer,
                    onOpenChat = onOpenDirectChat,
                    modifier = Modifier.weight(1f)
                )
            }

            DiscussSubTab.LIVE_ROOM -> {
                LiveChatPanel(
                    messages = chatMessages,
                    isCommunityTyping = isCommunityTyping,
                    audioManager = audioManager,
                    onSendChatMessage = onSendChatMessage,
                    onSendVoiceChatMessage = onSendVoiceChatMessage,
                    onToast = onToast,
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 86.dp)
                )
            }

            DiscussSubTab.QA -> {
                QAThreadsPanel(
                    discussions = discussions,
                    onToggleUpvote = onToggleUpvote,
                    onAddReply = onAddReply,
                    onOpenAskModal = onOpenAskModal,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DirectMessagesInbox(
    creators: List<CreatorProfile>,
    directMessagesByPeer: Map<String, List<DirectMessage>>,
    onOpenChat: (CreatorProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(creators, key = { it.id }) { creator ->
            val thread = directMessagesByPeer[creator.id].orEmpty()
            val lastMsg = thread.lastOrNull()
            val preview = lastMsg?.let {
                if (it.isVoice) "Voice Note (${it.duration})" else it.text
            } ?: "Tap to start chatting with ${creator.name.substringBefore(" ")}"

            Surface(
                onClick = { onOpenChat(creator) },
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 1.dp,
                modifier = Modifier.testTag("dm_inbox_${creator.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CreatorAvatarBadge(
                        name = creator.name,
                        accentColor = Color(creator.avatarColorHex),
                        hairColor = Color(creator.hairColorHex),
                        size = 48.dp,
                        isOnline = creator.isOnline
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = creator.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lastMsg?.time ?: creator.distanceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateSubtle
                            )
                        }
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectChatConversationView(
    peer: CreatorProfile,
    messages: List<DirectMessage>,
    isPeerTyping: Boolean,
    audioManager: VoiceAudioManager,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendVoice: (String, String?) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var playingId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        audioManager.startRecording(granted)
        isRecording = true
        recordSeconds = 0
        if (!granted) onToast("Mic denied — using demo voice recorder")
    }

    LaunchedEffect(messages.size, isPeerTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            recordSeconds++
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceSoft)
            .padding(bottom = 78.dp)
    ) {
        // UI8 Direct Chat Top Bar ("Jared Haineman • Online" style)
        Surface(
            color = SurfaceWhite,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dm_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to messages",
                            tint = InkSlate
                        )
                    }
                    CreatorAvatarBadge(
                        name = peer.name,
                        accentColor = Color(peer.avatarColorHex),
                        hairColor = Color(peer.hairColorHex),
                        size = 40.dp,
                        isOnline = peer.isOnline
                    )
                    Column {
                        Text(
                            text = peer.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (peer.isOnline) "Online" else "Active recently",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (peer.isOnline) EmeraldAccent else SlateMuted
                        )
                    }
                }

                Row {
                    IconButton(onClick = { onToast("Starting video session with ${peer.name}...") }) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "Video call",
                            tint = InkSlate,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = { onToast("Calling ${peer.name}...") }) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Voice call",
                            tint = InkSlate,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderHairline)

        // Messages List (UI8 Emerald Green incoming + Crisp White outgoing bubbles)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Say hello to ${peer.name}! Ask about their ${peer.badges.firstOrNull() ?: "science"} work or 3D models.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isIncoming = !msg.isMe
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isIncoming) Alignment.Start else Alignment.End
                ) {
                    Surface(
                        color = if (isIncoming) EmeraldAccent else SurfaceWhite,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isIncoming) 4.dp else 18.dp,
                            bottomEnd = if (isIncoming) 18.dp else 4.dp
                        ),
                        border = if (isIncoming) null else BorderStroke(1.dp, BorderHairline),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 285.dp)
                    ) {
                        if (msg.isVoice) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (playingId == msg.id) {
                                            audioManager.stopPlayback()
                                            playingId = null
                                        } else {
                                            playingId = msg.id
                                            audioManager.playVoiceNote(msg.audioPath, scope) {
                                                playingId = null
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isIncoming) Color.White.copy(alpha = 0.25f) else SkyContainer)
                                ) {
                                    Icon(
                                        imageVector = if (playingId == msg.id) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "Play voice note",
                                        tint = if (isIncoming) Color.White else SkyPrimary
                                    )
                                }
                                Column {
                                    WaveformBars(
                                        isPlaying = playingId == msg.id,
                                        barColor = if (isIncoming) Color.White else SkyPrimary
                                    )
                                    Text(
                                        text = "Voice • ${msg.duration}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isIncoming) Color.White.copy(alpha = 0.9f) else SlateMuted
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isIncoming) Color.White else InkSlate,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                    Text(
                        text = msg.time,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateSubtle,
                        modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }

            if (isPeerTyping) {
                item {
                    TypingIndicatorRow(name = peer.name)
                }
            }
        }

        // Recording Bar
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
                    }) { Text("Cancel") }
                    Button(
                        onClick = {
                            val path = audioManager.stopRecording()
                            val dur = "0:${recordSeconds.coerceAtLeast(1).toString().padStart(2, '0')}"
                            isRecording = false
                            onSendVoice(dur, path)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                    ) { Text("Send") }
                }
            }
        }

        // Composer Bar
        if (!isRecording) {
            Surface(
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                            .clip(CircleShape)
                            .background(SkyContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Send voice note",
                            tint = SkyPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Type a message...",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateSubtle
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dm_input_field")
                    )

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SkyPrimary)
                            .testTag("dm_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveChatPanel(
    messages: List<ChatMessage>,
    isCommunityTyping: Boolean,
    audioManager: VoiceAudioManager,
    onSendChatMessage: (String) -> Unit,
    onSendVoiceChatMessage: (String, String?) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var isDictating by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        audioManager.startRecording(granted)
        isRecording = true
        recordSeconds = 0
        if (!granted) {
            onToast("Mic denied — using demo voice recorder")
        }
    }

    LaunchedEffect(messages.size, isCommunityTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            recordSeconds++
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSoft)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(EmeraldAccent, CircleShape)
                    )
                    Text(
                        text = "Global Science Room",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSlate
                    )
                }
                Text(
                    text = "42 Online • Voice Enabled",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted
                )
            }

            HorizontalDivider(color = SurfaceMuted)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .background(SurfaceSoft),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        msg = msg,
                        isPlaying = playingMessageId == msg.id,
                        onPlayToggle = {
                            if (playingMessageId == msg.id) {
                                audioManager.stopPlayback()
                                playingMessageId = null
                            } else {
                                playingMessageId = msg.id
                                audioManager.playVoiceNote(msg.audioPath, scope) {
                                    playingMessageId = null
                                }
                            }
                        }
                    )
                }

                if (isCommunityTyping) {
                    item {
                        TypingIndicatorRow(name = "Dr. Meera Nair")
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(RoseHeart, CircleShape)
                        )
                        val mins = recordSeconds / 60
                        val secs = recordSeconds % 60
                        Text(
                            text = "$mins:${secs.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFBE123C)
                        )
                        WaveformBars(
                            isPlaying = true,
                            barColor = RoseHeart,
                            barHeightMax = 16.dp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                audioManager.cancelRecording()
                                isRecording = false
                                onToast("Recording cancelled")
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = {
                                val path = audioManager.stopRecording()
                                val dur = "0:${recordSeconds.coerceAtLeast(1).toString().padStart(2, '0')}"
                                isRecording = false
                                onSendVoiceChatMessage(dur, path)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Send", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (!isRecording) {
                HorizontalDivider(color = BorderHairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWhite)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (!isDictating) {
                                isDictating = true
                                onToast("Listening (Demo Mic)...")
                                scope.launch {
                                    delay(1000)
                                    val sample = "Exploring quantum entanglement and 3D molecular orbitals!"
                                    inputText = if (inputText.isBlank()) sample else "$inputText $sample"
                                    isDictating = false
                                    onToast("Speech transcribed!")
                                }
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDictating) SkyPrimary else SurfaceSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.cd_mic),
                            tint = if (isDictating) Color.White else SlateBody,
                            modifier = Modifier.size(19.dp)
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
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = stringResource(R.string.cd_voice_note),
                            tint = SkyPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Message or dictate...",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateSubtle
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceSoft,
                            focusedBorderColor = SkyPrimary,
                            unfocusedBorderColor = BorderHairline
                        ),
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendChatMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyPrimary)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    msg: ChatMessage,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!msg.isMe) {
            CreatorAvatarBadge(
                name = msg.sender,
                accentColor = SkyPrimary,
                size = 30.dp,
                isOnline = true
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start
        ) {
            if (!msg.isMe) {
                Text(
                    text = msg.sender,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                    modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                )
            }

            Surface(
                color = if (msg.isMe) SkyPrimary else EmeraldAccent,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (msg.isMe) 18.dp else 4.dp,
                    bottomEnd = if (msg.isMe) 4.dp else 18.dp
                ),
                shadowElevation = 1.dp
            ) {
                if (msg.isVoice) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onPlayToggle,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play voice note",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            WaveformBars(
                                isPlaying = isPlaying,
                                barColor = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${msg.label} • ${msg.duration}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Text(
                text = msg.time,
                style = MaterialTheme.typography.labelSmall,
                color = SlateSubtle,
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
            )
        }
    }
}

@Composable
private fun TypingIndicatorRow(name: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    ) {
        repeat(3) { idx ->
            val offset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(420, delayMillis = idx * 130, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$idx"
            )
            Box(
                modifier = Modifier
                    .offset(y = offset.dp)
                    .size(6.dp)
                    .background(EmeraldAccent, CircleShape)
            )
        }
        Text(
            text = "$name is typing...",
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted
        )
    }
}

@Composable
private fun QAThreadsPanel(
    discussions: List<DiscussionThread>,
    onToggleUpvote: (String) -> Unit,
    onAddReply: (String, String) -> Unit,
    onOpenAskModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(SurfaceWhite, SkyContainer.copy(alpha = 0.7f))))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Science Q&A Threads",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSlate
                        )
                        Text(
                            text = "Ask questions with text or mic dictation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                    Button(
                        onClick = onOpenAskModal,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                        modifier = Modifier.testTag("ask_question_button")
                    ) {
                        Text("+ Ask", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(discussions, key = { it.id }) { thread ->
            var replyText by remember(thread.id) { mutableStateOf("") }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadgePill(category = thread.tag)
                        Text(
                            text = "${thread.author} • ${thread.time}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = thread.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSlate
                        )
                        Text(
                            text = thread.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { onToggleUpvote(thread.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (thread.isUpvoted) SkyContainer else SurfaceSoft,
                            border = BorderStroke(1.dp, if (thread.isUpvoted) Color(0xFFC7D2FE) else BorderHairline),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (thread.isUpvoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "Upvote",
                                    tint = if (thread.isUpvoted) SkyPrimary else SlateBody,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${thread.upvotes}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (thread.isUpvoted) SkyPrimary else SlateBody
                                )
                            }
                        }

                        Text(
                            text = "${thread.replies.size} Answers",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted
                        )
                    }

                    HorizontalDivider(color = SurfaceMuted)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        thread.replies.forEach { reply ->
                            Surface(
                                color = SurfaceSoft,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${reply.author}: ${reply.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSlate,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = {
                                    Text(
                                        text = "Write an answer...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateSubtle
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (replyText.isNotBlank()) {
                                        onAddReply(thread.id, replyText)
                                        replyText = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                            ) {
                                Text("Reply", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
