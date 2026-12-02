package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BibleCorpus
import com.example.data.remote.UiState
import com.example.model.BibleBookmark
import com.example.model.FellowshipEvent
import com.example.model.FellowshipMeeting
import com.example.model.LivestreamSession
import com.example.model.PrayerRequest
import com.example.model.ReaderSettings
import com.example.model.ReadingPlanProgress
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionConnectionState
import com.example.ui.theme.LiveCrimson

@Composable
fun HomeScreen(
    displayName: String,
    readerSettings: ReaderSettings,
    youVersionState: YouVersionConnectionState = YouVersionConnectionState.Idle,
    bookmarksState: UiState<List<BibleBookmark>>,
    plansState: UiState<List<ReadingPlanProgress>>,
    meetingsState: UiState<List<FellowshipMeeting>>,
    prayersState: UiState<List<PrayerRequest>>,
    eventsState: UiState<List<FellowshipEvent>>,
    livestreamsState: UiState<List<LivestreamSession>>,
    onOpenBibleChapter: (String, Int) -> Unit,
    onUpdateTranslation: (String) -> Unit,
    onSelectYouVersionVersion: (YouVersionBibleVersion) -> Unit = {},
    onRetryYouVersion: () -> Unit = {},
    onToggleDailyBookmark: (com.example.model.BibleVerseItem, Boolean) -> Unit,
    onStartMeeting: (String, String) -> Unit,
    onJoinMeetingByCode: (String) -> Unit,
    onEnterMeeting: (FellowshipMeeting) -> Unit,
    onPrayForRequest: (String) -> Unit,
    onOpenFellowshipTab: (Int) -> Unit,
    onOpenLivestream: (LivestreamSession) -> Unit
) {
    val context = LocalContext.current
    val dailyVerse = remember { BibleCorpus.verseOfTheDay() }
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val isDailyBookmarked = bookmarks.any { it.verseKey == dailyVerse.verseKey }

    var showJoinCodeDialog by remember { mutableStateOf(false) }
    var showNewMeetingDialog by remember { mutableStateOf(false) }
    var showDailyVersionPicker by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Grace & Peace, ${displayName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Read the Word. Pray Together. Grow.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { showJoinCodeDialog = true },
                        modifier = Modifier.testTag("home_join_code_button")
                    ) {
                        Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Join Code")
                    }
                }
            }

            // Daily Verse Hero Card
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_sanctuary),
                            contentDescription = "Daily Verse sanctuary banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x66113536),
                                            Color(0xCC113536),
                                            Color(0xEE0D2829)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                                .align(Alignment.BottomStart)
                        ) {
                            Surface(
                                onClick = { showDailyVersionPicker = true },
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("daily_verse_version_badge")
                            ) {
                                Text(
                                    text = "VERSE OF THE DAY • ${readerSettings.translation} ▾",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "\"${dailyVerse.textFor(readerSettings.translation)}\"",
                                style = MaterialTheme.typography.headlineMedium,
                                fontStyle = FontStyle.Italic,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dailyVerse.reference,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { onToggleDailyBookmark(dailyVerse, isDailyBookmarked) },
                                        modifier = Modifier.testTag("daily_verse_bookmark")
                                    ) {
                                        Icon(
                                            imageVector = if (isDailyBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Bookmark daily verse",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "\"${dailyVerse.textFor(readerSettings.translation)}\" — ${dailyVerse.reference} (${readerSettings.translation}) via Koinonia"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Share Verse"))
                                        },
                                        modifier = Modifier.testTag("daily_verse_share")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share daily verse",
                                            tint = Color.White
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onOpenBibleChapter(dailyVerse.book, dailyVerse.chapter) },
                                        modifier = Modifier.testTag("daily_verse_read_chapter")
                                    ) {
                                        Text("Read")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Fellowship Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Videocam,
                        label = "New Room",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f).testTag("quick_new_meeting"),
                        onClick = { showNewMeetingDialog = true }
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Favorite,
                        label = "Pray Now",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f).testTag("quick_pray_wall"),
                        onClick = { onOpenFellowshipTab(2) }
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.AutoStories,
                        label = "Bible",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f).testTag("quick_open_bible"),
                        onClick = { onOpenBibleChapter("Psalms", 23) }
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Groups,
                        label = "Groups",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).testTag("quick_open_communities"),
                        onClick = { onOpenFellowshipTab(3) }
                    )
                }
            }

            // Live Streams & Active Fellowship Rooms
            val liveList = (livestreamsState as? UiState.Success)?.data?.filter { it.live }.orEmpty()
            val activeMeetings = (meetingsState as? UiState.Success)?.data.orEmpty()
            if (liveList.isNotEmpty() || activeMeetings.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Happening Now",
                        actionLabel = "See All",
                        onAction = { onOpenFellowshipTab(0) }
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(liveList, key = { "live_${it.id}" }) { stream ->
                            Card(
                                onClick = { onOpenLivestream(stream) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.width(240.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = LiveCrimson, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = "LIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = stream.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = stream.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Hosted by ${stream.hostName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(activeMeetings, key = { "meet_${it.id}" }) { meeting ->
                            Card(
                                onClick = { onEnterMeeting(meeting) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                modifier = Modifier.width(240.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Videocam,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${meeting.meetingType} • ${meeting.meetingCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = meeting.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${meeting.participantUids.size} in room • Tap to join",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reading Plans Progress
            item {
                SectionHeader(
                    title = "Bible Reading & Study Plans",
                    actionLabel = "Explore",
                    onAction = { onOpenBibleChapter("Psalms", 23) }
                )
                Spacer(Modifier.height(8.dp))
                val progressList = (plansState as? UiState.Success)?.data.orEmpty()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(BibleCorpus.readingPlans, key = { it.id }) { plan ->
                        val userProg = progressList.firstOrNull { it.planId == plan.id }
                        val doneCount = userProg?.completedDays?.size ?: 0
                        val total = plan.days.size
                        val nextDayNum = userProg?.currentDay?.toInt()?.coerceIn(1, total) ?: 1
                        val nextDay = plan.days.firstOrNull { it.dayNumber == nextDayNum } ?: plan.days.first()

                        Card(
                            onClick = { onOpenBibleChapter(nextDay.book, nextDay.chapter) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.width(250.dp)
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = R.drawable.img_bible_study),
                                    contentDescription = plan.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(105.dp)
                                )
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = plan.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Day $nextDayNum of $total: ${nextDay.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { doneCount.toFloat() / total.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Prayer Requests preview
            item {
                val prayers = (prayersState as? UiState.Success)?.data.orEmpty().take(3)
                SectionHeader(
                    title = "Prayer Circle",
                    actionLabel = "Open Wall",
                    onAction = { onOpenFellowshipTab(2) }
                )
                Spacer(Modifier.height(8.dp))
                if (prayers.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Share the first prayer request", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Invite believers in Koinonia to pray alongside you.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = { onOpenFellowshipTab(2) }) {
                                Text("Pray")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        prayers.forEach { prayer ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${prayer.authorName} • ${prayer.category}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(prayer.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            prayer.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    FilledTonalButton(onClick = { onPrayForRequest(prayer.id) }) {
                                        Text("Pray (${prayer.prayedCount})")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Events preview
            item {
                val events = (eventsState as? UiState.Success)?.data.orEmpty().take(2)
                if (events.isNotEmpty()) {
                    SectionHeader(
                        title = "Upcoming Fellowship Events",
                        actionLabel = "All Events",
                        onAction = { onOpenFellowshipTab(3) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        events.forEach { event ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                    ) {
                                        Icon(
                                            Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(event.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${event.eventTimeLabel} • ${event.locationOrLink}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AssistChip(
                                        onClick = { onOpenFellowshipTab(3) },
                                        label = { Text("${event.rsvpCount} going") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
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

    if (showNewMeetingDialog) {
        CreateMeetingDialog(
            onDismiss = { showNewMeetingDialog = false },
            onCreate = { title, type ->
                showNewMeetingDialog = false
                onStartMeeting(title, type)
            }
        )
    }

    if (showDailyVersionPicker) {
        BibleVersionsSheet(
            activeTranslation = readerSettings.translation,
            previewVerse = dailyVerse,
            youVersionState = youVersionState,
            selectedYouVersionBibleId = readerSettings.selectedYouVersionBibleId,
            onSelectTranslation = { code ->
                onUpdateTranslation(code)
                showDailyVersionPicker = false
            },
            onSelectYouVersionVersion = { version ->
                onSelectYouVersionVersion(version)
                showDailyVersionPicker = false
            },
            onRetryYouVersion = onRetryYouVersion,
            onOpenOfflineManager = {
                showDailyVersionPicker = false
                onOpenBibleChapter(dailyVerse.book, dailyVerse.chapter)
            },
            onDismiss = { showDailyVersionPicker = false }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.height(82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}

@Composable
fun JoinMeetingCodeDialog(
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join Fellowship by Code") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Enter the Koinonia room code (e.g. KOIN-1234) shared by your church or group.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Meeting Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_code_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onJoin(code) },
                enabled = code.trim().length >= 4,
                modifier = Modifier.testTag("confirm_join_code")
            ) {
                Text("Join Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateMeetingDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("Evening Bible Study & Prayer") }
    var selectedType by remember { mutableStateOf("Video") }
    val types = listOf("Video", "Voice", "Bible Study", "Prayer")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Fellowship Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Room Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("create_meeting_title")
                )
                Text("Fellowship Format", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    types.forEach { t ->
                        val selected = selectedType == t
                        Surface(
                            onClick = { selectedType = t },
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = t,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, selectedType) },
                modifier = Modifier.testTag("confirm_create_meeting")
            ) {
                Text("Start Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
