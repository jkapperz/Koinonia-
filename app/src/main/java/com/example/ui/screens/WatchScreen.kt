package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.UiState
import com.example.model.ChristianVideo
import com.example.model.LivestreamMessage
import com.example.model.LivestreamSession
import com.example.ui.theme.CathedralGold
import com.example.ui.theme.LiveCrimson

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchScreen(
    videosState: UiState<List<ChristianVideo>>,
    livestreamsState: UiState<List<LivestreamSession>>,
    activeLivestream: LivestreamSession?,
    livestreamMessages: List<LivestreamMessage>,
    currentUserId: String,
    onPublishVideo: (title: String, desc: String, category: String, duration: String, shortForm: Boolean, thumbKey: String) -> Unit,
    onIncrementVideoAmen: (String) -> Unit,
    onOpenLivestream: (LivestreamSession?) -> Unit,
    onStartLivestream: (title: String, category: String) -> Unit,
    onSendLivestreamMessage: (streamId: String, text: String, kind: String) -> Unit,
    onEndLivestream: (String) -> Unit
) {
    if (activeLivestream != null) {
        LivestreamPlayerRoom(
            stream = activeLivestream,
            messages = livestreamMessages,
            isHost = activeLivestream.hostId == currentUserId,
            onBack = { onOpenLivestream(null) },
            onSendMessage = { text, kind -> onSendLivestreamMessage(activeLivestream.id, text, kind) },
            onEndStream = { onEndLivestream(activeLivestream.id) }
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Videos, 1=Shorts, 2=Live
    var selectedCategory by remember { mutableStateOf("All") }
    var showPublishVideoDialog by remember { mutableStateOf(false) }
    var showGoLiveDialog by remember { mutableStateOf(false) }
    var activeVideoPlayer by remember { mutableStateOf<ChristianVideo?>(null) }

    val videos = (videosState as? UiState.Success)?.data.orEmpty()
    val livestreams = (livestreamsState as? UiState.Success)?.data.orEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Videos") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Shorts") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Live") })
            }

            when (selectedTab) {
                0 -> {
                    val categories = listOf("All", "Sermon", "Bible Study", "Worship", "Teaching", "Testimony", "Prayer")
                    val longVideos = videos.filter { !it.shortForm }.filter {
                        selectedCategory == "All" || it.category == selectedCategory
                    }
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(categories) { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = { selectedCategory = cat },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                            }
                            if (longVideos.isEmpty()) {
                                item {
                                    EmptyContentCard(
                                        title = "Share Sermons & Worship",
                                        subtitle = "Ministries and creators can upload sermons, Bible teachings, worship nights, and testimonies."
                                    )
                                }
                            } else {
                                items(longVideos, key = { it.id }) { video ->
                                    VideoCard(
                                        video = video,
                                        onWatch = { activeVideoPlayer = video },
                                        onAmen = { onIncrementVideoAmen(video.id) }
                                    )
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }

                1 -> {
                    val shorts = videos.filter { it.shortForm }
                    if (shorts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyContentCard(
                                title = "Short-Form Christian Reels",
                                subtitle = "Tap + to publish a 60-second encouragement, scripture meditation, or worship clip."
                            )
                        }
                    } else {
                        val pagerState = rememberPagerState { shorts.size }
                        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                            val short = shorts[page]
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = drawableForKey(short.thumbnailKey)),
                                    contentDescription = short.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x33000000), Color(0xBB000000))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(20.dp)
                                ) {
                                    Surface(color = CathedralGold, shape = RoundedCornerShape(50)) {
                                        Text(
                                            short.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(short.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                    Text("${short.creatorName} • ${short.durationLabel}", style = MaterialTheme.typography.labelLarge, color = Color(0xFFE0E0E0))
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = { onIncrementVideoAmen(short.id) }) {
                                        Text("Amen (${short.amenCount})")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (livestreams.isEmpty()) {
                                item {
                                    EmptyContentCard(
                                        title = "No Active Livestreams",
                                        subtitle = "Tap + to start a live church service, worship session, prayer meeting, or Bible discussion."
                                    )
                                }
                            } else {
                                items(livestreams, key = { it.id }) { stream ->
                                    Card(
                                        onClick = { onOpenLivestream(stream) },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(175.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.img_sermon_worship),
                                                    contentDescription = stream.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Surface(
                                                    color = if (stream.live) LiveCrimson else Color(0xFF444444),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                                                ) {
                                                    Text(
                                                        text = if (stream.live) "LIVE • ${stream.viewerCount} watching" else "REPLAY",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(stream.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                                Text(stream.title, style = MaterialTheme.typography.titleMedium)
                                                Text("Hosted by ${stream.hostName} • ${stream.amenCount} Amens", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                if (selectedTab == 2) showGoLiveDialog = true else showPublishVideoDialog = true
            },
            containerColor = if (selectedTab == 2) LiveCrimson else MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("watch_fab")
        ) {
            Icon(
                imageVector = if (selectedTab == 2) Icons.Rounded.LiveTv else Icons.Rounded.Add,
                contentDescription = if (selectedTab == 2) "Go Live" else "Publish Video"
            )
        }
    }

    if (showPublishVideoDialog) {
        PublishVideoDialog(
            defaultShort = selectedTab == 1,
            onDismiss = { showPublishVideoDialog = false },
            onPublish = { title, desc, cat, dur, shortForm, thumb ->
                showPublishVideoDialog = false
                onPublishVideo(title, desc, cat, dur, shortForm, thumb)
            }
        )
    }

    if (showGoLiveDialog) {
        GoLiveDialog(
            onDismiss = { showGoLiveDialog = false },
            onGoLive = { title, cat ->
                showGoLiveDialog = false
                onStartLivestream(title, cat)
            }
        )
    }

    activeVideoPlayer?.let { video ->
        var playing by remember(video.id) { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { activeVideoPlayer = null },
            title = { Text(video.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = drawableForKey(video.thumbnailKey)),
                            contentDescription = video.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            onClick = { playing = !playing },
                            color = Color(0x99000000),
                            shape = CircleShape,
                            modifier = Modifier.align(Alignment.Center).size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Toggle play", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                        Surface(
                            color = Color(0xAA000000),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        ) {
                            Text(
                                text = if (playing) "Playing • ${video.durationLabel}" else "Paused • ${video.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text("${video.creatorName} • ${video.category}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(video.description, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { onIncrementVideoAmen(video.id) }) {
                    Text("Amen (${video.amenCount})")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeVideoPlayer = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun VideoCard(
    video: ChristianVideo,
    onWatch: () -> Unit,
    onAmen: () -> Unit
) {
    Card(
        onClick = onWatch,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Image(
                    painter = painterResource(id = drawableForKey(video.thumbnailKey)),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Icon(
                    Icons.Rounded.PlayCircle,
                    contentDescription = "Play video",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.Center).size(52.dp)
                )
                Surface(
                    color = Color(0xBB000000),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                ) {
                    Text(
                        video.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(video.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(video.title, style = MaterialTheme.typography.titleMedium)
                    Text(video.creatorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = onAmen) {
                    Text("Amen (${video.amenCount})")
                }
            }
        }
    }
}

@Composable
private fun LivestreamPlayerRoom(
    stream: LivestreamSession,
    messages: List<LivestreamMessage>,
    isHost: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String, String) -> Unit,
    onEndStream: () -> Unit
) {
    BackHandler { onBack() }

    var draft by remember { mutableStateOf("") }
    var prayerMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1413))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_sermon_worship),
                contentDescription = stream.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x77000000), Color(0xBB0E1413))))
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = LiveCrimson, shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (stream.live) "LIVE" else "ENDED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (isHost && stream.live) {
                        Button(
                            onClick = onEndStream,
                            colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson)
                        ) {
                            Text("End Live")
                        }
                    }
                }
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(stream.category, style = MaterialTheme.typography.labelSmall, color = CathedralGold)
                Text(stream.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("${stream.hostName} • ${stream.amenCount} Amens", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD0D8D5))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                val bg = when (msg.messageKind) {
                    "prayer" -> Color(0xFF2B2316)
                    "amen" -> Color(0xFF1A2F2E)
                    else -> Color(0xFF1A2221)
                }
                Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (msg.messageKind == "prayer") "${msg.senderName} • Prayer Request" else msg.senderName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.messageKind == "prayer") CathedralGold else Color(0xFF83C5C4)
                        )
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        }

        Surface(color = Color(0xFF161E1D), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !prayerMode,
                        onClick = { prayerMode = false },
                        label = { Text("Live Chat") }
                    )
                    FilterChip(
                        selected = prayerMode,
                        onClick = { prayerMode = true },
                        label = { Text("Prayer Request") }
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onSendMessage("Amen! 🙌", "amen") },
                        colors = ButtonDefaults.buttonColors(containerColor = CathedralGold)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Amen")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(if (prayerMode) "Share a live prayer request..." else "Say something in live chat...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(draft, if (prayerMode) "prayer" else "chat")
                                draft = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send live message", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishVideoDialog(
    defaultShort: Boolean,
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Sermon") }
    var shortForm by remember { mutableStateOf(defaultShort) }
    val cats = listOf("Sermon", "Bible Study", "Worship", "Teaching", "Testimony", "Prayer")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Christian Video") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Summary & Scripture reference") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Short-Form Vertical Reel", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = shortForm, onCheckedChange = { shortForm = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val thumb = when (category) {
                        "Bible Study", "Teaching" -> "study"
                        "Prayer", "Testimony" -> "prayer"
                        else -> "worship"
                    }
                    onPublish(title, desc, category, if (shortForm) "0:55" else "18:30", shortForm, thumb)
                },
                enabled = title.trim().length >= 2
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun GoLiveDialog(
    onDismiss: () -> Unit,
    onGoLive: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("Sunday Worship & Word") }
    var category by remember { mutableStateOf("Church Service") }
    val cats = listOf("Church Service", "Bible Study", "Prayer Meeting", "Worship", "Conference")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Livestream") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Stream Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGoLive(title, category) },
                colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson)
            ) { Text("Go Live") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EmptyContentCard(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun drawableForKey(key: String): Int = when (key) {
    "study" -> R.drawable.img_bible_study
    "prayer" -> R.drawable.img_prayer_circle
    "sanctuary" -> R.drawable.img_hero_sanctuary
    else -> R.drawable.img_sermon_worship
}
