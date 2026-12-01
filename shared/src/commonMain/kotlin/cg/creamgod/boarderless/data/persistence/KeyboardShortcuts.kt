package cg.creamgod.boarderless.data.persistence

import androidx.compose.ui.input.key.Key
import com.russhwolf.settings.Settings

enum class KeyboardShortcutAction(val token: String) {
    Search("search"),
    CommandPalette("command-palette"),
    NewNode("new-node"),
    Undo("undo"),
    Redo("redo"),
    Delete("delete"),
    SelectAll("select-all"),
    Cut("cut"),
    Copy("copy"),
    Paste("paste"),
    Duplicate("duplicate"),
}

data class KeyboardShortcut(
    val keyCode: Long,
    val command: Boolean = false,
    val shift: Boolean = false,
    val alt: Boolean = false,
) {
    fun encode(): String = listOf(keyCode, command, shift, alt).joinToString("|")

    companion object {
        fun decode(value: String): KeyboardShortcut? = runCatching {
            val parts = value.split('|')
            require(parts.size == 4)
            KeyboardShortcut(parts[0].toLong(), parts[1].toBooleanStrict(), parts[2].toBooleanStrict(), parts[3].toBooleanStrict())
        }.getOrNull()
    }
}

class KeyboardShortcutPreferences(private val settings: Settings = Settings()) {
    fun get(action: KeyboardShortcutAction): KeyboardShortcut? {
        val saved = settings.getStringOrNull(key(action)) ?: return defaults[action]
        return if (saved == Removed) null else KeyboardShortcut.decode(saved) ?: defaults[action]
    }

    fun set(action: KeyboardShortcutAction, shortcut: KeyboardShortcut?) {
        settings.putString(key(action), shortcut?.encode() ?: Removed)
    }

    fun reset() {
        KeyboardShortcutAction.entries.forEach { settings.remove(key(it)) }
    }

    companion object {
        val defaults: Map<KeyboardShortcutAction, KeyboardShortcut> = mapOf(
            KeyboardShortcutAction.Search to KeyboardShortcut(Key.F.keyCode, command = true),
            KeyboardShortcutAction.CommandPalette to KeyboardShortcut(Key.K.keyCode, command = true),
            KeyboardShortcutAction.NewNode to KeyboardShortcut(Key.N.keyCode),
            KeyboardShortcutAction.Undo to KeyboardShortcut(Key.Z.keyCode, command = true),
            KeyboardShortcutAction.Redo to KeyboardShortcut(Key.Z.keyCode, command = true, shift = true),
            KeyboardShortcutAction.Delete to KeyboardShortcut(Key.Delete.keyCode),
            KeyboardShortcutAction.SelectAll to KeyboardShortcut(Key.A.keyCode, command = true),
            KeyboardShortcutAction.Cut to KeyboardShortcut(Key.X.keyCode, command = true),
            KeyboardShortcutAction.Copy to KeyboardShortcut(Key.C.keyCode, command = true),
            KeyboardShortcutAction.Paste to KeyboardShortcut(Key.V.keyCode, command = true),
            KeyboardShortcutAction.Duplicate to KeyboardShortcut(Key.D.keyCode, command = true),
        )

        private const val Removed = "none"
        private fun key(action: KeyboardShortcutAction) = "ui.shortcuts.${action.token}"
    }
}
