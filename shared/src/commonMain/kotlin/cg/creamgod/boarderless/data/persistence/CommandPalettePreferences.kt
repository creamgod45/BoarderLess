package cg.creamgod.boarderless.data.persistence

import com.russhwolf.settings.Settings

/** Device-local command IDs only. Search text and command labels are never persisted. */
class CommandPalettePreferences(
    private val settings: Settings = Settings(),
) {
    fun recentEntryIds(): List<String> {
        val encoded = settings.getStringOrNull(RecentEntryIdsKey) ?: return emptyList()
        if (encoded.length > MaxEncodedLength) return emptyList()
        return encoded.split(',').filter(::validEntryId).distinct().take(MaxRecentEntries)
    }

    fun recordSelection(entryId: String): List<String> {
        require(validEntryId(entryId))
        val next = (listOf(entryId) + recentEntryIds().filterNot { it == entryId }).take(MaxRecentEntries)
        settings.putString(RecentEntryIdsKey, next.joinToString(","))
        return next
    }

    private fun validEntryId(id: String): Boolean = id.matches(EntryIdPattern)

    private companion object {
        const val RecentEntryIdsKey = "ui.commandPalette.recentEntryIds.v1"
        const val MaxRecentEntries = 8
        const val MaxEncodedLength = 2048
        val EntryIdPattern = Regex("[A-Za-z0-9][A-Za-z0-9:_-]{0,159}")
    }
}
