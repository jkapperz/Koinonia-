package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.remote.UiState
import com.example.model.BibleBookmark
import com.example.model.BibleNote
import com.example.model.PublicProfile
import com.example.model.ReaderSettings
import com.example.notifications.ReminderScheduler

@Composable
fun ProfileScreen(
    currentUserId: String,
    fallbackDisplayName: String,
    fallbackPhotoUrl: String?,
    profilesState: UiState<List<PublicProfile>>,
    bookmarksState: UiState<List<BibleBookmark>>,
    notesState: UiState<List<BibleNote>>,
    readerSettings: ReaderSettings,
    onUpdateProfile: (name: String, bio: String, verse: String, church: String, photoUrl: String?) -> Unit,
    onToggleFollow: (targetUid: String, follow: Boolean) -> Unit,
    onMessageBeliever: (PublicProfile) -> Unit,
    onUpdateReminders: (dailyVerse: Boolean, prayer: Boolean, events: Boolean, hour: Int, minute: Int) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val profiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val myProfile = profiles.firstOrNull { it.userId == currentUserId }
    val otherBelievers = profiles.filter { it.userId != currentUserId }
    val bookmarksCount = (bookmarksState as? UiState.Success)?.data?.size ?: 0
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0

    var showEditProfile by remember { mutableStateOf(false) }
    var followedUids by remember { mutableStateOf(setOf<String>()) }

    var dailyVerseToggle by remember(readerSettings) { mutableStateOf(readerSettings.dailyVerseReminderEnabled) }
    var prayerToggle by remember(readerSettings) { mutableStateOf(readerSettings.prayerReminderEnabled) }
    var eventToggle by remember(readerSettings) { mutableStateOf(readerSettings.eventReminderEnabled) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.showNotificationNow(
                context,
                "Koinonia Reminders Enabled",
                "Daily Verse, Prayer, and Event reminders are active."
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Header Card
            item {
                val displayName = myProfile?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
                val photo = myProfile?.photoUrl ?: fallbackPhotoUrl
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!photo.isNullOrBlank()) {
                            AsyncImage(
                                model = photo,
                                contentDescription = "$displayName profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(82.dp).clip(CircleShape)
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(displayName, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            myProfile?.churchName ?: "Koinonia Fellowship",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            myProfile?.bio ?: "Growing in Christ through Scripture, prayer, and fellowship.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = "Life Verse: ${myProfile?.favoriteVerse ?: "Philippians 4:7"}",
                                style = MaterialTheme.typography.labelMedium,
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatPill("Followers", (myProfile?.followersCount ?: 0L).toString())
                            StatPill("Following", (myProfile?.followingCount ?: 0L).toString())
                            StatPill("Prayers", (myProfile?.prayersOfferedCount ?: 0L).toString())
                            StatPill("Study Vault", (bookmarksCount + notesCount).toString())
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            FilledTonalButton(
                                onClick = { showEditProfile = true },
                                modifier = Modifier.weight(1f).testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Edit Profile")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.weight(1f).testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }

            // Notifications & Reminders
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Notifications & Reminders", style = MaterialTheme.typography.titleMedium)
                        }
                        ReminderSwitchRow("Daily Bible Verse & Reading Plan", dailyVerseToggle) {
                            dailyVerseToggle = it
                            onUpdateReminders(dailyVerseToggle, prayerToggle, eventToggle, 7, 30)
                        }
                        ReminderSwitchRow("Daily Prayer Time", prayerToggle) {
                            prayerToggle = it
                            onUpdateReminders(dailyVerseToggle, prayerToggle, eventToggle, 7, 30)
                        }
                        ReminderSwitchRow("Upcoming Meetings, Live & Events", eventToggle) {
                            eventToggle = it
                            onUpdateReminders(dailyVerseToggle, prayerToggle, eventToggle, 7, 30)
                        }
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReminderScheduler.scheduleDailyReminder(
                                        context, 301, 7, 30,
                                        "Daily Word in Koinonia",
                                        "Your daily Scripture and reading plan are waiting."
                                    )
                                    ReminderScheduler.showNotificationNow(
                                        context,
                                        "Koinonia Reminder Active",
                                        "Scheduled daily Bible & prayer reminders at 7:30 AM."
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Enable & Test Reminders")
                        }
                    }
                }
            }

            // Believers Directory
            item {
                Text("Fellowship Directory", style = MaterialTheme.typography.titleLarge)
            }
            if (otherBelievers.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Other believers who sign into Koinonia will appear here so you can follow and message them.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(otherBelievers, key = { it.userId }) { person ->
                    val isFollowing = person.userId in followedUids
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(person.displayName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(person.displayName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    person.favoriteVerse ?: "Koinonia Member",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { onMessageBeliever(person) }) {
                                Text("Chat")
                            }
                            FilledTonalButton(onClick = {
                                val next = !isFollowing
                                followedUids = if (next) followedUids + person.userId else followedUids - person.userId
                                onToggleFollow(person.userId, next)
                            }) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isFollowing) "Following" else "Follow")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(myProfile?.displayName ?: fallbackDisplayName) }
        var bio by remember { mutableStateOf(myProfile?.bio.orEmpty()) }
        var verse by remember { mutableStateOf(myProfile?.favoriteVerse ?: "Philippians 4:7") }
        var church by remember { mutableStateOf(myProfile?.churchName ?: "Koinonia Fellowship") }
        var pickedPhoto by remember { mutableStateOf(myProfile?.photoUrl ?: fallbackPhotoUrl) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) pickedPhoto = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Christian Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Choose Profile Photo")
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = church, onValueChange = { church = it }, label = { Text("Church / Ministry") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = verse, onValueChange = { verse = it }, label = { Text("Favorite Bible Verse") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    showEditProfile = false
                    onUpdateProfile(name, bio, verse, church, pickedPhoto)
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ReminderSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
