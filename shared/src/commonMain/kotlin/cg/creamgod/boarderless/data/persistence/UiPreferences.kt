package cg.creamgod.boarderless.data.persistence

import cg.creamgod.boarderless.designsystem.color.ColorModel
import cg.creamgod.boarderless.data.WorkspaceStorageMode
import cg.creamgod.boarderless.i18n.LanguagePreference
import cg.creamgod.boarderless.domain.model.NodeShape
import cg.creamgod.boarderless.domain.model.TextAppearance
import cg.creamgod.boarderless.domain.model.TextPlacement
import cg.creamgod.boarderless.domain.model.CanvasGridStyle
import cg.creamgod.boarderless.domain.model.CanvasStyle
import com.russhwolf.settings.Settings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class UiPreferences(
    private val settings: Settings = Settings(),
) {
    var workspaceStorageMode: WorkspaceStorageMode?
        get() = WorkspaceStorageMode.fromToken(settings.getStringOrNull(WorkspaceStorageModeKey))
        set(value) { if (value == null) settings.remove(WorkspaceStorageModeKey) else settings.putString(WorkspaceStorageModeKey, value.token) }

    var reduceTransparency: Boolean
        get() = settings.getBoolean(ReduceTransparencyKey, false)
        set(value) = settings.putBoolean(ReduceTransparencyKey, value)

    var reduceMotion: Boolean
        get() = settings.getBoolean(ReduceMotionKey, false)
        set(value) = settings.putBoolean(ReduceMotionKey, value)

    var language: LanguagePreference
        get() = LanguagePreference.fromToken(settings.getStringOrNull(LanguageKey))
        set(value) = settings.putString(LanguageKey, value.token)

    var theme: ThemePreference
        get() = ThemePreference.fromToken(settings.getStringOrNull(ThemeKey))
        set(value) = settings.putString(ThemeKey, value.token)

    var defaultCanvasBackground: String
        get() = settings.getString(DefaultCanvasBackgroundKey, CanvasStyle().backgroundToken)
            .takeIf { it in setOf("default", "warm", "cool") || it.matches(Regex("#[0-9a-f]{6}")) }
            ?: CanvasStyle().backgroundToken
        set(value) {
            require(value in setOf("default", "warm", "cool") || value.matches(Regex("#[0-9a-f]{6}")))
            settings.putString(DefaultCanvasBackgroundKey, value.lowercase())
        }

    var defaultCanvasGridStyle: CanvasGridStyle
        get() = settings.getStringOrNull(DefaultCanvasGridStyleKey)
            ?.let { runCatching { Json.decodeFromString<CanvasGridStyle>(it) }.getOrNull() }
            ?: CanvasGridStyle()
        set(value) = settings.putString(DefaultCanvasGridStyleKey, Json.encodeToString(value))

    var colorPickerModel: ColorModel
        get() =
            settings
                .getStringOrNull(ColorPickerModelKey)
                ?.let { name -> ColorModel.entries.firstOrNull { it.name == name } }
                ?: ColorModel.Hsb
        set(value) = settings.putString(ColorPickerModelKey, value.name)

    var defaultNodeTextSize: Float
        get() = settings.getFloat(DefaultNodeTextSizeKey, 16f).takeIf { it.isFinite() && it in 1f..96f } ?: 16f
        set(value) {
            require(value.isFinite() && value in 1f..96f)
            settings.putFloat(DefaultNodeTextSizeKey, value)
        }

    var defaultNodeShape: NodeShape
        get() = NodeShape.fromToken(settings.getString(DefaultNodeShapeKey, NodeShape.RoundedRectangle.token))
            ?: NodeShape.RoundedRectangle
        set(value) = settings.putString(DefaultNodeShapeKey, value.token)

    var defaultNodeLayout: DefaultNodeLayout
        get() = DefaultNodeLayout.fromToken(settings.getStringOrNull(DefaultNodeLayoutKey))
        set(value) = settings.putString(DefaultNodeLayoutKey, value.token)

    var defaultNodeTextPlacement: TextPlacement
        get() = settings.getStringOrNull(DefaultNodeTextPlacementKey)
            ?.let { encoded -> runCatching { Json.decodeFromString<TextPlacement>(encoded) }.getOrNull() }
            ?: TextPlacement(appearance = TextAppearance(fontSize = defaultNodeTextSize))
        set(value) = settings.putString(DefaultNodeTextPlacementKey, Json.encodeToString(value))

    var exportMaxDimension: Int
        get() = settings.getInt(ExportMaxDimensionKey, DefaultExportMaxDimension)
            .coerceIn(MinExportMaxDimension, MaxExportMaxDimension)
        set(value) {
            require(value in MinExportMaxDimension..MaxExportMaxDimension)
            settings.putInt(ExportMaxDimensionKey, value)
        }

    var exportMaxPixels: Long
        get() = settings.getLong(ExportMaxPixelsKey, DefaultExportMaxPixels)
            .coerceIn(MinExportMaxPixels, MaxExportMaxPixels)
        set(value) {
            require(value in MinExportMaxPixels..MaxExportMaxPixels)
            settings.putLong(ExportMaxPixelsKey, value)
        }

    var scrollZoomSensitivity: Float
        get() = settings.getFloat(ScrollZoomSensitivityKey, DefaultInputSensitivity)
            .takeIf { it.isFinite() && it in MinInputSensitivity..MaxInputSensitivity } ?: DefaultInputSensitivity
        set(value) {
            require(value.isFinite() && value in MinInputSensitivity..MaxInputSensitivity)
            settings.putFloat(ScrollZoomSensitivityKey, value)
        }

    var canvasPanSensitivity: Float
        get() = settings.getFloat(CanvasPanSensitivityKey, DefaultInputSensitivity)
            .takeIf { it.isFinite() && it in MinInputSensitivity..MaxInputSensitivity } ?: DefaultInputSensitivity
        set(value) {
            require(value.isFinite() && value in MinInputSensitivity..MaxInputSensitivity)
            settings.putFloat(CanvasPanSensitivityKey, value)
        }

    var collapsedInspectorSections: Set<String>
        get() =
            settings
                .getStringOrNull(CollapsedInspectorSectionsKey)
                .orEmpty()
                .split(',')
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()
        set(value) =
            settings.putString(
                CollapsedInspectorSectionsKey,
                value
                    .asSequence()
                    .map(String::trim)
                    .filter(String::isNotEmpty)
                    .sorted()
                    .joinToString(","),
            )

    var collapsedPanelSections: Set<String>
        get() =
            settings
                .getStringOrNull(CollapsedPanelSectionsKey)
                .orEmpty()
                .split(',')
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()
        set(value) =
            settings.putString(
                CollapsedPanelSectionsKey,
                value
                    .asSequence()
                    .map(String::trim)
                    .filter(String::isNotEmpty)
                    .sorted()
                    .joinToString(","),
            )

    /** Import presentation only; never stores an upload identity or hides recovery evidence. */
    var collapsedMediaImportSections: Set<String>
        get() = settings.getStringOrNull("ui.media-import.collapsed-sections").orEmpty()
            .split(',').filter { it in setOf("catalog", "advanced") }.toSet()
        set(value) = settings.putString("ui.media-import.collapsed-sections",
            value.filter { it in setOf("catalog", "advanced") }.sorted().joinToString(","))

    private companion object {
        const val WorkspaceStorageModeKey = "ui.workspace.storageMode"
        const val ReduceTransparencyKey = "ui.accessibility.reduceTransparency"
        const val ReduceMotionKey = "ui.accessibility.reduceMotion"
        const val LanguageKey = "ui.language"
        const val ThemeKey = "ui.theme"
        const val DefaultCanvasBackgroundKey = "ui.defaults.canvas.background"
        const val DefaultCanvasGridStyleKey = "ui.defaults.canvas.gridStyle"
        const val ColorPickerModelKey = "ui.colorPicker.model"
        const val CollapsedInspectorSectionsKey = "ui.inspector.collapsedSections"
        const val CollapsedPanelSectionsKey = "ui.panels.collapsedSections"
        const val DefaultNodeTextSizeKey = "ui.defaults.node.textSize"
        const val DefaultNodeShapeKey = "ui.defaults.node.shape"
        const val DefaultNodeLayoutKey = "ui.defaults.node.layout"
        const val DefaultNodeTextPlacementKey = "ui.defaults.node.textPlacement"
        const val ExportMaxDimensionKey = "ui.defaults.export.maxDimension"
        const val ExportMaxPixelsKey = "ui.defaults.export.maxPixels"
        const val ScrollZoomSensitivityKey = "ui.input.scrollZoomSensitivity"
        const val CanvasPanSensitivityKey = "ui.input.canvasPanSensitivity"
        const val DefaultExportMaxDimension = 10_000
        const val DefaultExportMaxPixels = 25_000_000L
        const val MinExportMaxDimension = 512
        const val MaxExportMaxDimension = 10_000
        const val MinExportMaxPixels = 1_000_000L
        const val MaxExportMaxPixels = 25_000_000L
        const val DefaultInputSensitivity = 1f
        const val MinInputSensitivity = 0.1f
        const val MaxInputSensitivity = 2f
    }
}

enum class ThemePreference(val token: String) {
    System("system"), Light("light"), Dark("dark");

    companion object {
        fun fromToken(token: String?): ThemePreference = entries.firstOrNull { it.token == token } ?: System
    }
}

enum class DefaultNodeLayout(val token: String) {
    Horizontal("horizontal"),
    Vertical("vertical"),
    ;

    companion object {
        fun fromToken(token: String?): DefaultNodeLayout = entries.firstOrNull { it.token == token } ?: Horizontal
    }
}
