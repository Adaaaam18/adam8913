package com.example.data.preferences

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChannelProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.channelDataStore: DataStore<Preferences> by preferencesDataStore(name = "channel_profile_prefs")

class ChannelPreferencesRepository(private val context: Context) {

    private object Keys {
        val CHANNEL_NAME = stringPreferencesKey("channel_name")
        val TAGLINE = stringPreferencesKey("tagline")
        val AVATAR_PATH = stringPreferencesKey("avatar_path")
    }

    val channelProfileFlow: Flow<ChannelProfile> = context.channelDataStore.data.map { prefs ->
        val savedPath = prefs[Keys.AVATAR_PATH]
        val validAvatarPath = savedPath?.takeIf { File(it).exists() }
        ChannelProfile(
            channelName = prefs[Keys.CHANNEL_NAME] ?: "NEXUS GG",
            tagline = prefs[Keys.TAGLINE] ?: "High-FPS PC Builds, Pro Setups & Next-Gen Tech",
            avatarPath = validAvatarPath,
        )
    }

    suspend fun saveCustomAvatarFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val avatarFile = File(context.filesDir, "channel_avatar_${System.currentTimeMillis()}.jpg")
            context.filesDir.listFiles { file ->
                file.name.startsWith("channel_avatar_")
            }?.forEach { it.delete() }

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(avatarFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            context.channelDataStore.edit { prefs ->
                prefs[Keys.AVATAR_PATH] = avatarFile.absolutePath
            }
            true
        }.getOrDefault(false)
    }

    suspend fun resetAvatarToDefault() = withContext(Dispatchers.IO) {
        context.filesDir.listFiles { file ->
            file.name.startsWith("channel_avatar_")
        }?.forEach { it.delete() }
        context.channelDataStore.edit { prefs ->
            prefs.remove(Keys.AVATAR_PATH)
        }
    }

    suspend fun updateChannelDetails(
        channelName: String,
        tagline: String,
    ) {
        context.channelDataStore.edit { prefs ->
            prefs[Keys.CHANNEL_NAME] = channelName.trim().ifBlank { "NEXUS GG" }
            prefs[Keys.TAGLINE] = tagline.trim().ifBlank { "High-FPS PC Builds, Pro Setups & Next-Gen Tech" }
        }
    }
}
