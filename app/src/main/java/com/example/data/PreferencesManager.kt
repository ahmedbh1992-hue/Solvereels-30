package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.TargetCountry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.solveReelsDataStore by preferencesDataStore(name = "solvereels_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val COUNTRY = stringPreferencesKey("target_country")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val VIEWED_VIDEO_IDS = stringSetPreferencesKey("viewed_video_ids")
    }

    val languageFlow: Flow<AppLanguage> = context.solveReelsDataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.EN.code -> AppLanguage.EN
            else -> AppLanguage.AR
        }
    }

    val countryFlow: Flow<TargetCountry> = context.solveReelsDataStore.data.map { prefs ->
        val code = prefs[Keys.COUNTRY]
        TargetCountry.entries.find { it.code == code } ?: TargetCountry.ALL
    }

    val viewedVideoIdsFlow: Flow<Set<String>> = context.solveReelsDataStore.data.map { prefs ->
        prefs[Keys.VIEWED_VIDEO_IDS] ?: emptySet()
    }

    suspend fun getOrCreateDeviceId(): String {
        val existing = context.solveReelsDataStore.data.first()[Keys.DEVICE_ID]
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        context.solveReelsDataStore.edit { prefs ->
            if (prefs[Keys.DEVICE_ID].isNullOrBlank()) {
                prefs[Keys.DEVICE_ID] = generated
            }
        }
        return context.solveReelsDataStore.data.first()[Keys.DEVICE_ID] ?: generated
    }

    suspend fun markVideoViewedOnDevice(videoId: String) {
        if (videoId.isBlank()) return
        context.solveReelsDataStore.edit { prefs ->
            val current = prefs[Keys.VIEWED_VIDEO_IDS] ?: emptySet()
            if (!current.contains(videoId)) {
                prefs[Keys.VIEWED_VIDEO_IDS] = (current.toList().takeLast(999) + videoId).toSet()
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.solveReelsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setCountry(country: TargetCountry) {
        context.solveReelsDataStore.edit { it[Keys.COUNTRY] = country.code }
    }
}
