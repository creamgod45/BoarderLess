package cg.creamgod.boarderless.feature.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cg.creamgod.boarderless.data.WorkspaceStorageMode
import cg.creamgod.boarderless.data.persistence.DefaultNodeLayout
import cg.creamgod.boarderless.data.persistence.ThemePreference
import cg.creamgod.boarderless.data.persistence.KeyboardShortcut
import cg.creamgod.boarderless.data.persistence.KeyboardShortcutAction
import cg.creamgod.boarderless.designsystem.BoarderLessTheme
import cg.creamgod.boarderless.designsystem.ButtonGap
import cg.creamgod.boarderless.designsystem.GlassSurface
import cg.creamgod.boarderless.designsystem.ShellButton
import cg.creamgod.boarderless.designsystem.color.ColorPickerWindow
import cg.creamgod.boarderless.designsystem.color.ColorSwatchOption
import cg.creamgod.boarderless.designsystem.color.RgbColor
import cg.creamgod.boarderless.domain.model.NodeShape
import cg.creamgod.boarderless.domain.model.CanvasGridStyle
import cg.creamgod.boarderless.domain.model.TextPlacement
import cg.creamgod.boarderless.i18n.AppLanguage
import cg.creamgod.boarderless.i18n.LanguagePreference
import cg.creamgod.boarderless.i18n.Strings

private enum class PreferencesSection { General, Shortcuts, Sensitivity, Online, Storage, Defaults }
private enum class StorageTab { Local, Online }

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun PreferencesDialog(
    languagePreference: LanguagePreference,
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    languages: List<AppLanguage>,
    onLanguagePreferenceChange: (LanguagePreference) -> Unit,
    onlineStatus: String,
    storageMode: WorkspaceStorageMode?,
    localStorageStatus: String,
    onlineStorageStatus: String,
    savedStatus: String,
    pendingSaveCount: Int,
    appVersion: String,
    defaultNodeTextPlacement: TextPlacement,
    defaultCanvasBackground: String,
    defaultCanvasGridStyle: CanvasGridStyle,
    defaultNodeShape: NodeShape,
    defaultNodeLayout: DefaultNodeLayout,
    keyboardShortcuts: Map<KeyboardShortcutAction, KeyboardShortcut?>,
    scrollZoomSensitivity: Float,
    canvasPanSensitivity: Float,
    exportMaxDimension: Int,
    exportMaxPixels: Long,
    onDefaultNodeTextPlacementChange: (TextPlacement) -> Unit,
    onDefaultCanvasBackgroundChange: (String) -> Unit,
    onDefaultCanvasGridStyleChange: (CanvasGridStyle) -> Unit,
    onDefaultNodeShapeChange: (NodeShape) -> Unit,
    onDefaultNodeLayoutChange: (DefaultNodeLayout) -> Unit,
    onKeyboardShortcutChange: (KeyboardShortcutAction, KeyboardShortcut?) -> Boolean,
    onResetKeyboardShortcuts: () -> Unit,
    onScrollZoomSensitivityChange: (Float) -> Unit,
    onCanvasPanSensitivityChange: (Float) -> Unit,
    onExportMaxDimensionChange: (Int) -> Unit,
    onExportMaxPixelsChange: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = BoarderLessTheme.colors
    var section by remember { mutableStateOf(PreferencesSection.General) }
    var storageTab by remember { mutableStateOf(StorageTab.Local) }
    var recordingAction by remember { mutableStateOf<KeyboardShortcutAction?>(null) }
    var shortcutError by remember { mutableStateOf(false) }
    var pickingCanvasColor by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.24f)).clickable(onClick = onDismiss),
        )
        GlassSurface(
            Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        BasicText(Strings.preferences.title(), style = TextStyle(color = colors.contentText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold))
                        BasicText(Strings.preferences.hint(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                    }
                    ShellButton(Strings.common.close(), onClick = onDismiss)
                }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    PreferencesSection.entries.forEach { item ->
                        ShellButton(
                            label = sectionLabel(item),
                            compact = true,
                            accent = section == item,
                            onClick = { section = item },
                        )
                    }
                }
                Column(
                    Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (section) {
                        PreferencesSection.General -> {
                            PreferenceHeading(Strings.preferences.language(), Strings.preferences.languageHint())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap), verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                ShellButton(
                                    Strings.preferences.followSystemLanguage(),
                                    accent = languagePreference == LanguagePreference.System,
                                    onClick = { onLanguagePreferenceChange(LanguagePreference.System) },
                                )
                                languages.forEach { language ->
                                    ShellButton(
                                        language.nativeName,
                                        accent = languagePreference.token.equals(language.tag, ignoreCase = true),
                                        onClick = { onLanguagePreferenceChange(LanguagePreference.of(language)) },
                                    )
                                }
                            }
                            PreferenceHeading(Strings.preferences.theme(), Strings.preferences.themeHint())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap), verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                listOf(
                                    ThemePreference.System to Strings.preferences.themeSystem(),
                                    ThemePreference.Light to Strings.preferences.themeLight(),
                                    ThemePreference.Dark to Strings.preferences.themeDark(),
                                ).forEach { (theme, label) ->
                                    ShellButton(label, accent = themePreference == theme, onClick = { onThemePreferenceChange(theme) })
                                }
                            }
                            PreferenceHeading(Strings.preferences.defaultCanvasBackground(), Strings.preferences.defaultCanvasBackgroundHint())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap), verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                listOf(
                                    "default" to Strings.canvasBackground.default(),
                                    "warm" to Strings.canvasBackground.warm(),
                                    "cool" to Strings.canvasBackground.cool(),
                                ).forEach { (token, label) ->
                                    ShellButton(label, accent = defaultCanvasBackground == token,
                                        onClick = { onDefaultCanvasBackgroundChange(token) })
                                }
                                ShellButton(Strings.colorPicker.customColor(), accent = defaultCanvasBackground.startsWith("#"),
                                    onClick = { pickingCanvasColor = true })
                            }
                            PreferenceHeading(Strings.preferences.defaultGridStyle(), Strings.preferences.defaultGridStyleHint())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap), verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                listOf(
                                    "none" to Strings.canvasBackground.gridNone(),
                                    "lines" to Strings.canvasBackground.gridLines(),
                                    "dots" to Strings.canvasBackground.gridDots(),
                                ).forEach { (pattern, label) ->
                                    ShellButton(label, accent = defaultCanvasGridStyle.pattern == pattern,
                                        onClick = { onDefaultCanvasGridStyleChange(defaultCanvasGridStyle.copy(pattern = pattern)) })
                                }
                            }
                            PreferenceHeading(Strings.preferences.version(), Strings.preferences.versionHint())
                            PreferenceValue(Strings.preferences.version(), "BoarderLess $appVersion")
                        }

                        PreferencesSection.Shortcuts -> {
                            PreferenceHeading(Strings.preferences.shortcuts(), Strings.preferences.shortcutsHint())
                            KeyboardShortcutAction.entries.forEach { action ->
                                val shortcut = keyboardShortcuts[action]
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                    BasicText(shortcutActionLabel(action), modifier = Modifier.weight(1f),
                                        style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                                    ShellButton(
                                        label = if (recordingAction == action) Strings.preferences.shortcutListening()
                                            else shortcut?.let(::shortcutLabel) ?: Strings.preferences.shortcutNotSet(),
                                        compact = true,
                                        accent = recordingAction == action,
                                        onClick = { recordingAction = action; shortcutError = false },
                                        modifier = Modifier.focusable().onPreviewKeyEvent { event ->
                                            if (recordingAction != action || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                            if (event.key == Key.Escape) {
                                                recordingAction = null
                                                shortcutError = false
                                                return@onPreviewKeyEvent true
                                            }
                                            if (event.key in setOf(Key.CtrlLeft, Key.CtrlRight, Key.MetaLeft, Key.MetaRight,
                                                    Key.AltLeft, Key.AltRight, Key.ShiftLeft, Key.ShiftRight)) {
                                                return@onPreviewKeyEvent true
                                            }
                                            val captured = event.key.toShortcut(event.isMetaPressed || event.isCtrlPressed, event.isShiftPressed, event.isAltPressed)
                                            if (onKeyboardShortcutChange(action, captured)) {
                                                recordingAction = null
                                                shortcutError = false
                                            } else {
                                                shortcutError = true
                                            }
                                            true
                                        },
                                    )
                                    ShellButton(Strings.preferences.shortcutRemove(), compact = true, enabled = shortcut != null,
                                        onClick = {
                                            onKeyboardShortcutChange(action, null)
                                            recordingAction = null
                                            shortcutError = false
                                        })
                                }
                            }
                            if (shortcutError) {
                                BasicText(Strings.preferences.shortcutConflict(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                            }
                            ShellButton(Strings.preferences.shortcutRestoreDefaults(), onClick = {
                                onResetKeyboardShortcuts()
                                recordingAction = null
                                shortcutError = false
                            })
                        }

                        PreferencesSection.Sensitivity -> {
                            PreferenceHeading(Strings.preferences.inputSensitivity(), Strings.preferences.inputSensitivityHint())
                            PreferenceHeading(Strings.preferences.scrollZoomSensitivity(), Strings.preferences.scrollZoomSensitivityHint())
                            SensitivityControl(scrollZoomSensitivity, onScrollZoomSensitivityChange)
                            PreferenceHeading(Strings.preferences.canvasPanSensitivity(), Strings.preferences.canvasPanSensitivityHint())
                            SensitivityControl(canvasPanSensitivity, onCanvasPanSensitivityChange)
                        }

                        PreferencesSection.Online -> {
                            PreferenceHeading(Strings.preferences.onlineStatus(), Strings.preferences.onlineStatusHint())
                            PreferenceValue(Strings.preferences.connection(), onlineStatus)
                            PreferenceValue(Strings.preferences.saveStatus(), savedStatus)
                            PreferenceValue(Strings.preferences.pendingChanges(), Strings.preferences.pendingCount(pendingSaveCount))
                        }

                        PreferencesSection.Storage -> {
                            PreferenceHeading(Strings.preferences.storageStatus(), Strings.preferences.storageStatusHint())
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                ShellButton(Strings.preferences.local(), accent = storageTab == StorageTab.Local, onClick = { storageTab = StorageTab.Local })
                                ShellButton(Strings.preferences.online(), accent = storageTab == StorageTab.Online, onClick = { storageTab = StorageTab.Online })
                            }
                            when (storageTab) {
                                StorageTab.Local -> {
                                    PreferenceValue(Strings.preferences.local(), localStorageStatus)
                                    PreferenceValue(Strings.preferences.currentMode(), storageMode?.let { modeLabel(it) } ?: Strings.preferences.notAvailable())
                                    PreferenceValue(Strings.preferences.saveStatus(), savedStatus)
                                    PreferenceValue(Strings.preferences.pendingChanges(), Strings.preferences.pendingCount(pendingSaveCount))
                                }
                                StorageTab.Online -> {
                                    PreferenceValue(Strings.preferences.online(), onlineStorageStatus)
                                    PreferenceValue(Strings.preferences.connection(), onlineStatus)
                                    PreferenceValue(Strings.preferences.saveStatus(), savedStatus)
                                    PreferenceValue(Strings.preferences.pendingChanges(), Strings.preferences.pendingCount(pendingSaveCount))
                                }
                            }
                        }

                        PreferencesSection.Defaults -> {
                            PreferenceHeading(Strings.preferences.defaultActions(), Strings.preferences.defaultActionsHint())
                            PreferenceHeading(Strings.preferences.nodeTab(), Strings.preferences.nodeDefaultsHint())
                            PreferenceHeading(Strings.preferences.defaultNodeTextLayout(), Strings.preferences.defaultNodeTextLayoutHint())
                            TextPlacementSettings(defaultNodeTextPlacement, enabled = true) { placement ->
                                onDefaultNodeTextPlacementChange(placement ?: TextPlacement())
                            }
                            BasicText(Strings.preferences.defaultNodeShape(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap), verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                NodeShape.entries.forEach { shape ->
                                    ShellButton(
                                        nodeShapeLabel(shape),
                                        compact = true,
                                        accent = defaultNodeShape == shape,
                                        onClick = { onDefaultNodeShapeChange(shape) },
                                    )
                                }
                            }
                            BasicText(Strings.preferences.defaultNodeLayout(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                ShellButton(Strings.preferences.horizontal(), accent = defaultNodeLayout == DefaultNodeLayout.Horizontal,
                                    onClick = { onDefaultNodeLayoutChange(DefaultNodeLayout.Horizontal) })
                                ShellButton(Strings.preferences.vertical(), accent = defaultNodeLayout == DefaultNodeLayout.Vertical,
                                    onClick = { onDefaultNodeLayoutChange(DefaultNodeLayout.Vertical) })
                            }
                            PreferenceHeading(Strings.preferences.exportSafety(), Strings.preferences.exportSafetyHint())
                            BasicText(Strings.preferences.exportMaxDimension(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                ShellButton("−", enabled = exportMaxDimension > 512,
                                    onClick = { onExportMaxDimensionChange((exportMaxDimension - 512).coerceAtLeast(512)) })
                                BasicText(Strings.preferences.exportDimensionValue(exportMaxDimension), style = TextStyle(color = colors.contentText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
                                ShellButton("+", enabled = exportMaxDimension < 10_000,
                                    onClick = { onExportMaxDimensionChange((exportMaxDimension + 512).coerceAtMost(10_000)) })
                            }
                            BasicText(Strings.preferences.exportMaxPixels(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
                                ShellButton("−", enabled = exportMaxPixels > 1_000_000L,
                                    onClick = { onExportMaxPixelsChange((exportMaxPixels - 1_000_000L).coerceAtLeast(1_000_000L)) })
                                BasicText(Strings.preferences.exportPixelsValue(exportMaxPixels / 1_000_000L), style = TextStyle(color = colors.contentText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
                                ShellButton("+", enabled = exportMaxPixels < 25_000_000L,
                                    onClick = { onExportMaxPixelsChange((exportMaxPixels + 1_000_000L).coerceAtMost(25_000_000L)) })
                            }
                        }
                    }
                }
            }
        }
        if (pickingCanvasColor) {
            val pickerColors = BoarderLessTheme.colors
            val initialRgb = customNodeColor(defaultCanvasBackground)
                ?: canvasBackgroundColor(defaultCanvasBackground, pickerColors).let { RgbColor(it.red, it.green, it.blue) }
            ColorPickerWindow(
                initialToken = defaultCanvasBackground,
                initialColor = initialRgb,
                presets = CanvasBackgroundPresetTokens.map { token ->
                    ColorSwatchOption(token, canvasBackgroundLabel(token), presetCanvasBackground(token, pickerColors))
                },
                recentColors = emptyList(),
                model = cg.creamgod.boarderless.designsystem.color.ColorModel.Hsb,
                onModelChange = {},
                onPreview = {},
                onApply = { token ->
                    onDefaultCanvasBackgroundChange(token)
                    pickingCanvasColor = false
                },
                onCancel = { pickingCanvasColor = false },
                onEditingChange = {},
                modifier = Modifier.align(Alignment.Center).padding(12.dp),
                title = Strings.preferences.defaultCanvasBackground(),
            )
        }
    }
}

@Composable
private fun PreferenceHeading(title: String, hint: String) {
    val colors = BoarderLessTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        BasicText(title, style = TextStyle(color = colors.contentText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
        BasicText(hint, style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
    }
}

@Composable
private fun PreferenceValue(label: String, value: String) {
    val colors = BoarderLessTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.canvas.copy(alpha = 0.55f)).padding(11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
        BasicText(value, style = TextStyle(color = colors.contentText, fontSize = 12.sp, fontWeight = FontWeight.Medium))
    }
}

@Composable
private fun sectionLabel(section: PreferencesSection): String = when (section) {
    PreferencesSection.General -> Strings.preferences.general()
    PreferencesSection.Shortcuts -> Strings.preferences.shortcuts()
    PreferencesSection.Sensitivity -> Strings.preferences.inputSensitivity()
    PreferencesSection.Online -> Strings.preferences.onlineStatus()
    PreferencesSection.Storage -> Strings.preferences.storageStatus()
    PreferencesSection.Defaults -> Strings.preferences.defaultActions()
}

@Composable
private fun SensitivityControl(value: Float, onChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
        ShellButton("−", compact = true, enabled = value > 0.1f,
            onClick = { onChange((value - 0.1f).coerceAtLeast(0.1f)) })
        BasicText(Strings.preferences.sensitivityValue((value * 100f).toInt()),
            style = TextStyle(color = BoarderLessTheme.colors.contentText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
        ShellButton("+", compact = true, enabled = value < 2f,
            onClick = { onChange((value + 0.1f).coerceAtMost(2f)) })
    }
}

@Composable
private fun shortcutActionLabel(action: KeyboardShortcutAction): String = when (action) {
    KeyboardShortcutAction.Search -> Strings.preferences.shortcutSearch()
    KeyboardShortcutAction.CommandPalette -> Strings.preferences.shortcutPalette()
    KeyboardShortcutAction.NewNode -> Strings.preferences.shortcutNewNode()
    KeyboardShortcutAction.Undo -> Strings.preferences.shortcutUndo()
    KeyboardShortcutAction.Redo -> Strings.preferences.shortcutRedo()
    KeyboardShortcutAction.Delete -> Strings.preferences.shortcutDelete()
    KeyboardShortcutAction.SelectAll -> Strings.preferences.shortcutSelectAll()
    KeyboardShortcutAction.Cut -> Strings.preferences.shortcutCut()
    KeyboardShortcutAction.Copy -> Strings.preferences.shortcutCopy()
    KeyboardShortcutAction.Paste -> Strings.preferences.shortcutPaste()
    KeyboardShortcutAction.Duplicate -> Strings.preferences.shortcutDuplicate()
}

private fun shortcutLabel(shortcut: KeyboardShortcut): String = buildList {
    if (shortcut.command) add("⌘/Ctrl")
    if (shortcut.alt) add("Alt")
    if (shortcut.shift) add("Shift")
    add(shortcutKeyLabel(shortcut.keyCode))
}.joinToString("+")

private fun shortcutKeyLabel(keyCode: Long): String = listOf(
    Key.A to "A", Key.B to "B", Key.C to "C", Key.D to "D", Key.E to "E", Key.F to "F",
    Key.G to "G", Key.H to "H", Key.I to "I", Key.J to "J", Key.K to "K", Key.L to "L",
    Key.M to "M", Key.N to "N", Key.O to "O", Key.P to "P", Key.Q to "Q", Key.R to "R",
    Key.S to "S", Key.T to "T", Key.U to "U", Key.V to "V", Key.W to "W", Key.X to "X",
    Key.Y to "Y", Key.Z to "Z", Key.Backspace to "Backspace", Key.Delete to "Delete",
    Key.Enter to "Enter", Key.Spacebar to "Space", Key.DirectionLeft to "←", Key.DirectionRight to "→",
    Key.DirectionUp to "↑", Key.DirectionDown to "↓",
).firstOrNull { it.first.keyCode == keyCode }?.second ?: "Key $keyCode"

private fun Key.toShortcut(command: Boolean, shift: Boolean, alt: Boolean) =
    KeyboardShortcut(keyCode = keyCode, command = command, shift = shift, alt = alt)

@Composable
private fun modeLabel(mode: WorkspaceStorageMode): String = when (mode) {
    WorkspaceStorageMode.Local -> Strings.preferences.local()
    WorkspaceStorageMode.Server -> Strings.preferences.online()
}
