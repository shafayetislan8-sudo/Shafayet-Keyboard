package org.futo.inputmethod.latin.uix

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey


val lastUsedEmoji = stringPreferencesKey("last_used_emoji")
val lastUsedColor = stringPreferencesKey("last_used_color")
val favoriteEmojisKey = stringPreferencesKey("favorite_emojis")
val removedRecentEmojisKey = stringPreferencesKey("removed_recent_emojis")

val DEFAULT_RECENT_EMOJIS = listOf(
    "😂", "❤️", "😍", "🤣", "😊", "🙏", "😭", "😘",
    "👍", "🥺", "🔥", "🥰", "✨", "🎉", "👏", "😁",
    "😎", "😅", "💯", "💖", "🤔", "😉", "🙄", "💀",
    "💔", "😜", "🙈", "🥳", "🤗", "😴", "🤩", "🙌",
    "🤤", "👀", "🤝", "👌"
)

object EmojiTracker {
    suspend fun Context.setLastUsedColor(color: String) {
        if(isDeviceLocked) return
        
        dataStore.edit {
            it[lastUsedColor] = color
        }
    }

    suspend fun Context.useEmoji(emoji: String) {
        if(isDeviceLocked) return

        dataStore.edit {
            val normalizedEmoji = emoji.trim()
            val existing = (it[lastUsedEmoji] ?: "")
                .split("<|>")
                .map { e -> e.trim() }
                .filter { e -> e.isNotEmpty() && e != normalizedEmoji }
            val combined = listOf(normalizedEmoji) + existing
            it[lastUsedEmoji] = combined.take(128).joinToString("<|>")

            val removed = (it[removedRecentEmojisKey] ?: "")
                .split("<|>").map { value -> value.trim() }.filter { value -> value.isNotEmpty() }
                .filterNot { value -> value == normalizedEmoji }
            it[removedRecentEmojisKey] = removed.joinToString("<|>")
        }
    }

    suspend fun Context.unuseEmoji(emoji: String) {
        if(isDeviceLocked) return

        dataStore.edit {
            val normalizedEmoji = emoji.trim()
            val split = (it[lastUsedEmoji] ?: "").split("<|>")
            it[lastUsedEmoji] = split.filterNot { value -> value.trim() == normalizedEmoji }.joinToString("<|>")

            val removed = (it[removedRecentEmojisKey] ?: "").split("<|>")
                .map { value -> value.trim() }.filter { value -> value.isNotEmpty() }
                .filterNot { value -> value == normalizedEmoji }
            it[removedRecentEmojisKey] = (removed + normalizedEmoji).distinct().joinToString("<|>")
        }
    }

    suspend fun Context.getRecentEmojis(): List<String> {
        if(isDeviceLocked) return listOf()

        val raw = getSetting(lastUsedEmoji, "")
        val userEmojis = raw.split("<|>")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val removed = getSetting(removedRecentEmojisKey, "").split("<|>")
            .map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        // Keep the default starter row, but respect emojis the user explicitly removed.
        val combined = (userEmojis + DEFAULT_RECENT_EMOJIS).distinct().filterNot { it in removed }
        return if (userEmojis.size >= 36) {
            userEmojis.take(48)
        } else {
            combined.take(36)
        }
    }

    suspend fun Context.getFavoriteEmojis(): List<String> {
        if(isDeviceLocked) return emptyList()
        return getSetting(favoriteEmojisKey, "").split("<|>").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    suspend fun Context.toggleFavoriteEmoji(emoji: String) {
        if(isDeviceLocked) return
        dataStore.edit { prefs ->
            val current = (prefs[favoriteEmojisKey] ?: "").split("<|>").map { it.trim() }.filter { it.isNotEmpty() }.distinct().toMutableList()
            if (emoji in current) current.remove(emoji) else if (current.size < 96) current.add(0, emoji)
            prefs[favoriteEmojisKey] = current.joinToString("<|>")
        }
    }

    suspend fun Context.resetRecentEmojis() {
        if(isDeviceLocked) return

        setSetting(lastUsedEmoji, "")
        setSetting(removedRecentEmojisKey, "")
    }
}