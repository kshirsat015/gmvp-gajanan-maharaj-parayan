package com.gmvp.parayan.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gmvp.parayan.data.model.ReminderRule
import com.gmvp.parayan.data.model.ReminderType
import com.gmvp.parayan.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.gmvpDataStore: DataStore<Preferences> by preferencesDataStore(name = "gmvp_prefs")

class AppPreferences(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language_code")
        val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
        val ONE_PAGE_MODE = booleanPreferencesKey("one_page_mode")
        val REMINDERS_JSON = stringPreferencesKey("reminders_json")
    }

    val onboardingDoneFlow: Flow<Boolean> = context.gmvpDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    val languageFlow: Flow<AppLanguage> = context.gmvpDataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.MARATHI.code -> AppLanguage.MARATHI
            else -> AppLanguage.ENGLISH
        }
    }

    val audioEnabledFlow: Flow<Boolean> = context.gmvpDataStore.data.map { prefs ->
        prefs[Keys.AUDIO_ENABLED] ?: true
    }

    val onePageModeFlow: Flow<Boolean> = context.gmvpDataStore.data.map { prefs ->
        prefs[Keys.ONE_PAGE_MODE] ?: true
    }

    val remindersFlow: Flow<List<ReminderRule>> = context.gmvpDataStore.data.map { prefs ->
        val raw = prefs[Keys.REMINDERS_JSON]
        if (raw.isNullOrBlank()) defaultReminders()
        else runCatching { json.decodeFromString<List<ReminderRule>>(raw) }.getOrElse { defaultReminders() }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.gmvpDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.gmvpDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setAudioEnabled(enabled: Boolean) {
        context.gmvpDataStore.edit { it[Keys.AUDIO_ENABLED] = enabled }
    }

    suspend fun setOnePageMode(enabled: Boolean) {
        context.gmvpDataStore.edit { it[Keys.ONE_PAGE_MODE] = enabled }
    }

    suspend fun saveReminders(rules: List<ReminderRule>) {
        context.gmvpDataStore.edit {
            it[Keys.REMINDERS_JSON] = json.encodeToString(rules)
        }
    }

    companion object {
        fun defaultReminders(): List<ReminderRule> = listOf(
            ReminderRule(
                id = "rem_guruvar",
                label = "Guruvar Parayan — श्री गजानन महाराज गुरुवार",
                type = ReminderType.GURUVAR,
                hour = 7,
                minute = 0,
                dayOfWeek = 4,
                enabled = true
            ),
            ReminderRule(
                id = "rem_ekadashi",
                label = "Ekadashi-to-Ekadashi Parayan Cycle",
                type = ReminderType.EKADASHI_CYCLE,
                hour = 6,
                minute = 30,
                enabled = true
            ),
            ReminderRule(
                id = "rem_daily",
                label = "Daily 1-Page Reading (दररोज १ पान)",
                type = ReminderType.DAILY,
                hour = 8,
                minute = 0,
                enabled = false
            )
        )
    }
}
