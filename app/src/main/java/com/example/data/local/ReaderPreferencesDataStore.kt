package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BibleTranslation
import com.example.model.ReaderSettings
import com.example.model.ReaderThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore by preferencesDataStore(name = "koinonia_reader_prefs")

class ReaderPreferencesDataStore(private val context: Context) {

    private object Keys {
        val TRANSLATION = stringPreferencesKey("translation")
        val YOUVERSION_BIBLE_ID = intPreferencesKey("youversion_bible_id")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val SERIF_FONT = booleanPreferencesKey("serif_font")
        val LINE_SPACING = floatPreferencesKey("line_spacing")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
        val DAILY_VERSE_REMINDER = booleanPreferencesKey("daily_verse_reminder")
        val PRAYER_REMINDER = booleanPreferencesKey("prayer_reminder")
        val EVENT_REMINDER = booleanPreferencesKey("event_reminder")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        ReaderSettings(
            translation = prefs[Keys.TRANSLATION] ?: BibleTranslation.WEB.code,
            selectedYouVersionBibleId = prefs[Keys.YOUVERSION_BIBLE_ID] ?: 0,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 18f,
            serifFont = prefs[Keys.SERIF_FONT] ?: true,
            lineSpacingMultiplier = prefs[Keys.LINE_SPACING] ?: 1.55f,
            readerTheme = prefs[Keys.READER_THEME] ?: ReaderThemeMode.PARCHMENT.key,
            offlineModeOnly = prefs[Keys.OFFLINE_MODE_ONLY] ?: false,
            dailyVerseReminderEnabled = prefs[Keys.DAILY_VERSE_REMINDER] ?: true,
            prayerReminderEnabled = prefs[Keys.PRAYER_REMINDER] ?: true,
            eventReminderEnabled = prefs[Keys.EVENT_REMINDER] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 7,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30
        )
    }

    suspend fun updateTranslation(translation: String) {
        context.readerDataStore.edit { it[Keys.TRANSLATION] = translation }
    }

    suspend fun updateYouVersionBibleSelection(bibleId: Int, abbreviation: String) {
        context.readerDataStore.edit {
            it[Keys.YOUVERSION_BIBLE_ID] = bibleId
            it[Keys.TRANSLATION] = abbreviation
        }
    }

    suspend fun updateFontSize(sizeSp: Float) {
        context.readerDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 28f) }
    }

    suspend fun updateSerifFont(serif: Boolean) {
        context.readerDataStore.edit { it[Keys.SERIF_FONT] = serif }
    }

    suspend fun updateLineSpacing(multiplier: Float) {
        context.readerDataStore.edit { it[Keys.LINE_SPACING] = multiplier.coerceIn(1.25f, 2.0f) }
    }

    suspend fun updateReaderTheme(themeKey: String) {
        context.readerDataStore.edit { it[Keys.READER_THEME] = themeKey }
    }

    suspend fun updateOfflineModeOnly(offlineOnly: Boolean) {
        context.readerDataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = offlineOnly }
    }

    suspend fun updateReminders(
        dailyVerse: Boolean,
        prayer: Boolean,
        events: Boolean,
        hour: Int,
        minute: Int
    ) {
        context.readerDataStore.edit {
            it[Keys.DAILY_VERSE_REMINDER] = dailyVerse
            it[Keys.PRAYER_REMINDER] = prayer
            it[Keys.EVENT_REMINDER] = events
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }
}
