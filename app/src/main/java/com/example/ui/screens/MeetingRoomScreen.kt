package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.BibleCorpus
import com.example.model.FellowshipMeeting
import com.example.model.MeetingMessage
import com.example.model.MeetingParticipant
import com.example.ui.theme.CathedralGold
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.SanctuaryTealDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingRoomScreen(
    meeting: FellowshipMeeting,
    currentUserId: String,
    activeTranslation: String = "WEB",
    participants: List<MeetingParticipant>,
    messages: List<MeetingMessage>,
    onUpdateControls: (micMuted: Boolean, cameraOn: Boolean, handRaised: Boolean) -> Unit,
    onHostMuteParticipant: (String, Boolean) -> Unit,
    onToggleRecording: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onShareVerse: (String, String) -> Unit,
    onSendChat: (String) -> Unit,
    onLeave: () -> Unit,
    onEndMeeting: () -> Unit
) {
    BackHandler { onLeave() }

    val context = LocalContext.current
    val isHost = meeting.hostId == currentUserId
    val me = participants.firstOrNull { it.userId == currentUserId }
    var micMuted by remember(me?.micMuted) { mutableStateOf(me?.micMuted ?: false) }
    var cameraOn by remember(me?.cameraOn) { mutableStateOf(me?.cameraOn ?: (meeting.meetingType != "Voice")) }
    var handRaised by remember(me?.handRaised) { mutableStateOf(me?.handRaised ?: false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] ?: hasCameraPermission
        hasMicPermission = grants[Manifest.permission.RECORD_AUDIO] ?: hasMicPermission
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasMicPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    var showChatSheet by remember { mutableStateOf(false) }
    var showVersePickerSheet by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0E1615)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Meeting Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = meeting.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (meeting.recording) {
                            Surface(color = LiveCrimson, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.FiberManualRecord, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("REC", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                    Text(
                        text = "Code: ${meeting.meetingCode} • ${participants.size.coerceAtLeast(1)} in fellowship",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB3C2BE)
                    )
                }

                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Join our Koinonia ${meeting.meetingType} room \"${meeting.title}\" with code: ${meeting.meetingCode}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Invite to Fellowship"))
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share meeting code", tint = Color.White)
                }
            }

            // Screen Share / Shared Scripture Stage Banner
            if (meeting.screenSharing) {
                Surface(
                    color = SanctuaryTealDark,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.PresentToAll, contentDescription = null, tint = CathedralGold)
                        Text(
                            text = "Screen & Study Canvas Active",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            if (!meeting.sharedVerseRef.isNullOrBlank() && !meeting.sharedVerseText.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2A29)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "SHARED SCRIPTURE • ${meeting.sharedVerseRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "\"${meeting.sharedVerseText}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = Color.White
                        )
                    }
                }
            }

            // Participant Grid
            val displayParticipants = participants.ifEmpty {
                listOf(
                    MeetingParticipant(
                        userId = currentUserId,
                        displayName = "You",
                        meetingId = meeting.id,
                        micMuted = micMuted,
                        cameraOn = cameraOn,
                        handRaised = handRaised,
                        hostRole = isHost
                    )
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (displayParticipants.size <= 1) 1 else 2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayParticipants, key = { it.userId }) { participant ->
                    val isMe = participant.userId == currentUserId
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2524)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (displayParticipants.size == 1) 0.82f else 0.9f)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (isMe && cameraOn && hasCameraPermission) {
                                LocalCameraPreview(modifier = Modifier.fillMaxSize())
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Surface(
                                        color = Color(0xFF284847),
                                        shape = CircleShape,
                                        modifier = Modifier.size(68.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = participant.displayName.take(1).uppercase(),
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            if (participant.handRaised) {
                                Surface(
                                    color = CathedralGold,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.FrontHand, contentDescription = "Hand raised", tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Hand", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(Color(0x99000000))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = buildString {
                                        append(if (isMe) "${participant.displayName} (You)" else participant.displayName)
                                        if (participant.hostRole) append(" • Host")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isHost && !isMe) {
                                        TextButton(
                                            onClick = { onHostMuteParticipant(participant.userId, !participant.micMuted) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                if (participant.micMuted) "Unmute" else "Mute",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CathedralGold
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (participant.micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                        contentDescription = if (participant.micMuted) "Muted" else "Mic active",
                                        tint = if (participant.micMuted) LiveCrimson else Color(0xFF7BE0A8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Control Deck
            Surface(
                color = Color(0xFF161F1E),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = {
                                micMuted = !micMuted
                                onUpdateControls(micMuted, cameraOn, handRaised)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (micMuted) LiveCrimson else Color(0xFF283533),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_mic_toggle")
                        ) {
                            Icon(if (micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = "Toggle microphone")
                        }

                        FilledIconButton(
                            onClick = {
                                cameraOn = !cameraOn
                                onUpdateControls(micMuted, cameraOn, handRaised)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (!cameraOn) LiveCrimson else Color(0xFF283533),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_camera_toggle")
                        ) {
                            Icon(if (cameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff, contentDescription = "Toggle camera")
                        }

                        FilledIconButton(
                            onClick = {
                                handRaised = !handRaised
                                onUpdateControls(micMuted, cameraOn, handRaised)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (handRaised) CathedralGold else Color(0xFF283533),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_raise_hand")
                        ) {
                            Icon(Icons.Rounded.FrontHand, contentDescription = "Raise hand")
                        }

                        FilledIconButton(
                            onClick = { showVersePickerSheet = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color(0xFF283533),
                                contentColor = CathedralGold
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_share_verse")
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = "Share Bible verse in meeting")
                        }

                        FilledIconButton(
                            onClick = { showChatSheet = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color(0xFF283533),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_open_chat")
                        ) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "In-meeting chat")
                        }

                        FilledIconButton(
                            onClick = onLeave,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = LiveCrimson,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(50.dp).testTag("meeting_leave")
                        ) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "Leave meeting")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = onToggleScreenShare) {
                            Text(
                                text = if (meeting.screenSharing) "Stop Share" else "Share Screen",
                                color = if (meeting.screenSharing) CathedralGold else Color(0xFFB3C2BE),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        if (isHost) {
                            TextButton(onClick = onToggleRecording) {
                                Text(
                                    text = if (meeting.recording) "Stop Recording" else "Record Room",
                                    color = if (meeting.recording) LiveCrimson else Color(0xFFB3C2BE),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            TextButton(onClick = onEndMeeting) {
                                Text(
                                    text = "End for All",
                                    color = LiveCrimson,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChatSheet) {
        var chatDraft by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showChatSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("In-Meeting Fellowship Chat", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                if (!msg.verseText.isNullOrBlank()) {
                                    Text(
                                        "\"${msg.verseText}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text("Send encouragement or prayer...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (chatDraft.isNotBlank()) {
                                onSendChat(chatDraft)
                                chatDraft = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showVersePickerSheet) {
        ModalBottomSheet(onDismissRequest = { showVersePickerSheet = false }) {
            val allVerses = remember { BibleCorpus.chapters.flatMap { it.verses } }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Pin Bible Verse to Room Stage", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allVerses, key = { it.verseKey }) { verse ->
                        Card(
                            onClick = {
                                onShareVerse("${verse.reference} ($activeTranslation)", verse.textFor(activeTranslation))
                                showVersePickerSheet = false
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${verse.reference} • $activeTranslation", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(verse.textFor(activeTranslation), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LocalCameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Gracefully degrade on emulators without camera hardware
            }
        }, executor)

        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
