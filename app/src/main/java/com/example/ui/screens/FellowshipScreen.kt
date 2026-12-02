package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.remote.UiState
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.Community
import com.example.model.FellowshipEvent
import com.example.model.FellowshipMeeting
import com.example.model.PrayerRequest
import com.example.notifications.ReminderScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FellowshipScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    currentUserId: String,
    activeTranslation: String = "WEB",
    meetingsState: UiState<List<FellowshipMeeting>>,
    chatsState: UiState<List<ChatRoom>>,
    activeChat: ChatRoom?,
    activeChatMessages: List<ChatMessage>,
    prayersState: UiState<List<PrayerRequest>>,
    communitiesState: UiState<List<Community>>,
    eventsState: UiState<List<FellowshipEvent>>,
    onCreateMeeting: (String, String) -> Unit,
    onJoinMeetingByCode: (String) -> Unit,
    onEnterMeeting: (FellowshipMeeting) -> Unit,
    onOpenChat: (ChatRoom?) -> Unit,
    onCreateChat: (String, String) -> Unit,
    onSendChatMessage: (ChatRoom, String, String, String?, String?, String?, Long?, String?, String?) -> Unit,
    onReactChatMessage: (String, ChatMessage, String) -> Unit,
    onCreatePrayer: (String, String, String) -> Unit,
    onPrayForRequest: (String) -> Unit,
    onMarkPrayerAnswered: (String, String) -> Unit,
    onCreateCommunity: (String, String, String, String?) -> Unit,
    onToggleJoinCommunity: (Community) -> Unit,
    onCreateEvent: (String, String, String, String, String, String?) -> Unit,
    onToggleEventRsvp: (FellowshipEvent) -> Unit
) {
    val context = LocalContext.current

    if (activeChat != null && selectedSubTab == 1) {
        ChatRoomScreen(
            chat = activeChat,
            messages = activeChatMessages,
            currentUserId = currentUserId,
            activeTranslation = activeTranslation,
            onBack = { onOpenChat(null) },
            onStartCall = { callTitle -> onCreateMeeting(callTitle, "Video") },
            onSendMessage = { type, text, vRef, vText, attach, voiceDur, rId, rPrev ->
                onSendChatMessage(activeChat, type, text, vRef, vText, attach, voiceDur, rId, rPrev)
            },
            onReact = { msg, emoji -> onReactChatMessage(activeChat.id, msg, emoji) }
        )
        return
    }

    var showCreateMeetingDialog by remember { mutableStateOf(false) }
    var showJoinCodeDialog by remember { mutableStateOf(false) }
    var showCreateChatDialog by remember { mutableStateOf(false) }
    var showCreatePrayerDialog by remember { mutableStateOf(false) }
    var showCreateCommunityDialog by remember { mutableStateOf(false) }
    var showCreateEventDialog by remember { mutableStateOf(false) }
    var answerPrayerTarget by remember { mutableStateOf<PrayerRequest?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.scheduleDailyReminder(
                context = context,
                requestCode = 401,
                hour = 19,
                minute = 0,
                title = "Evening Prayer Circle",
                body = "Join Koinonia in prayer for one another today."
            )
            ReminderScheduler.showNotificationNow(
                context,
                "Prayer Reminder Scheduled",
                "You will be reminded daily at 7:00 PM to pray with your fellowship."
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(selectedTabIndex = selectedSubTab) {
                Tab(selected = selectedSubTab == 0, onClick = { onSelectSubTab(0) }, text = { Text("Meet") })
                Tab(selected = selectedSubTab == 1, onClick = { onSelectSubTab(1) }, text = { Text("Chat") })
                Tab(selected = selectedSubTab == 2, onClick = { onSelectSubTab(2) }, text = { Text("Prayer") })
                Tab(selected = selectedSubTab == 3, onClick = { onSelectSubTab(3) }, text = { Text("Groups") })
            }

            when (selectedSubTab) {
                0 -> {
                    val meetings = (meetingsState as? UiState.Success)?.data.orEmpty()
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Video & Voice Fellowship", style = MaterialTheme.typography.titleLarge)
                                        Text(
                                            "Host 1-on-1 calls, church Bible studies, prayer circles, and youth rooms with screen sharing and live Scripture.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(onClick = { showCreateMeetingDialog = true }, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("New Room")
                                            }
                                            OutlinedButton(onClick = { showJoinCodeDialog = true }, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Join Code")
                                            }
                                        }
                                    }
                                }
                            }

                            if (meetings.isEmpty()) {
                                item {
                                    EmptyFellowshipBox("No active rooms yet", "Start a Video, Voice, Bible Study, or Prayer room above.")
                                }
                            } else {
                                items(meetings, key = { it.id }) { meeting ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${meeting.meetingType} • ${meeting.meetingCode}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(meeting.title, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    "Host: ${meeting.hostName} • ${meeting.participantUids.size} active",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Button(onClick = { onEnterMeeting(meeting) }) {
                                                Text("Join")
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }

                1 -> {
                    val chats = (chatsState as? UiState.Success)?.data.orEmpty()
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (chats.isEmpty()) {
                                item {
                                    EmptyFellowshipBox(
                                        "Start a Christian Chat",
                                        "Tap + to create a private DM, Bible study group, ministry channel, or prayer group."
                                    )
                                }
                            } else {
                                items(chats, key = { it.id }) { chat ->
                                    Card(
                                        onClick = { onOpenChat(chat) },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(chat.chatType.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                Text(chat.title, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    "${chat.lastSenderName}: ${chat.lastMessage}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }

                2 -> {
                    val prayers = (prayersState as? UiState.Success)?.data.orEmpty()
                    var filterCategory by remember { mutableStateOf("All") }
                    val categories = listOf("All", "Healing", "Family", "Guidance", "Thanksgiving", "Revival")
                    val filtered = prayers.filter { filterCategory == "All" || it.category == filterCategory }

                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_prayer_circle),
                                            contentDescription = "Believers praying together",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxWidth().height(130.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilledTonalButton(
                                                onClick = { onCreateMeeting("Live Prayer Circle", "Prayer") },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Live Prayer")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                                    ) {
                                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    } else {
                                                        ReminderScheduler.scheduleDailyReminder(
                                                            context, 401, 19, 0,
                                                            "Evening Prayer Circle",
                                                            "Take a moment to lift up your Koinonia prayer circle."
                                                        )
                                                        ReminderScheduler.showNotificationNow(
                                                            context,
                                                            "Prayer Reminder Active",
                                                            "Daily prayer reminder set for 7:00 PM."
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Remind Me")
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(categories) { cat ->
                                        FilterChip(selected = filterCategory == cat, onClick = { filterCategory = cat }, label = { Text(cat) })
                                    }
                                }
                            }

                            if (filtered.isEmpty()) {
                                item { EmptyFellowshipBox("No prayer requests yet", "Tap + to share a prayer request or praise report.") }
                            } else {
                                items(filtered, key = { it.id }) { prayer ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("${prayer.authorName} • ${prayer.category}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                                if (prayer.answered) {
                                                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Answered", style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                }
                                            }
                                            Text(prayer.title, style = MaterialTheme.typography.titleMedium)
                                            Text(prayer.body, style = MaterialTheme.typography.bodyMedium)
                                            if (!prayer.praiseNote.isNullOrBlank()) {
                                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                                                    Text(
                                                        "Praise Testimony: ${prayer.praiseNote}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                FilledTonalButton(onClick = { onPrayForRequest(prayer.id) }) {
                                                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("I Prayed (${prayer.prayedCount})")
                                                }
                                                if (prayer.authorId == currentUserId && !prayer.answered) {
                                                    OutlinedButton(onClick = { answerPrayerTarget = prayer }) {
                                                        Text("Mark Answered")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }

                3 -> {
                    val communities = (communitiesState as? UiState.Success)?.data.orEmpty()
                    val events = (eventsState as? UiState.Success)?.data.orEmpty()
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Christian Communities", style = MaterialTheme.typography.titleLarge)
                                    TextButton(onClick = { showCreateCommunityDialog = true }) {
                                        Text("+ New Group")
                                    }
                                }
                            }
                            if (communities.isEmpty()) {
                                item { EmptyFellowshipBox("No communities yet", "Create a church, youth group, Bible study, or worship team.") }
                            } else {
                                items(communities, key = { it.id }) { comm ->
                                    val joined = currentUserId in comm.memberUids
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${comm.category} • ${comm.memberCount} members", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                    Text(comm.name, style = MaterialTheme.typography.titleMedium)
                                                }
                                                if (joined) {
                                                    OutlinedButton(onClick = { onToggleJoinCommunity(comm) }) { Text("Joined") }
                                                } else {
                                                    Button(onClick = { onToggleJoinCommunity(comm) }) { Text("Join") }
                                                }
                                            }
                                            Text(comm.description, style = MaterialTheme.typography.bodySmall)
                                            if (!comm.studyFocus.isNullOrBlank()) {
                                                AssistChip(onClick = {}, label = { Text("Study: ${comm.studyFocus}") })
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Events & Gatherings", style = MaterialTheme.typography.titleLarge)
                                    TextButton(onClick = { showCreateEventDialog = true }) {
                                        Text("+ New Event")
                                    }
                                }
                            }
                            if (events.isEmpty()) {
                                item { EmptyFellowshipBox("No upcoming events", "Create a Bible study, worship night, or church conference.") }
                            } else {
                                items(events, key = { it.id }) { ev ->
                                    val rsvped = currentUserId in ev.rsvpUids
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("${ev.category} • ${ev.eventTimeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(ev.title, style = MaterialTheme.typography.titleMedium)
                                            Text(ev.description, style = MaterialTheme.typography.bodySmall)
                                            Text("Location / Link: ${ev.locationOrLink}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = { onToggleEventRsvp(ev) }) {
                                                    Text(if (rsvped) "RSVP'd (${ev.rsvpCount})" else "RSVP (${ev.rsvpCount})")
                                                }
                                                if (!ev.meetingCode.isNullOrBlank()) {
                                                    OutlinedButton(onClick = { onJoinMeetingByCode(ev.meetingCode) }) {
                                                        Text("Join Online")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                when (selectedSubTab) {
                    0 -> showCreateMeetingDialog = true
                    1 -> showCreateChatDialog = true
                    2 -> showCreatePrayerDialog = true
                    else -> showCreateCommunityDialog = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fellowship_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create")
        }
    }

    if (showCreateMeetingDialog) {
        CreateMeetingDialog(
            onDismiss = { showCreateMeetingDialog = false },
            onCreate = { title, type ->
                showCreateMeetingDialog = false
                onCreateMeeting(title, type)
            }
        )
    }

    if (showJoinCodeDialog) {
        JoinMeetingCodeDialog(
            onDismiss = { showJoinCodeDialog = false },
            onJoin = { code ->
                showJoinCodeDialog = false
                onJoinMeetingByCode(code)
            }
        )
    }

    if (showCreateChatDialog) {
        var title by remember { mutableStateOf("") }
        var chatType by remember { mutableStateOf("Group") }
        AlertDialog(
            onDismissRequest = { showCreateChatDialog = false },
            title = { Text("Create Christian Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chat / Group Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Group", "Ministry", "Prayer", "Direct")) { t ->
                            FilterChip(selected = chatType == t, onClick = { chatType = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showCreateChatDialog = false
                    onCreateChat(title, chatType)
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateChatDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCreatePrayerDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Guidance") }
        AlertDialog(
            onDismissRequest = { showCreatePrayerDialog = false },
            title = { Text("Share Prayer Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Prayer Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("How can believers pray for you?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Healing", "Family", "Guidance", "Thanksgiving", "Revival")) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreatePrayerDialog = false
                        onCreatePrayer(title, body, category)
                    },
                    enabled = title.isNotBlank() && body.isNotBlank()
                ) { Text("Post Prayer") }
            },
            dismissButton = { TextButton(onClick = { showCreatePrayerDialog = false }) { Text("Cancel") } }
        )
    }

    answerPrayerTarget?.let { target ->
        var praise by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { answerPrayerTarget = null },
            title = { Text("Celebrate Answered Prayer") },
            text = {
                OutlinedTextField(
                    value = praise,
                    onValueChange = { praise = it },
                    label = { Text("Share a praise testimony (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onMarkPrayerAnswered(target.id, praise)
                    answerPrayerTarget = null
                }) { Text("Mark Answered") }
            },
            dismissButton = { TextButton(onClick = { answerPrayerTarget = null }) { Text("Cancel") } }
        )
    }

    if (showCreateCommunityDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Church") }
        var study by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCommunityDialog = false },
            title = { Text("Create Christian Community") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Community Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Mission & Welcome") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = study, onValueChange = { study = it }, label = { Text("Current Bible Study (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Church", "Ministry", "Bible Study", "Youth", "Prayer", "Worship")) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateCommunityDialog = false
                        onCreateCommunity(name, desc, cat, study)
                    },
                    enabled = name.trim().length >= 2 && desc.trim().length >= 2
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateCommunityDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCreateEventDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var timeLabel by remember { mutableStateOf("Wednesday 7:00 PM") }
        var location by remember { mutableStateOf("Online in Koinonia") }
        var cat by remember { mutableStateOf("Bible Study") }
        AlertDialog(
            onDismissRequest = { showCreateEventDialog = false },
            title = { Text("Create Fellowship Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Date & Time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location or Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Bible Study", "Prayer Meeting", "Worship Service", "Youth", "Conference")) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateEventDialog = false
                        onCreateEvent(title, desc, cat, location, timeLabel, null)
                    },
                    enabled = title.trim().length >= 2 && desc.trim().length >= 2
                ) { Text("Publish Event") }
            },
            dismissButton = { TextButton(onClick = { showCreateEventDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EmptyFellowshipBox(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
