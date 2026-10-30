package org.futo.inputmethod.latin.uix.actions

import android.content.Context
import androidx.core.content.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.futo.inputmethod.keyboard.internal.KeyboardCodesSet
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.Action
import org.futo.inputmethod.latin.uix.PreferenceUtils
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.USE_SYSTEM_VOICE_INPUT
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.setSettingBlocking

// Note: indices must stay stable
val AllActionsMap = mapOf(
    "emoji" to EmojiAction,
    "settings" to SettingsAction,
    "paste" to PasteAction,
    "text_edit" to TextEditAction,
    "translate" to TranslateAction,
    "themes" to ThemeAction,
    "undo" to UndoAction,
    "redo" to RedoAction,
    "voice_input" to VoiceInputAction,
    "system_voice_input" to SystemVoiceInputAction,
    "switch_language" to SwitchLanguageAction,
    "clipboard_history" to ClipboardHistoryAction,
    "mem_dbg" to MemoryDebugAction,
    "cut" to CutAction,
    "copy" to CopyAction,
    "select_all" to SelectAllAction,
    "more" to MoreActionsAction
)

val ActionToId = AllActionsMap.entries.associate { it.value to it.key }

val AllActions = AllActionsMap.values.toList()

val ActionIdToInt = AllActionsMap.entries.associate { it.key to AllActions.indexOf(it.value) }

object ActionRegistry {
    suspend fun getActionOverride(context: Context, action: Action): Action {
        return if(action == VoiceInputAction || action == SystemVoiceInputAction) {
            val useSystemVoiceInput = context.getSetting(USE_SYSTEM_VOICE_INPUT)
