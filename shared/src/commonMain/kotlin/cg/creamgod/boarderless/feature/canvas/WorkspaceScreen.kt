package cg.creamgod.boarderless.feature.canvas

import cg.creamgod.boarderless.data.persistence.awaited

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cg.creamgod.boarderless.data.AssetImportCoordinator
import cg.creamgod.boarderless.data.AssetImportStage
import cg.creamgod.boarderless.data.AssetStatus
import cg.creamgod.boarderless.data.AssetTransferSource
import cg.creamgod.boarderless.data.DraftBackupResult
import cg.creamgod.boarderless.data.DraftBackupRuntime
import cg.creamgod.boarderless.data.DraftImportRuntime
import cg.creamgod.boarderless.data.GifAnimation
import cg.creamgod.boarderless.data.MediaImportRuntime
import cg.creamgod.boarderless.data.MediaPlaybackActivity
import cg.creamgod.boarderless.data.PendingReceiptStatus
import cg.creamgod.boarderless.data.PendingWorkspaceChange
import cg.creamgod.boarderless.data.PendingWorkspaceDraft
import cg.creamgod.boarderless.data.RecentWorkspaceStore
import cg.creamgod.boarderless.data.RecentWorkspacesPublisher
import cg.creamgod.boarderless.data.VideoPlayback
import cg.creamgod.boarderless.data.VideoPlaybackLease
import cg.creamgod.boarderless.data.VideoPlaybackState
import cg.creamgod.boarderless.data.WorkspaceActivity
import cg.creamgod.boarderless.data.WorkspaceAsset
import cg.creamgod.boarderless.data.WorkspaceDraftReview
import cg.creamgod.boarderless.data.WorkspaceLaunchRequests
import cg.creamgod.boarderless.data.WorkspaceMember
import cg.creamgod.boarderless.data.WorkspaceMemberRole
import cg.creamgod.boarderless.data.WorkspacePresenceState
import cg.creamgod.boarderless.data.WorkspaceSession
import cg.creamgod.boarderless.data.WorkspaceCollaborationTransport
import cg.creamgod.boarderless.data.WorkspaceSubmissionQueue
import cg.creamgod.boarderless.data.WorkspaceSubmissionStep
import cg.creamgod.boarderless.data.WorkspaceSummary
import cg.creamgod.boarderless.data.acceptWorkspacePresence
import cg.creamgod.boarderless.data.ai.AiProbeFailure
import cg.creamgod.boarderless.data.ai.AiProbePreflightException
import cg.creamgod.boarderless.data.awaitActiveWorkspaceRefresh
import cg.creamgod.boarderless.data.canEditContent
import cg.creamgod.boarderless.data.canPublishDraftReview
import cg.creamgod.boarderless.data.checkDraftMergeProposal
import cg.creamgod.boarderless.data.collectActiveWorkspacePresence
import cg.creamgod.boarderless.data.exportWorkspaceDraftBackup
import cg.creamgod.boarderless.data.inspectWorkspaceDraftBackup
import cg.creamgod.boarderless.data.mediaActivityAllowsPublication
import cg.creamgod.boarderless.data.persistence.CanvasDisplaySettings
import cg.creamgod.boarderless.data.persistence.CanvasPreferences
import cg.creamgod.boarderless.data.persistence.CommandPalettePreferences
import cg.creamgod.boarderless.data.persistence.DefaultNodeLayout
import cg.creamgod.boarderless.data.persistence.KeyboardShortcutAction
import cg.creamgod.boarderless.data.persistence.KeyboardShortcutPreferences
import cg.creamgod.boarderless.data.persistence.QuickScheme
import cg.creamgod.boarderless.data.persistence.QuickSchemeStore
import cg.creamgod.boarderless.data.persistence.UiPreferences
import cg.creamgod.boarderless.data.persistence.ThemePreference
import cg.creamgod.boarderless.data.playGifFrames
import cg.creamgod.boarderless.data.presencePublicationIsLive
import cg.creamgod.boarderless.data.publishWorkspacePresence
import cg.creamgod.boarderless.data.refreshDraftMergeReview
import cg.creamgod.boarderless.data.remote.AssetTransferUnavailableException
import cg.creamgod.boarderless.data.remote.BackendAssetTransferGateway
import cg.creamgod.boarderless.data.remote.BackendContractException
import cg.creamgod.boarderless.data.remote.BackendHttpException
import cg.creamgod.boarderless.data.remote.BackendWorkspaceRepository
import cg.creamgod.boarderless.data.remote.BackendRealtimeOwner
import cg.creamgod.boarderless.data.remote.BackendRealtimeStatus
import cg.creamgod.boarderless.data.remote.isWorkspaceAccessLoss
import cg.creamgod.boarderless.data.remote.GiphyClient
import cg.creamgod.boarderless.data.remote.durableReference
import cg.creamgod.boarderless.data.remote.randomUuid
import cg.creamgod.boarderless.data.remote.requiresWorkspaceReconnectAfterFailedSubmission
import cg.creamgod.boarderless.data.selectWorkspaceDraftBackup
import cg.creamgod.boarderless.data.shouldApplyRemoteRefresh
import cg.creamgod.boarderless.data.submitNextWorkspaceChange
import cg.creamgod.boarderless.data.toBackupJson
import cg.creamgod.boarderless.data.workspaceCatchUpRequests
import cg.creamgod.boarderless.data.workspacePresenceIntent
import cg.creamgod.boarderless.designsystem.BoarderLessColors
import cg.creamgod.boarderless.designsystem.BoarderLessTheme
import cg.creamgod.boarderless.designsystem.ButtonGap
import cg.creamgod.boarderless.designsystem.GlassSurface
import cg.creamgod.boarderless.designsystem.LocalGlassHazeState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import cg.creamgod.boarderless.designsystem.ShellButton
import cg.creamgod.boarderless.designsystem.ShellIcon
import cg.creamgod.boarderless.designsystem.color.ColorPickerWindow
import cg.creamgod.boarderless.designsystem.color.ColorSwatchButton
import cg.creamgod.boarderless.designsystem.color.ColorSwatchOption
import cg.creamgod.boarderless.designsystem.color.RgbColor
import cg.creamgod.boarderless.designsystem.horizontalScrollWithMouseWheel
import cg.creamgod.boarderless.domain.history.CreateObjectsOperation
import cg.creamgod.boarderless.domain.history.CreateRelationsOperation
import cg.creamgod.boarderless.domain.history.DeleteObjectsOperation
import cg.creamgod.boarderless.domain.history.DeleteRelationsOperation
import cg.creamgod.boarderless.domain.history.EditTextOperation
import cg.creamgod.boarderless.domain.history.GroupFrameAttributes
import cg.creamgod.boarderless.domain.history.GroupFrameAttributesChange
import cg.creamgod.boarderless.domain.history.HistoryResult
import cg.creamgod.boarderless.domain.history.MediaNodeAttributes
import cg.creamgod.boarderless.domain.history.MediaNodeAttributesChange
import cg.creamgod.boarderless.domain.history.ParentChange
import cg.creamgod.boarderless.domain.history.RelationAttributes
import cg.creamgod.boarderless.domain.history.RelationAttributesChange
import cg.creamgod.boarderless.domain.history.ReparentObjectsOperation
import cg.creamgod.boarderless.domain.history.TextChange
import cg.creamgod.boarderless.domain.history.TextNodeAttributes
import cg.creamgod.boarderless.domain.history.TextNodeAttributesChange
import cg.creamgod.boarderless.domain.history.TransactionOperation
import cg.creamgod.boarderless.domain.history.TransformChange
import cg.creamgod.boarderless.domain.history.TransformObjectsOperation
import cg.creamgod.boarderless.domain.history.UpdateGroupFrameAttributesOperation
import cg.creamgod.boarderless.domain.history.UpdateMediaNodeAttributesOperation
import cg.creamgod.boarderless.domain.history.UpdateRelationAttributesOperation
import cg.creamgod.boarderless.domain.history.UpdateTextNodeAttributesOperation
import cg.creamgod.boarderless.domain.history.WorkspaceHistory
import cg.creamgod.boarderless.domain.history.WorkspaceOperation
import cg.creamgod.boarderless.domain.model.CanvasObject
import cg.creamgod.boarderless.domain.model.CanvasObjectId
import cg.creamgod.boarderless.domain.model.CanvasSize
import cg.creamgod.boarderless.domain.model.CanvasTransform
import cg.creamgod.boarderless.domain.model.GroupFrame
import cg.creamgod.boarderless.domain.model.MediaKind
import cg.creamgod.boarderless.domain.model.MediaNode
import cg.creamgod.boarderless.domain.model.NodeShape
import cg.creamgod.boarderless.domain.model.Relation
import cg.creamgod.boarderless.domain.model.RelationDirection
import cg.creamgod.boarderless.domain.model.RelationId
import cg.creamgod.boarderless.domain.model.TextNode
import cg.creamgod.boarderless.domain.model.TextAnchor
import cg.creamgod.boarderless.domain.model.TextPlacement
import cg.creamgod.boarderless.domain.model.Vec2
import cg.creamgod.boarderless.domain.model.VectorPath
import cg.creamgod.boarderless.domain.model.Viewport
import cg.creamgod.boarderless.domain.model.Workspace
import cg.creamgod.boarderless.domain.model.WorkspaceId
import cg.creamgod.boarderless.AppVersion
import cg.creamgod.boarderless.domain.model.containsFill
import cg.creamgod.boarderless.domain.model.containsStroke
import cg.creamgod.boarderless.i18n.LanguagePreference
import cg.creamgod.boarderless.i18n.Localization
import cg.creamgod.boarderless.i18n.Strings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.TimeSource

private const val GridSize = 32f

private data class Marquee(
    val start: Vec2,
    val end: Vec2,
)

private data class AlignmentGuides(
    val verticalWorldX: Float? = null,
    val horizontalWorldY: Float? = null,
)

private data class ConnectionDragPreview(
    val sourceId: CanvasObjectId,
    val startScreen: Vec2,
    val endScreen: Vec2,
    val targetId: CanvasObjectId?,
)

internal data class AlignmentSnapResult(
    val delta: Vec2,
    val verticalWorldX: Float? = null,
    val horizontalWorldY: Float? = null,
)

internal fun selectionAfterObjectTap(
    selectedIds: Set<CanvasObjectId>,
    objectId: CanvasObjectId,
    additive: Boolean,
): Set<CanvasObjectId> =
    when {
        !additive -> setOf(objectId)
        objectId in selectedIds -> selectedIds - objectId
        else -> selectedIds + objectId
    }

internal fun hierarchyAwareSelectionAfterObjectTap(
    selectedIds: Set<CanvasObjectId>,
    objectId: CanvasObjectId,
    additive: Boolean,
    objectsById: Map<CanvasObjectId, CanvasObject>,
): Set<CanvasObjectId> {
    val next = selectionAfterObjectTap(selectedIds, objectId, additive)
    if (!additive || objectId !in next) return next

    fun hasAncestor(
        objectToCheck: CanvasObjectId,
        possibleAncestor: CanvasObjectId,
    ): Boolean {
        val visited = mutableSetOf<CanvasObjectId>()
        var parentId = objectsById[objectToCheck]?.parentId
        while (parentId != null && visited.add(parentId)) {
            if (parentId == possibleAncestor) return true
            parentId = objectsById[parentId]?.parentId
        }
        return false
    }

    return next.filterTo(linkedSetOf()) { selectedId ->
        selectedId == objectId ||
            (!hasAncestor(selectedId, objectId) && !hasAncestor(objectId, selectedId))
    }
}

internal fun topLevelSelectionIds(objects: Collection<CanvasObject>): Set<CanvasObjectId> =
    objects
        .filterTo(mutableListOf()) { it.parentId == null }
        .mapTo(linkedSetOf(), CanvasObject::id)

internal fun usesCompactCanvasLayout(
    widthPixels: Int,
    heightPixels: Int,
    density: Float,
): Boolean {
    if (widthPixels <= 0 || heightPixels <= 0 || density <= 0f) return false
    val widthDp = widthPixels / density
    val heightDp = heightPixels / density
    return widthDp < 720f || heightDp < 600f
}

internal fun shouldShowDesktopCanvasToolbar(
    widthPixels: Int,
    heightPixels: Int,
    density: Float,
): Boolean =
    widthPixels > 0 && heightPixels > 0 && density > 0f &&
        !usesCompactCanvasLayout(widthPixels, heightPixels, density)

internal fun transformHandleTouchTargetDp(largeTouchTargets: Boolean): Float = if (largeTouchTargets) 44f else 18f

internal fun transformHandleVisualSizeDp(largeTouchTargets: Boolean): Float = if (largeTouchTargets) 22f else 18f

internal fun compactInspectorWidthDp(
    widthPixels: Int,
    density: Float,
): Float = if (widthPixels <= 0 || density <= 0f) 284f else min(284f, max(160f, widthPixels / density - 24f))

internal fun compactBottomSheetWidthDp(
    widthPixels: Int,
    density: Float,
): Float = if (widthPixels <= 0 || density <= 0f) 320f else min(560f, max(120f, widthPixels / density - 16f))

internal fun emptyCanvasCardWidthDp(
    widthPixels: Int,
    density: Float,
    compactLayout: Boolean,
): Float =
    when {
        !compactLayout || widthPixels <= 0 || density <= 0f -> 360f
        else -> min(360f, max(120f, widthPixels / density - 24f))
    }

internal fun compactStatusMaxWidthDp(
    widthPixels: Int,
    density: Float,
): Float = if (widthPixels <= 0 || density <= 0f) 320f else min(360f, max(120f, widthPixels / density - 32f))

internal fun compactSheetExpandedAfterDrag(
    expanded: Boolean,
    dragYPixels: Float,
    density: Float,
): Boolean {
    if (!dragYPixels.isFinite() || !density.isFinite() || density <= 0f) return expanded
    val threshold = 32f * density
    return when {
        dragYPixels <= -threshold -> true
        dragYPixels >= threshold -> false
        else -> expanded
    }
}

internal fun shouldShowStatusOverlay(
    compactModalVisible: Boolean,
    commandPaletteVisible: Boolean,
): Boolean = !compactModalVisible && !commandPaletteVisible

internal fun shouldShowCompactMenuEntry(
    compactLayout: Boolean,
    compactModalVisible: Boolean,
    commandPaletteVisible: Boolean,
): Boolean = compactLayout && !compactModalVisible && !commandPaletteVisible

internal data class WorkspaceChangePolicy(
    val sessionAvailable: Boolean,
    val connectionFailed: Boolean = false,
    val switchInProgress: Boolean = false,
    val syncInProgress: Boolean = false,
    val pendingSaveCount: Int = 0,
    val nodeEditing: Boolean = false,
    val contentInspectorEditing: Boolean = false,
    val pendingNodeDraft: Boolean = false,
    val objectDragActive: Boolean = false,
    val transformActive: Boolean = false,
    val connectionDragActive: Boolean = false,
    val marqueeActive: Boolean = false,
    val libraryDragActive: Boolean = false,
    val mediaImportActive: Boolean = false,
) {
    init {
        require(pendingSaveCount >= 0) { "Pending save count cannot be negative" }
    }

    val allowed: Boolean
        get() =
            sessionAvailable &&
                !connectionFailed &&
                !switchInProgress &&
                !syncInProgress &&
                pendingSaveCount == 0 &&
                !nodeEditing &&
                !contentInspectorEditing &&
                !pendingNodeDraft &&
                !objectDragActive &&
                !transformActive &&
                !connectionDragActive &&
                !marqueeActive &&
                !libraryDragActive &&
                !mediaImportActive
}

private data class BuiltInComponent(
    val entry: ComponentLibraryEntry,
    val payload: ClipboardPayload,
)

private data class LibraryDragPreview(
    val title: String,
    val screenPosition: Vec2,
)

/** One button of the compact canvas menu. */
private data class CompactMenuItem(
    val label: String,
    val icon: ShellIcon,
    val action: () -> Unit,
)

private fun relationIntentLabel(intent: String): String =
    when (intent) {
        "relates" -> Strings.objects.relates()
        "supports" -> Strings.objects.supports()
        "conflicts" -> Strings.objects.conflicts()
        else -> intent.replaceFirstChar { it.uppercase() }
    }

private fun workspaceRoleLabel(role: String): String =
    when (role) {
        "owner" -> Strings.roles.owner()
        "editor" -> Strings.roles.editor()
        "commenter" -> Strings.roles.commenter()
        "viewer" -> Strings.roles.viewer()
        "current" -> Strings.roles.current()
        else -> role
    }

/** The 24 shapes of docs/SHAPE_LIBRARY_SPEC.md with their default sizes (dp times density). */
private fun expansionShapes(density: Float): List<Pair<NodeShape, Pair<Float, Float>>> {
    fun size(width: Float, height: Float) = width * density to height * density
    val standard = size(160f, 100f)
    return listOf(
        NodeShape.Semicircle to standard, NodeShape.Ring to size(120f, 120f), NodeShape.Heptagon to standard,
        NodeShape.Heart to size(120f, 120f), NodeShape.Lightning to standard, NodeShape.Crescent to size(120f, 120f),
        NodeShape.PredefinedProcess to standard, NodeShape.InternalStorage to standard, NodeShape.Delay to standard,
        NodeShape.OrJunction to size(72f, 72f), NodeShape.SummingJunction to size(72f, 72f),
        NodeShape.OffPageConnector to standard, NodeShape.Display to standard, NodeShape.MultiDocument to standard,
        NodeShape.CalloutRound to standard, NodeShape.CalloutRect to standard, NodeShape.Note to standard,
        NodeShape.BraceLeft to size(40f, 160f), NodeShape.BraceRight to size(40f, 160f),
        NodeShape.Folder to standard, NodeShape.Window to standard, NodeShape.Cloud to standard,
        NodeShape.Server to standard, NodeShape.Person to size(72f, 72f),
    )
}

private fun builtInComponents(density: Float): List<BuiltInComponent> {
    val nodeWidth = 240f * density
    val nodeHeight = 116f * density
    val gapX = 72f * density
    val gapY = 84f * density

    fun node(
        id: String,
        x: Float,
        y: Float,
        text: String,
        color: String = "paper",
        shape: NodeShape = NodeShape.RoundedRectangle,
        parentId: String? = null,
        zOffset: Long = 0,
        width: Float = nodeWidth,
        height: Float = nodeHeight,
    ) = ClipboardNode(
        originalId = id,
        x = x,
        y = y,
        width = width,
        height = height,
        rotationDegrees = 0f,
        text = text,
        colorToken = color,
        shapeToken = shape.token,
        parentOriginalId = parentId,
        zOffset = zOffset,
    )

    fun relation(
        source: String,
        target: String,
        intent: String = "relates",
    ) = ClipboardRelation(
        sourceId = source,
        targetId = target,
        direction = RelationDirection.Forward.name,
        intent = intent,
    )

    fun shapeComponent(
        id: String,
        title: String,
        description: String,
        text: String,
        color: String,
        shape: NodeShape,
        width: Float = nodeWidth,
        height: Float = nodeHeight,
    ) = BuiltInComponent(
        entry =
            ComponentLibraryEntry(
                id = id,
                title = title,
                description = description,
                colorToken = color,
                shape = shape,
            ),
        payload =
            ClipboardPayload(
                nodes = listOf(node(id, 0f, 0f, text, color, shape, width = width, height = height)),
            ),
    )
    return listOf(
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "thought",
                    title = Strings.library.thoughtCard(),
                    description = Strings.library.cleanTextNodeForNew(),
                    colorToken = "paper",
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            ClipboardNode("thought", 0f, 0f, nodeWidth, nodeHeight, 0f, Strings.content.newThought(), "paper"),
                        ),
                ),
        ),
        shapeComponent(
            id = "process-node",
            title = Strings.library.processNode(),
            description = Strings.library.standardActionOrProcessStep(),
            text = Strings.objects.process(),
            color = "lilac",
            shape = NodeShape.Rectangle,
        ),
        shapeComponent(
            id = "start-end-node",
            title = Strings.library.startEndNode(),
            description = Strings.library.flowStartTerminalStateOr(),
            text = Strings.objects.startEnd(),
            color = "mint",
            shape = NodeShape.Pill,
        ),
        shapeComponent(
            id = "decision-node",
            title = Strings.library.decisionNode(),
            description = Strings.library.branchingConditionOrDecisionPoint(),
            text = Strings.objects.decision(),
            color = "amber",
            shape = NodeShape.Diamond,
        ),
        shapeComponent(
            id = "input-output-node",
            title = Strings.library.inputOutputNode(),
            description = Strings.library.dataEnteringOrLeavingProcess(),
            text = Strings.objects.inputOutput(),
            color = "paper",
            shape = NodeShape.Parallelogram,
        ),
        shapeComponent(
            id = "ellipse-node",
            title = Strings.library.ellipseNode(),
            description = Strings.library.entityEventOrRelatedConcept(),
            text = Strings.library.entity(),
            color = "mint",
            shape = NodeShape.Ellipse,
        ),
        shapeComponent(
            id = "system-node",
            title = Strings.library.systemNode(),
            description = Strings.library.serviceSubsystemOrTopologyDevice(),
            text = Strings.objects.system(),
            color = "lilac",
            shape = NodeShape.Hexagon,
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "highlight",
                    title = Strings.library.keyIdea(),
                    description = Strings.library.amberNodeForEmphasisOr(),
                    colorToken = "amber",
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            ClipboardNode("highlight", 0f, 0f, nodeWidth, nodeHeight, 0f, Strings.library.keyIdea(), "amber"),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "document-node",
                    title = Strings.library.documentNode(),
                    description = Strings.library.flowchartDocumentReportOrGenerated(),
                    colorToken = "paper",
                    shape = NodeShape.Document,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node("document", 0f, 0f, Strings.objects.document(), "paper", NodeShape.Document),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "database-node",
                    title = Strings.library.databaseNode(),
                    description = Strings.library.persistentDataStoreOrDatabase(),
                    colorToken = "amber",
                    shape = NodeShape.Database,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node("database", 0f, 0f, Strings.objects.database(), "amber", NodeShape.Database),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "support-pair",
                    title = Strings.library.supportingPair(),
                    description = Strings.library.twoThoughtsConnectedBySupport(),
                    colorToken = "lilac",
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            ClipboardNode("claim", 0f, 0f, nodeWidth, nodeHeight, 0f, Strings.library.mainThought(), "lilac"),
                            ClipboardNode(
                                "support",
                                nodeWidth + 72f * density,
                                0f,
                                nodeWidth,
                                nodeHeight,
                                0f,
                                Strings.library.supportingEvidence(),
                                "mint",
                            ),
                        ),
                    relations =
                        listOf(
                            ClipboardRelation(
                                sourceId = "support",
                                targetId = "claim",
                                direction = RelationDirection.Forward.name,
                                intent = "supports",
                            ),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "comparison",
                    title = Strings.library.comparisonPair(),
                    description = Strings.library.twoAlternativesConnectedAsConflict(),
                    colorToken = "mint",
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            ClipboardNode("option-a", 0f, 0f, nodeWidth, nodeHeight, 0f, Strings.library.option(), "lilac"),
                            ClipboardNode(
                                "option-b",
                                nodeWidth + 72f * density,
                                0f,
                                nodeWidth,
                                nodeHeight,
                                0f,
                                Strings.library.optionB(),
                                "amber",
                            ),
                        ),
                    relations =
                        listOf(
                            ClipboardRelation(
                                sourceId = "option-a",
                                targetId = "option-b",
                                direction = RelationDirection.Both.name,
                                intent = "conflicts",
                            ),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "flowchart-starter",
                    title = Strings.library.flowchartStarter(),
                    description = Strings.library.startProcessAndDecisionShapes(),
                    colorToken = "lilac",
                    shape = NodeShape.Diamond,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node("flow-start", 0f, 0f, Strings.library.start(), "mint", NodeShape.Pill, zOffset = 0),
                            node(
                                "flow-process",
                                nodeWidth + gapX,
                                0f,
                                Strings.objects.process(),
                                "lilac",
                                NodeShape.Rectangle,
                                zOffset = 1,
                            ),
                            node(
                                "flow-decision",
                                (nodeWidth + gapX) * 2f,
                                0f,
                                Strings.library.decision(),
                                "amber",
                                NodeShape.Diamond,
                                zOffset = 2,
                            ),
                        ),
                    relations =
                        listOf(
                            relation("flow-start", "flow-process"),
                            relation("flow-process", "flow-decision"),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "swimlane-starter",
                    title = Strings.library.swimlaneStarter(),
                    description = Strings.library.twoResponsibilityLanesWithHandoff(),
                    colorToken = "mint",
                    shape = NodeShape.Rectangle,
                ),
            payload =
                ClipboardPayload(
                    groups =
                        listOf(
                            ClipboardGroup(
                                originalId = "lane-a",
                                x = 0f,
                                y = 0f,
                                width = nodeWidth * 2f + gapX,
                                height = nodeHeight + gapY,
                                rotationDegrees = 0f,
                                title = Strings.library.team(),
                                colorToken = "lilac",
                                zOffset = 0,
                            ),
                            ClipboardGroup(
                                originalId = "lane-b",
                                x = 0f,
                                y = nodeHeight + gapY + 32f * density,
                                width = nodeWidth * 2f + gapX,
                                height = nodeHeight + gapY,
                                rotationDegrees = 0f,
                                title = Strings.library.teamB(),
                                colorToken = "mint",
                                zOffset = 1,
                            ),
                        ),
                    nodes =
                        listOf(
                            node(
                                "lane-request",
                                28f * density,
                                50f * density,
                                Strings.library.request(),
                                "lilac",
                                NodeShape.Rectangle,
                                "lane-a",
                                2,
                            ),
                            node(
                                "lane-handoff",
                                nodeWidth + gapX - 28f * density,
                                nodeHeight + gapY + 82f * density,
                                Strings.library.handoff(),
                                "mint",
                                NodeShape.Rectangle,
                                "lane-b",
                                3,
                            ),
                        ),
                    relations = listOf(relation("lane-request", "lane-handoff", "handoff")),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "org-chart-starter",
                    title = Strings.library.organizationChart(),
                    description = Strings.library.leaderAndTwoReportingBranches(),
                    colorToken = "lilac",
                    shape = NodeShape.Rectangle,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node(
                                "org-lead",
                                nodeWidth / 2f + gapX / 2f,
                                0f,
                                Strings.library.lead(),
                                "amber",
                                NodeShape.Rectangle,
                                zOffset = 0,
                            ),
                            node("org-a", 0f, nodeHeight + gapY, Strings.library.team(), "lilac", NodeShape.Rectangle, zOffset = 1),
                            node(
                                "org-b",
                                nodeWidth + gapX,
                                nodeHeight + gapY,
                                Strings.library.teamB(),
                                "mint",
                                NodeShape.Rectangle,
                                zOffset = 2,
                            ),
                        ),
                    relations = listOf(relation("org-lead", "org-a", "reports"), relation("org-lead", "org-b", "reports")),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "architecture-starter",
                    title = Strings.library.architectureDiagram(),
                    description = Strings.library.clientServiceAndDataBoundary(),
                    colorToken = "amber",
                    shape = NodeShape.Hexagon,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node("arch-client", 0f, 0f, Strings.library.client(), "paper", NodeShape.Ellipse, zOffset = 0),
                            node("arch-service", nodeWidth + gapX, 0f, Strings.library.service(), "lilac", NodeShape.Hexagon, zOffset = 1),
                            node(
                                "arch-data",
                                (nodeWidth + gapX) * 2f,
                                0f,
                                Strings.library.dataStore(),
                                "amber",
                                NodeShape.Database,
                                zOffset = 2,
                            ),
                        ),
                    relations = listOf(relation("arch-client", "arch-service"), relation("arch-service", "arch-data")),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "relationship-map",
                    title = Strings.library.relationshipMap(),
                    description = Strings.library.centralConceptWithThreeRelated(),
                    colorToken = "mint",
                    shape = NodeShape.Ellipse,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node(
                                "rel-center",
                                nodeWidth + gapX,
                                nodeHeight + gapY,
                                Strings.library.coreIdea(),
                                "amber",
                                NodeShape.Ellipse,
                                zOffset = 0,
                            ),
                            node("rel-a", 0f, 0f, Strings.library.related(), "lilac", NodeShape.Ellipse, zOffset = 1),
                            node("rel-b", (nodeWidth + gapX) * 2f, 0f, Strings.library.relatedB(), "mint", NodeShape.Ellipse, zOffset = 2),
                            node(
                                "rel-c",
                                nodeWidth + gapX,
                                (nodeHeight + gapY) * 2f,
                                Strings.library.relatedC(),
                                "paper",
                                NodeShape.Ellipse,
                                zOffset = 3,
                            ),
                        ),
                    relations =
                        listOf(
                            relation("rel-center", "rel-a"),
                            relation("rel-center", "rel-b"),
                            relation("rel-center", "rel-c"),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "topology-starter",
                    title = Strings.library.topologyDiagram(),
                    description = Strings.library.coreSystemConnectedToEdge(),
                    colorToken = "lilac",
                    shape = NodeShape.Hexagon,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node(
                                "top-core",
                                nodeWidth + gapX,
                                nodeHeight + gapY,
                                Strings.library.core(),
                                "amber",
                                NodeShape.Hexagon,
                                zOffset = 0,
                            ),
                            node("top-a", 0f, 0f, Strings.library.node(), "mint", NodeShape.Hexagon, zOffset = 1),
                            node("top-b", (nodeWidth + gapX) * 2f, 0f, Strings.library.nodeB(), "lilac", NodeShape.Hexagon, zOffset = 2),
                            node(
                                "top-c",
                                nodeWidth + gapX,
                                (nodeHeight + gapY) * 2f,
                                Strings.library.nodeC(),
                                "paper",
                                NodeShape.Hexagon,
                                zOffset = 3,
                            ),
                        ),
                    relations =
                        listOf(
                            relation("top-core", "top-a", "link"),
                            relation("top-core", "top-b", "link"),
                            relation("top-core", "top-c", "link"),
                        ),
                ),
        ),
        BuiltInComponent(
            entry =
                ComponentLibraryEntry(
                    id = "tree-starter",
                    title = Strings.library.treeDiagram(),
                    description = Strings.library.rootBranchesAndLeaves(),
                    colorToken = "mint",
                    shape = NodeShape.Pill,
                ),
            payload =
                ClipboardPayload(
                    nodes =
                        listOf(
                            node("tree-root", nodeWidth / 2f + gapX / 2f, 0f, Strings.library.root(), "amber", NodeShape.Pill, zOffset = 0),
                            node("tree-a", 0f, nodeHeight + gapY, Strings.library.branch(), "lilac", zOffset = 1),
                            node("tree-b", nodeWidth + gapX, nodeHeight + gapY, Strings.library.branchB(), "mint", zOffset = 2),
                            node(
                                "tree-a1",
                                0f,
                                (nodeHeight + gapY) * 2f,
                                Strings.library.leafA1(),
                                "paper",
                                NodeShape.Ellipse,
                                zOffset = 3,
                            ),
                            node(
                                "tree-b1",
                                nodeWidth + gapX,
                                (nodeHeight + gapY) * 2f,
                                Strings.library.leafB1(),
                                "paper",
                                NodeShape.Ellipse,
                                zOffset = 4,
                            ),
                        ),
                    relations =
                        listOf(
                            relation("tree-root", "tree-a"),
                            relation("tree-root", "tree-b"),
                            relation("tree-a", "tree-a1"),
                            relation("tree-b", "tree-b1"),
                        ),
                ),
        ),
    ) +
        listOf(
            NodeShape.PlainText,
            NodeShape.Triangle,
            NodeShape.Pentagon,
            NodeShape.Octagon,
            NodeShape.Trapezoid,
            NodeShape.Plus,
            NodeShape.ArrowRight,
            NodeShape.ArrowLeft,
            NodeShape.ArrowUp,
            NodeShape.ArrowDown,
            NodeShape.TriangleDown,
            NodeShape.RightTriangle,
            NodeShape.Chevron,
            NodeShape.DoubleArrow,
            NodeShape.Star,
            NodeShape.ManualInput,
        ).map { shape ->
            shapeComponent(
                "${shape.token}-node",
                nodeShapeLabel(shape),
                if (shape == NodeShape.PlainText) Strings.library.plainTextDescription() else Strings.library.geometryDescription(),
                nodeShapeLabel(shape),
                "paper",
                shape,
            )
        } + expansionShapes(density).map { (shape, size) ->
            shapeComponent(
                "${shape.token}-node",
                nodeShapeLabel(shape),
                "${Strings.library.geometryDescription()} ${nodeShapeKeywords(shape)}",
                if (shape.art()?.textRect == null) "" else nodeShapeLabel(shape),
                "paper",
                shape,
                size.first,
                size.second,
            )
        } + vectorShapePresets().map { preset ->
            val payload = ClipboardPayload(nodes = listOf(
                node(preset.id, 0f, 0f, preset.title, shape = NodeShape.Rectangle,
                    width = nodeWidth, height = nodeWidth).copy(vectorPath = preset.path),
            ))
            BuiltInComponent(ComponentLibraryEntry(preset.id, preset.title, Strings.library.vectorPresetDescription(),
                "paper", NodeShape.Rectangle, setOf(ComponentLibraryCategory.Geometry), previewPayload = payload), payload)
        }
}



@Composable
fun WorkspaceScreen(
    workspaceRepository: cg.creamgod.boarderless.data.CanvasWorkspaceRepository? = null,
    syncServerRepository: (() -> cg.creamgod.boarderless.data.CanvasWorkspaceRepository)? = null,
    onChooseStorageMode: (() -> Unit)? = null,
    workspaceStorageMode: cg.creamgod.boarderless.data.WorkspaceStorageMode? = null,
    onRequestStorageMode: ((cg.creamgod.boarderless.data.WorkspaceStorageMode) -> Boolean)? = null,
    mediaImportRuntime: MediaImportRuntime = MediaImportRuntime.Unavailable,
    reduceTransparency: Boolean = false,
    onReduceTransparencyChange: (Boolean) -> Unit = {},
    reduceMotion: Boolean = false,
    onReduceMotionChange: (Boolean) -> Unit = {},
    languagePreference: LanguagePreference = LanguagePreference.System,
    onLanguagePreferenceChange: (LanguagePreference) -> Unit = {},
    themePreference: ThemePreference = ThemePreference.System,
    onThemePreferenceChange: (ThemePreference) -> Unit = {},
    menuBridge: WorkspaceMenuBridge? = null,
    recentWorkspacesPublisher: RecentWorkspacesPublisher = RecentWorkspacesPublisher.None,
    draftBackupRuntime: DraftBackupRuntime = DraftBackupRuntime.Unavailable,
    draftImportRuntime: DraftImportRuntime = DraftImportRuntime.Unavailable,
    schemeBundleRuntime: SchemeBundleRuntime = SchemeBundleRuntime.Unavailable,
    canvasExportRuntime: CanvasExportRuntime = CanvasExportRuntime.Unavailable,
    awaitedQuickSchemeRepository: cg.creamgod.boarderless.data.persistence.AwaitedQuickSchemeRepository? = null,
    quickSchemeRepository: cg.creamgod.boarderless.data.persistence.QuickSchemeRepository? = null,
    onRepositoryRetired: ((cg.creamgod.boarderless.data.CanvasWorkspaceRepository, Boolean) -> Unit)? = null,
    hostStorageRecoveryBlocked: Boolean = false,
    legacyQuickSchemeReader: (suspend () -> List<QuickScheme>)? = null,
) {
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current.density
    val focusManager = LocalFocusManager.current

    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val uiScope = rememberCoroutineScope()
    val canvasFocusRequester = remember { FocusRequester() }
    val repository = remember(workspaceRepository) { workspaceRepository ?: BackendWorkspaceRepository() }
    val recentWorkspaces = remember(workspaceStorageMode) { RecentWorkspaceStore(storageMode = workspaceStorageMode) }

    fun publishRecentWorkspaces() = recentWorkspacesPublisher.publish(recentWorkspaces.items)
    LaunchedEffect(recentWorkspacesPublisher) { publishRecentWorkspaces() }
    val assetGateway =
        remember(mediaImportRuntime, repository) {
            if (mediaImportRuntime.selectSource == null) {
                null
            } else {
                repository.localAssetGateway ?: if (!repository.isLocalOnly) BackendAssetTransferGateway() else null
            }
        }
    DisposableEffect(assetGateway) {
        onDispose { assetGateway?.close() }
    }
    var mediaImportBusy by remember { mutableStateOf(false) }
    var mediaImportJob by remember { mutableStateOf<Job?>(null) }
    var mediaImportLabel by remember { mutableStateOf("") }
    var preparedMediaController by remember(repository) {
        mutableStateOf<cg.creamgod.boarderless.data.PreparedMediaImportController?>(null)
    }
    var pendingPreparedAsset by remember(repository) { mutableStateOf<WorkspaceAsset?>(null) }
    val canvasPreferences = remember { CanvasPreferences() }
    val commandPalettePreferences = remember { CommandPalettePreferences() }
    var recentCommandPaletteEntryIds by remember { mutableStateOf(commandPalettePreferences.recentEntryIds()) }
    val quickSchemeStore = remember(repository, quickSchemeRepository, awaitedQuickSchemeRepository) { awaitedQuickSchemeRepository ?: (quickSchemeRepository ?: repository.quickSchemeRepository ?: QuickSchemeStore()).awaited() }
    val legacySchemeReader = legacyQuickSchemeReader ?: repository.legacyQuickSchemeReader
    val libraryPreferences =
        remember {
            cg.creamgod.boarderless.data.persistence
                .ComponentLibraryPreferences()
        }
    var libraryFavorites by remember { mutableStateOf(libraryPreferences.favorites()) }
    var libraryRecent by remember { mutableStateOf(libraryPreferences.recent()) }
    var libraryCategory by remember {
        mutableStateOf(ComponentLibraryCategory.fromToken(runCatching { libraryPreferences.selectedCategory() }.getOrDefault("all")))
    }
    var libraryCategoriesExpanded by remember { mutableStateOf(runCatching { libraryPreferences.categoriesExpanded() }.getOrDefault(true)) }
    val mediaRecoveryStore =
        remember {
            cg.creamgod.boarderless.data.persistence
                .MediaRecoveryStore()
        }
    val mediaRecoveryWriteMutex = remember { kotlinx.coroutines.sync.Mutex() }
    var mediaRecoveryRevision by remember { mutableStateOf(0) }
    DisposableEffect(repository) {
        onDispose {
            var failed = false
            try { repository.close() }
            catch (failure: Exception) {
                failed = true
                if (onRepositoryRetired == null) throw failure
            } finally { onRepositoryRetired?.invoke(repository, failed) }
        }
    }
    var history by remember {
        mutableStateOf(
            WorkspaceHistory(
                Workspace(
                    id = WorkspaceId("00000000-0000-0000-0000-000000000000"),
                    title = Strings.content.loadingSpace(),
                ),
            ),
        )
    }
    var viewport by remember(density) {
        mutableStateOf(Viewport(pan = Vec2(120f * density, 96f * density)))
    }
    var displaySettings by remember { mutableStateOf(CanvasDisplaySettings()) }
    val canvasBackgroundToken = if (repository.supportsCanvasStyle) history.workspace.canvasStyle.backgroundToken else displaySettings.backgroundToken
    var canvasGridPreview by remember { mutableStateOf<cg.creamgod.boarderless.domain.model.CanvasGridStyle?>(null) }
    var showCanvasGridStyle by remember { mutableStateOf(false) }
    var canvasGridScope by remember { mutableStateOf<CanvasStyleDraft?>(null) }
    val canvasGridStyle =
        canvasGridPreview ?: if (repository.supportsCanvasStyle) {
            history.workspace.canvasStyle.gridStyle
        } else {
            cg.creamgod.boarderless.domain.model
                .CanvasGridStyle()
        }
    var workspaceSummaries by remember { mutableStateOf<List<WorkspaceSummary>>(emptyList()) }
    var showWorkspaceSwitcher by remember { mutableStateOf(false) }
    var workspaceNameDraft by remember { mutableStateOf(Strings.content.newThinkingSpace()) }
    var workspaceRenameDraft by remember { mutableStateOf("") }
    var workspaceDeleteArmed by remember { mutableStateOf(false) }
    var workspaceSwitchInProgress by remember { mutableStateOf(false) }
    var areaSelectionMode by remember { mutableStateOf(false) }
    var multiSelectionMode by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var selectedIds by remember { mutableStateOf<Set<CanvasObjectId>>(emptySet()) }
    var selectedRelationId by remember { mutableStateOf<RelationId?>(null) }
    var inspectorTextEditing by remember { mutableStateOf(false) }
    val uiPreferences = remember { UiPreferences() }
    var scrollZoomSensitivity by remember { mutableStateOf(uiPreferences.scrollZoomSensitivity) }
    var canvasPanSensitivity by remember { mutableStateOf(uiPreferences.canvasPanSensitivity) }
    val keyboardShortcutPreferences = remember { KeyboardShortcutPreferences() }
    var keyboardShortcuts by remember {
        mutableStateOf(KeyboardShortcutAction.entries.associateWith(keyboardShortcutPreferences::get))
    }
    fun shortcutMatches(action: KeyboardShortcutAction, event: androidx.compose.ui.input.key.KeyEvent): Boolean {
        val shortcut = keyboardShortcuts[action] ?: return false
        val commandPressed = event.isMetaPressed || event.isCtrlPressed
        val keyMatches = event.key.keyCode == shortcut.keyCode ||
            (action == KeyboardShortcutAction.Delete &&
                shortcut == KeyboardShortcutPreferences.defaults[KeyboardShortcutAction.Delete] && event.key == Key.Backspace)
        return keyMatches &&
            commandPressed == shortcut.command && event.isShiftPressed == shortcut.shift && event.isAltPressed == shortcut.alt
    }
    var defaultNodeTextPlacement by remember { mutableStateOf(uiPreferences.defaultNodeTextPlacement) }
    var defaultCanvasBackground by remember { mutableStateOf(uiPreferences.defaultCanvasBackground) }
    var defaultCanvasGridStyle by remember { mutableStateOf(uiPreferences.defaultCanvasGridStyle) }
    var defaultNodeShape by remember { mutableStateOf(uiPreferences.defaultNodeShape) }
    var defaultNodeLayout by remember { mutableStateOf(uiPreferences.defaultNodeLayout) }
    var exportMaxDimension by remember { mutableStateOf(uiPreferences.exportMaxDimension) }
    var exportMaxPixels by remember { mutableStateOf(uiPreferences.exportMaxPixels) }
    val configuredCanvasExportRuntime = remember(canvasExportRuntime, exportMaxDimension, exportMaxPixels) {
        canvasExportRuntime.withSafetyLimits(exportMaxDimension, exportMaxPixels)
    }
    var colorPickerModel by remember { mutableStateOf(uiPreferences.colorPickerModel) }
    var collapsedInspectorSections by remember {
        mutableStateOf(uiPreferences.collapsedInspectorSections)
    }
    var collapsedPanelSections by remember {
        mutableStateOf(uiPreferences.collapsedPanelSections)
    }
    // The nodes the open color picker edits, and the token it is previewing on them.
    var colorPickerTargets by remember { mutableStateOf<Set<CanvasObjectId>?>(null) }
    var colorPickerInitialToken by remember { mutableStateOf("paper") }
    var colorPreviewToken by remember { mutableStateOf<String?>(null) }
    var showCanvasBackgroundPicker by remember { mutableStateOf(false) }
    var canvasBackgroundPreview by remember { mutableStateOf<String?>(null) }
    var canvasBackgroundDraft by remember { mutableStateOf<CanvasStyleDraft?>(null) }
    var canvasBackgroundApply by remember { mutableStateOf<cg.creamgod.boarderless.domain.history.UpdateCanvasStyleOperation?>(null) }
    var canvasBackgroundProblem by remember { mutableStateOf<String?>(null) }
    var workspaceFormEditing by remember { mutableStateOf(false) }
    var componentLibraryFocused by remember { mutableStateOf(false) }
    var giphyTextEditing by remember { mutableStateOf(false) }
    var externalGiphyKey by remember { mutableStateOf(mediaImportRuntime.giphyApiKey.orEmpty()) }
    LaunchedEffect(mediaImportRuntime) {
        if (externalGiphyKey.isBlank()) {
            val stored = runCatching { mediaImportRuntime.giphyKeyStore?.load() }.getOrNull()
            if (!stored.isNullOrBlank() && externalGiphyKey.isBlank()) externalGiphyKey = stored
        }
    }
    var giphyRetryAction by remember { mutableStateOf<((cg.creamgod.boarderless.domain.media.ExternalMediaReference) -> Unit)?>(null) }
    var editingId by remember { mutableStateOf<CanvasObjectId?>(null) }
    var pendingNewNode by remember { mutableStateOf<TextNode?>(null) }
    var dragPreviews by remember { mutableStateOf<Map<CanvasObjectId, Vec2>>(emptyMap()) }
    var transformPreviews by remember { mutableStateOf<Map<CanvasObjectId, CanvasTransform>>(emptyMap()) }
    var connectionDragPreview by remember { mutableStateOf<ConnectionDragPreview?>(null) }
    var marquee by remember { mutableStateOf<Marquee?>(null) }
    var alignmentGuides by remember { mutableStateOf(AlignmentGuides()) }
    var nextNodeNumber by remember { mutableStateOf(1) }
    var session by remember { mutableStateOf<WorkspaceSession?>(null) }
    LaunchedEffect(mediaImportRuntime, session?.userId, session?.workspace?.id) {
        mediaImportRuntime.clearPreviewCache?.invoke()
    }
    var submissionQueue by remember { mutableStateOf(WorkspaceSubmissionQueue()) }
    var syncInProgress by remember { mutableStateOf(false) }
    var draftPublicationBusy by remember { mutableStateOf(false) }
    var connectionFailed by remember { mutableStateOf(false) }
    var presenceState by remember { mutableStateOf(WorkspacePresenceState()) }
    var realtimeOwner by remember { mutableStateOf<BackendRealtimeOwner?>(null) }
    var realtimeStatus by remember { mutableStateOf(BackendRealtimeStatus.Idle) }
    var realtimeDiagnostic by remember { mutableStateOf<String?>(null) }
    var realtimeStarting by remember { mutableStateOf(false) }
    var realtimeStartJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val presenceClock = remember { TimeSource.Monotonic.markNow() }
    var pendingRecovery by remember { mutableStateOf<PendingWorkspaceChange?>(null) }
    var pendingReceiptStatus by remember { mutableStateOf<PendingReceiptStatus?>(null) }
    var pendingReceiptMessage by remember { mutableStateOf<String?>(null) }
    var pendingDraftRecovery by remember { mutableStateOf<PendingWorkspaceDraft?>(null) }
    val draftReviewScopeId = remember(session?.userId, session?.clientId, session?.workspace?.id, connectionFailed) { randomUuid() }
    val latestDraftReviewScopeId by rememberUpdatedState(draftReviewScopeId)
    var showLocalSync by remember(draftReviewScopeId) { mutableStateOf(false) }
    val scopedModalFlags = remember(draftReviewScopeId) { WorkspaceScopedModalFlags() }
    var stoppedRecovery by remember(draftReviewScopeId) {
        mutableStateOf<List<cg.creamgod.boarderless.data.StoppedWorkspaceChange>>(emptyList())
    }
    var stoppedRecoveryUnavailable by scopedModalFlags.stoppedRecoveryUnavailable
    var showStoppedRecovery by scopedModalFlags.showStoppedRecovery
    var stoppedRecoveryRevision by remember(draftReviewScopeId) { mutableStateOf(0) }
    var pendingFenceTransaction by remember(draftReviewScopeId) { mutableStateOf<String?>(null) }
    var pendingFenceUncertain by remember(draftReviewScopeId) { mutableStateOf<String?>(null) }
    var draftReview by remember(draftReviewScopeId) { mutableStateOf<WorkspaceDraftReview?>(null) }
    var draftReviewOwner by remember(draftReviewScopeId) { mutableStateOf<WorkspaceSession?>(null) }
    var draftReviewMessage by remember(draftReviewScopeId) { mutableStateOf<String?>(null) }
    var showOriginalSubmissionReview by remember(draftReviewScopeId) { mutableStateOf(false) }
    var schemeTransferBusy by scopedModalFlags.schemeTransferBusy
    var incomingScheme by remember(draftReviewScopeId) { mutableStateOf<cg.creamgod.boarderless.data.persistence.QuickScheme?>(null) }
    var incomingSchemeConfirmed by scopedModalFlags.incomingSchemeConfirmed
    var relationGeometryDrag by remember(draftReviewScopeId) { mutableStateOf<RelationGeometryGesture?>(null) }
    var selectedRelationLabelTarget by remember(draftReviewScopeId) { mutableStateOf<RelationLabelDragTarget?>(null) }
    var showSchemeBundleImport by scopedModalFlags.showSchemeBundleImport
    var exportSchemeBundle by scopedModalFlags.exportSchemeBundle
    var showDraftImport by scopedModalFlags.showDraftImport
    var pendingClipboardPaste by scopedModalFlags.pendingClipboardPaste
    var showSequenceCreation by scopedModalFlags.showSequenceCreation
    var sequenceEditTarget by remember(draftReviewScopeId) { mutableStateOf<CanvasObjectId?>(null) }
    var brushMode by scopedModalFlags.brushMode
    val brushUi = rememberCanvasBrushState(draftReviewScopeId)
    var showCanvasExport by scopedModalFlags.showCanvasExport
    var showPenDraft by scopedModalFlags.showPenDraft
    var showAiUnderstanding by scopedModalFlags.showAiUnderstanding
    var showAiDiagram by scopedModalFlags.showAiDiagram
    var showCloudSchemes by remember(draftReviewScopeId) { mutableStateOf(false) }
    var showLegacySchemeImport by remember(draftReviewScopeId) { mutableStateOf(false) }
    var showMigrationPreview by remember(draftReviewScopeId) { mutableStateOf(false) }
    var relationInsertion by remember(draftReviewScopeId) { mutableStateOf<RelationInsertionDraft?>(null) }
    var relationInsertionOwner by remember(draftReviewScopeId) { mutableStateOf<WorkspaceSession?>(null) }
    LaunchedEffect(showPenDraft, showSequenceCreation, brushMode, session?.canEditContent) {
        if (session?.canEditContent != true) {
            showPenDraft = false
            showSequenceCreation = false
            brushMode = false
        }
    }
    var pendingRecoveryChecking by remember { mutableStateOf(false) }
    var pendingRecoveryBusy by remember { mutableStateOf(false) }
    var pendingRecoveryDismissArmed by remember { mutableStateOf(false) }
    var pendingRecoveryRevision by remember { mutableStateOf(0) }
    var connectionAttempt by remember { mutableStateOf(0) }
    val presenceSubscriptionId =
        remember(
            repository,
            session?.userId,
            session?.clientId,
            session?.workspace?.id,
            session?.role,
            connectionAttempt,
            connectionFailed,
        ) { randomUuid() }
    // Gate synchronously in composition, before cancellation/reset effects run for a new owner.
    val visiblePresence =
        if (connectionFailed || (realtimeOwner != null && realtimeStatus != BackendRealtimeStatus.Live)) {
            WorkspacePresenceState()
        } else {
            presenceState.visibleFor(session, presenceSubscriptionId, presenceClock.elapsedNow().inWholeMilliseconds)
        }
    val presenceActivityFlow =
        remember(mediaImportRuntime) {
            mediaImportRuntime.playbackActivity ?: MutableStateFlow(MediaPlaybackActivity())
        }
    val presenceActivity by presenceActivityFlow.collectAsState()
    val presencePublicationOwnerId =
        remember(
            presenceSubscriptionId,
            visiblePresence.roomEpoch,
            visiblePresence.connected,
            presenceActivity.available,
            presenceActivity.epoch,
        ) { randomUuid() }
    // Consent and samples do not survive account, room, reconnect or background transitions.
    var sharePresence by remember(presencePublicationOwnerId) { mutableStateOf(false) }
    var presencePublisherReady by remember(presencePublicationOwnerId) { mutableStateOf(false) }
    var presenceScreenCursor by remember(presencePublicationOwnerId) { mutableStateOf<Vec2?>(null) }
    var statusMessage by remember { mutableStateOf(Strings.status.connectingToWorkspace()) }
    var schemesUnavailable by remember(quickSchemeStore) { mutableStateOf(false) }
    var schemes by remember(quickSchemeStore) { mutableStateOf<List<QuickScheme>>(emptyList()) }
    var schemeImportJob by remember { mutableStateOf<Job?>(null) }
    var incomingSchemeRequestId by remember { mutableStateOf<String?>(null) }
    var recoverableSchemeImports by remember(quickSchemeStore) {
        mutableStateOf<List<cg.creamgod.boarderless.data.persistence.QuickSchemeSaveIntent>>(emptyList())
    }
    var schemeLibraryJob by remember(quickSchemeStore) { mutableStateOf<Job?>(null) }
    var schemeLibraryEpoch by remember(quickSchemeStore) { mutableStateOf(0L) }
    var schemesBusy by remember(quickSchemeStore) { mutableStateOf(true) }
    DisposableEffect(draftReviewScopeId, quickSchemeStore) {
        onDispose { schemeLibraryEpoch++; schemeLibraryJob?.cancel(); schemesBusy = false }
    }
    LaunchedEffect(quickSchemeStore, draftReviewScopeId) {
        val epoch = ++schemeLibraryEpoch
        schemesBusy = true
        try {
            val loaded = quickSchemeStore.list()
            if (epoch == schemeLibraryEpoch) { schemes = loaded; schemesUnavailable = false }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { if (epoch == schemeLibraryEpoch) schemesUnavailable = true }
        finally { if (epoch == schemeLibraryEpoch) schemesBusy = false }
    }
    var showSchemeLibrary by remember { mutableStateOf(false) }
    var showComponentLibrary by remember { mutableStateOf(false) }
    var showLayersPanel by remember { mutableStateOf(false) }
    var showHistoryPanel by remember { mutableStateOf(false) }
    var showMembersPanel by remember { mutableStateOf(false) }
    var workspaceMembers by remember { mutableStateOf<List<WorkspaceMember>>(emptyList()) }
    var workspaceAssets by remember { mutableStateOf<Map<String, WorkspaceAsset>>(emptyMap()) }
    var workspaceAssetsLoading by remember { mutableStateOf(false) }
    var workspaceAssetsUnavailable by remember { mutableStateOf(false) }
    var workspaceAssetsRefreshAttempt by remember { mutableStateOf(0) }
    var workspaceAssetsLoadEpoch by remember { mutableStateOf(0L) }
    var membersLoading by remember { mutableStateOf(false) }
    var membersError by remember { mutableStateOf<String?>(null) }
    var membersRefreshAttempt by remember { mutableStateOf(0) }
    var memberUserIdDraft by remember { mutableStateOf("") }
    var memberRoleDraft by remember { mutableStateOf(WorkspaceMemberRole.Editor) }
    var memberRemoveArmed by remember { mutableStateOf<String?>(null) }
    var memberMutationInProgress by remember { mutableStateOf(false) }
    var recentWorkspaceActivity by remember { mutableStateOf<List<WorkspaceActivity>>(emptyList()) }
    var activityLoading by remember { mutableStateOf(false) }
    var activityError by remember { mutableStateOf<String?>(null) }
    var activityRefreshAttempt by remember { mutableStateOf(0) }
    var showCompactMenu by remember { mutableStateOf(false) }
    var compactInspectorExpanded by remember { mutableStateOf(false) }
    var libraryDragPreview by remember { mutableStateOf<LibraryDragPreview?>(null) }
    var showCommandPalette by remember { mutableStateOf(false) }
    var showPreferences by remember { mutableStateOf(false) }
    var commandPaletteQuery by remember { mutableStateOf("") }
    var selectedSchemeId by remember { mutableStateOf<Int?>(schemes.lastOrNull()?.id) }
    var schemeNameDraft by remember { mutableStateOf(schemes.lastOrNull()?.name.orEmpty()) }
    val draftReviewVisible = hostStorageRecoveryBlocked || showOriginalSubmissionReview ||
        preparedMediaController != null || schemeTransferBusy || incomingScheme != null || showStoppedRecovery || showAiUnderstanding || showAiDiagram || showCloudSchemes || showLegacySchemeImport || showMigrationPreview ||
            relationInsertion != null || pendingClipboardPaste != null ||
            showSequenceCreation || showCanvasGridStyle || showSchemeBundleImport || exportSchemeBundle != null ||
            showPenDraft || showCanvasExport ||
            showDraftImport ||
            (
                draftReview != null && !connectionFailed && draftReviewOwner != null &&
                    session?.userId == draftReviewOwner?.userId && session?.clientId == draftReviewOwner?.clientId &&
                    session?.workspace?.id == draftReviewOwner?.workspace?.id && pendingDraftRecovery?.id == draftReview?.draftId
            )
    val latestDraftImportAllowed by rememberUpdatedState(showDraftImport && !connectionFailed && !workspaceSwitchInProgress)
    val canvasInteractionBlocked =
        session == null || connectionFailed || workspaceSwitchInProgress || draftPublicationBusy || draftReviewVisible ||
            pendingRecovery != null || pendingDraftRecovery != null || pendingRecoveryChecking || pendingRecoveryBusy
    val relationMutationBarrier =
        canvasInteractionBlocked || session?.canEditContent != true || mediaImportBusy ||
            pendingRecovery != null || pendingDraftRecovery != null || pendingRecoveryChecking || pendingRecoveryBusy
    val sequenceMembership = SequenceCanvasMembership(history.workspace)
    val sequenceInternalIds = sequenceMembership.internalIds
    val inputBlocked =
        relationMutationBarrier || brushMode || relationGeometryDrag != null ||
            (repository.awaitsDraftPublication && (syncInProgress || !submissionQueue.isEmpty)) ||
            sequenceMembership.blocksMutation(selectedIds, selectedRelationId)
    val renderingRelations =
        sequenceMembership.visibleRelations(history.workspace).map { relation ->
            val gesture = relationGeometryDrag?.takeIf { it.relation.id == relation.id && it.displacement != Vec2.Zero }
            if (gesture == null) relation else relation.copy(geometry = gesture.working)
        }
    LaunchedEffect(session, history.workspace, viewport, selectedRelationId, relationMutationBarrier) {
        val gesture = relationGeometryDrag
        if (gesture != null && (
                relationMutationBarrier || selectedRelationId != gesture.relation.id ||
                    !gesture.matches(session, history.workspace, viewport)
            )
        ) {
            relationGeometryDrag = null
        }
    }
    val libraryComponents = remember(density, Localization.language) { builtInComponents(density) }
    // Shapes the connected backend did not announce are hidden, so they can never be inserted or staged offline.
    val visibleLibraryEntries = libraryComponents.map(BuiltInComponent::entry).filter { it.shape in repository.supportedNodeShapes }
    val compactLayout = usesCompactCanvasLayout(canvasSize.width, canvasSize.height, density)
    val inspectorWidth =
        if (compactLayout && canvasSize.width > 0) {
            compactInspectorWidthDp(canvasSize.width, density).dp
        } else {
            284.dp
        }
    val compactBottomSheetWidth = compactBottomSheetWidthDp(canvasSize.width, density).dp
    val compactInspectorMaxHeight =
        min(
            520f,
            max(
                260f,
                canvasSize.height
                    .takeIf { it > 0 }
                    ?.div(density)
                    ?.times(0.62f) ?: 420f,
            ),
        ).dp

    fun toggleInspectorSection(section: InspectorSection) {
        val next = toggleInspectorSection(collapsedInspectorSections, section)
        collapsedInspectorSections = next
        uiPreferences.collapsedInspectorSections = next
    }

    fun togglePanelSection(section: PanelSection) {
        val next = togglePanelSection(collapsedPanelSections, section)
        collapsedPanelSections = next
        uiPreferences.collapsedPanelSections = next
    }

    LaunchedEffect(compactLayout, selectedIds, selectedRelationId, editingId) {
        if (!compactLayout || editingId != null || (selectedIds.isEmpty() && selectedRelationId == null)) {
            compactInspectorExpanded = false
        }
        if (!compactLayout || editingId != null) multiSelectionMode = false
    }
    val latestSession by rememberUpdatedState(session)
    val latestRealtimeRepository by rememberUpdatedState(repository)
    val latestRealtimeSwitching by rememberUpdatedState(workspaceSwitchInProgress)
    val latestSyncApplyHistory by rememberUpdatedState(history)
    val latestPresenceSubscriptionId by rememberUpdatedState(presenceSubscriptionId)
    val latestPresencePublicationOwnerId by rememberUpdatedState(presencePublicationOwnerId)
    val latestPresenceState by rememberUpdatedState(presenceState)
    val latestPresenceConnectionFailed by rememberUpdatedState(connectionFailed)
    val latestPresenceIntent by rememberUpdatedState(
        session?.let {
            workspacePresenceIntent(
                it,
                viewport,
                presenceScreenCursor,
                selectedIds,
                sharePresence && presencePublisherReady && presenceActivity.available && !draftReviewVisible && !workspaceSwitchInProgress,
            )
        },
    )
    val latestRealtimeSharing by rememberUpdatedState(sharePresence)
    LaunchedEffect(
        repository,
        session?.userId,
        session?.clientId,
        session?.workspace?.id,
        submissionQueue.isEmpty,
        pendingRecoveryRevision,
    ) {
        pendingRecovery = null
        pendingReceiptStatus = null
        pendingReceiptMessage = null
        pendingDraftRecovery = null
        pendingRecoveryDismissArmed = false
        val opened = session ?: return@LaunchedEffect
        if (!submissionQueue.isEmpty) return@LaunchedEffect
        pendingRecoveryChecking = true
        try {
            val pending = repository.pendingChange(opened)
            val draft = repository.pendingDraft(opened)
            currentCoroutineContext().ensureActive()
            pendingRecovery = pending
            if (pending?.resendBlocked == true) pendingReceiptMessage = Strings.status.pendingFenceUncertain()
            pendingDraftRecovery = draft
            if (pending != null) {
                statusMessage = Strings.status.pendingRecoveryRequired()
            } else if (draft != null) {
                statusMessage = Strings.status.pendingDraftRequired(draft.operationCount)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            connectionFailed = true
            statusMessage = Strings.status.pendingRecoveryUnavailable()
        } finally {
            pendingRecoveryChecking = false
        }
    }
    LaunchedEffect(
        repository,
        session?.userId,
        session?.clientId,
        session?.workspace?.id,
        submissionQueue.isEmpty,
        pendingRecoveryRevision,
        stoppedRecoveryRevision,
    ) {
        stoppedRecovery = emptyList()
        stoppedRecoveryUnavailable = false
        val opened = session ?: return@LaunchedEffect
        if (!submissionQueue.isEmpty) return@LaunchedEffect
        try {
            val entries = repository.stoppedChanges(opened)
            currentCoroutineContext().ensureActive()
            stoppedRecovery = entries
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            stoppedRecoveryUnavailable = true
        }
    }
    val remoteCatchUpAllowed by rememberUpdatedState(
        session != null &&
            !connectionFailed &&
            !workspaceSwitchInProgress &&
            !mediaImportBusy &&
            !pendingRecoveryBusy &&
            !draftPublicationBusy &&
            !syncInProgress &&
            submissionQueue.isEmpty &&
            editingId == null &&
            !inspectorTextEditing &&
            !workspaceFormEditing &&
            dragPreviews.isEmpty() &&
            transformPreviews.isEmpty() &&
            connectionDragPreview == null &&
            marquee == null &&
            libraryDragPreview == null,
    )

    val workspaceChangeAllowed =
        WorkspaceChangePolicy(
            sessionAvailable = session != null,
            connectionFailed = connectionFailed,
            switchInProgress = workspaceSwitchInProgress,
            syncInProgress = syncInProgress || pendingRecoveryBusy || draftPublicationBusy,
            pendingSaveCount = submissionQueue.size,
            nodeEditing = editingId != null,
            contentInspectorEditing = inspectorTextEditing,
            pendingNodeDraft = pendingNewNode != null,
            objectDragActive = dragPreviews.isNotEmpty() || relationGeometryDrag != null,
            transformActive = transformPreviews.isNotEmpty(),
            connectionDragActive = connectionDragPreview != null,
            marqueeActive = marquee != null,
            libraryDragActive = libraryDragPreview != null,
            mediaImportActive = mediaImportBusy,
        ).allowed
    val currentWorkspaceCanRename = session?.canEditContent == true
    val currentWorkspaceCanDelete = session?.role == WorkspaceMemberRole.Owner
    val currentWorkspaceCanManageMembers = session?.role == WorkspaceMemberRole.Owner

    suspend fun adoptWorkspace(
        opened: WorkspaceSession,
        message: String,
        confirmedHistory: WorkspaceHistory? = null,
    ) {
        val localSync = repository.localSyncStore?.readSyncSnapshot(opened)
        require(localSync == null || localSync.local.workspace == opened.workspace) { "Local document changed; reopen" }
        val restoredHistory = localSync?.let { cg.creamgod.boarderless.data.restoredLocalSyncHistory(it) }
            ?: confirmedHistory ?: repository.restoreConfirmedHistory(opened) ?: WorkspaceHistory(opened.workspace)
        require(restoredHistory.workspace == opened.workspace) { "History does not match the opened canvas" }
        currentCoroutineContext().ensureActive()
        session = opened
        history = restoredHistory
        submissionQueue = submissionQueue.clear()
        selectedIds = emptySet()
        selectedRelationId = null
        editingId = null
        inspectorTextEditing = false
        workspaceFormEditing = false
        pendingNewNode = null
        dragPreviews = emptyMap()
        transformPreviews = emptyMap()
        connectionDragPreview = null
        marquee = null
        alignmentGuides = AlignmentGuides()
        areaSelectionMode = false
        multiSelectionMode = false
        viewport = Viewport(pan = Vec2(120f * density, 96f * density))
        displaySettings = CanvasDisplaySettings()
        nextNodeNumber = opened.workspace.objects.size + 1
        workspaceRenameDraft = opened.workspace.title
        workspaceDeleteArmed = false
        recentWorkspaceActivity = emptyList()
        activityError = null
        workspaceMembers = emptyList()
        workspaceAssets = emptyMap()
        membersError = null
        memberUserIdDraft = ""
        memberRoleDraft = WorkspaceMemberRole.Editor
        memberRemoveArmed = null
        memberMutationInProgress = false
        showMembersPanel = false
        compactInspectorExpanded = false
        connectionFailed = false
        statusMessage = message
        recentWorkspaces.recordOpened(opened.workspace.id, opened.workspace.title)
        publishRecentWorkspaces()
    }

    fun inspectPendingReceipt(fence: Boolean = false) {
        val opened = session ?: return
        val pending = pendingRecovery ?: return
        if (pendingRecoveryBusy || !submissionQueue.isEmpty) return
        if (fence && (pendingFenceTransaction != pending.transactionId || !opened.canEditContent || connectionFailed)) return
        pendingFenceTransaction = null
        if (fence) pendingFenceUncertain = pending.transactionId
        val ownerScope = draftReviewScopeId
        pendingRecoveryBusy = true
        uiScope.launch {
            fun stillCurrent(): Boolean =
                latestSession?.let {
                    latestDraftReviewScopeId == ownerScope && it.userId == opened.userId && it.clientId == opened.clientId &&
                        it.workspace.id == opened.workspace.id &&
                        pendingRecovery?.transactionId == pending.transactionId
                } == true
            try {
                val receipt =
                    checkNotNull(
                        kotlinx.coroutines.withTimeout(15_000) {
                            if (fence) {
                                repository.fencePendingChange(opened, pending.transactionId)
                            } else {
                                repository.inspectPendingReceipt(opened, pending.transactionId)
                            }
                        },
                    )
                currentCoroutineContext().ensureActive()
                if (stillCurrent()) {
                    pendingReceiptStatus = receipt.status
                    if (receipt.status != PendingReceiptStatus.Unknown) pendingFenceUncertain = null
                    pendingReceiptMessage =
                        when (receipt.status) {
                            PendingReceiptStatus.Committed -> {
                                Strings.status.pendingReceiptCommitted()
                            }

                            PendingReceiptStatus.Fenced -> {
                                Strings.status.pendingReceiptFenced()
                            }

                            PendingReceiptStatus.Unknown -> {
                                if (pendingFenceUncertain == pending.transactionId) {
                                    Strings.status.pendingFenceUncertain()
                                } else {
                                    Strings.status.pendingReceiptUnknown()
                                }
                            }
                        }
                }
            } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
                if (stillCurrent()) {
                    pendingReceiptMessage =
                        if (fence) Strings.status.pendingFenceUncertain() else Strings.status.pendingReceiptFailed()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (stillCurrent()) {
                    pendingReceiptMessage =
                        if (fence) Strings.status.pendingFenceUncertain() else Strings.status.pendingReceiptFailed()
                }
            } finally {
                pendingRecoveryBusy = false
            }
        }
    }

    fun recoverPendingChange(
        dismiss: Boolean,
        confirmReceipt: Boolean = false,
    ) {
        val opened = session ?: return
        val pending = pendingRecovery ?: return
        if (pendingRecoveryBusy || !submissionQueue.isEmpty) return
        pendingRecoveryBusy = true
        uiScope.launch {
            try {
                val receipt = when {
                    dismiss -> null
                    confirmReceipt -> repository.confirmPendingReceiptWithHistory(opened, pending.transactionId)
                    else -> repository.retryPendingChangeWithHistory(opened, pending.transactionId)
                }
                val refreshed =
                    if (dismiss) {
                        repository.dismissPendingChange(opened, pending.transactionId)
                    } else if (receipt != null) {
                        receipt.session
                    } else {
                        error("Recovery result is missing")
                    }
                currentCoroutineContext().ensureActive()
                val current = latestSession
                if (current != null && current.userId == opened.userId && current.clientId == opened.clientId &&
                    current.workspace.id == opened.workspace.id
                ) {
                    adoptWorkspace(refreshed, Strings.status.pendingRecoveryReviewed(), receipt?.confirmedHistory)
                    if (receipt?.confirmedHistory == null && !history.canUndo && !history.canRedo) {
                        receipt?.originalOperation?.let { original ->
                            history = history.withRecoveredCommit(original, receipt.mediaReferenceOrigins, receipt.historyIntent)
                        }
                    }
                    pendingRecoveryRevision++
                }
            } catch (
                cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (
                _: Throwable,
            ) {
                statusMessage = Strings.status.pendingRecoveryUnavailable()
            } finally {
                pendingRecoveryBusy = false
            }
        }
    }

    fun openOriginalSubmissionReviewFor(owner: WorkspaceSession) {
        val current = latestSession
        if (current != null && current.userId == owner.userId && current.clientId == owner.clientId &&
            current.workspace.id == owner.workspace.id && !connectionFailed && !workspaceSwitchInProgress) {
            showOriginalSubmissionReview = true
            if (submissionQueue.isEmpty) pendingRecoveryChecking = true
            pendingRecoveryRevision++
        }
    }

    fun reviewPendingDraft(
        copyBackup: Boolean = false,
        saveBackup: Boolean = false,
    ) {
        val opened = session ?: return
        val draft = pendingDraftRecovery ?: return
        if (pendingRecoveryBusy || !submissionQueue.isEmpty || connectionFailed) return
        pendingRecoveryBusy = true
        uiScope.launch {
            fun stillCurrent(): Boolean {
                val current = latestSession
                return canPublishDraftReview(
                    opened,
                    current,
                    draftReviewScopeId,
                    latestDraftReviewScopeId,
                    draft.id,
                    pendingDraftRecovery?.id,
                ) && !connectionFailed &&
                    (
                        !(copyBackup || saveBackup) || (
                            draftReview?.draftId == draft.id && draftReviewOwner?.userId == opened.userId &&
                                draftReviewOwner?.clientId == opened.clientId && draftReviewOwner?.workspace?.id == opened.workspace.id
                        )
                    )
            }
            try {
                if (saveBackup) {
                    val result =
                        exportWorkspaceDraftBackup(draftBackupRuntime, draft.id, ::stillCurrent) {
                            repository.reviewPendingDraft(opened, draft.id)
                        }
                    currentCoroutineContext().ensureActive()
                    if (stillCurrent()) {
                        draftReviewMessage =
                            when (result) {
                                DraftBackupResult.Saved -> Strings.draftReview.saved()
                                DraftBackupResult.DownloadRequested -> Strings.draftReview.downloadRequested()
                                DraftBackupResult.Cancelled -> Strings.draftReview.saveCancelled()
                            }
                    }
                    return@launch
                }
                val reviewed = repository.reviewPendingDraft(opened, draft.id)
                currentCoroutineContext().ensureActive()
                if (stillCurrent()) {
                    draftReviewOwner = opened
                    draftReview = reviewed
                    draftReviewMessage = null
                    if (copyBackup) {
                        clipboardManager.setText(AnnotatedString(reviewed.toBackupJson()))
                        draftReviewMessage = Strings.draftReview.copied()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (stillCurrent()) {
                    if (saveBackup) {
                        draftReviewMessage =
                            if (draftBackupRuntime.usesBrowserDownload) {
                                Strings.draftReview.downloadFailed()
                            } else {
                                Strings.draftReview.saveFailed()
                            }
                    } else if (copyBackup) {
                        draftReviewMessage = Strings.draftReview.unavailable()
                    } else {
                        statusMessage = Strings.draftReview.unavailable()
                    }
                    if ((error as? BackendHttpException)?.isWorkspaceAccessLoss == true) connectionFailed = true
                }
            } finally {
                pendingRecoveryBusy = false
            }
        }
    }

    fun recoverPendingDraft(dismiss: Boolean) {
        val opened = session ?: return
        val draft = pendingDraftRecovery ?: return
        if (pendingRecovery != null || pendingRecoveryBusy || !submissionQueue.isEmpty) return
        pendingRecoveryBusy = true
        uiScope.launch {
            try {
                if (dismiss) {
                    val refreshed = repository.dismissPendingDraft(opened, draft.id)
                    currentCoroutineContext().ensureActive()
                    val current = latestSession
                    if (current != null && current.userId == opened.userId && current.clientId == opened.clientId &&
                        current.workspace.id == opened.workspace.id
                    ) {
                        pendingDraftRecovery = null
                        adoptWorkspace(refreshed, Strings.status.pendingDraftDismissed())
                        pendingRecoveryRevision++
                    }
                } else {
                    val restored = repository.restorePendingDraft(opened, draft.id)
                    currentCoroutineContext().ensureActive()
                    val current = latestSession
                    if (current != null && current.userId == opened.userId && current.clientId == opened.clientId &&
                        current.workspace.id == opened.workspace.id
                    ) {
                        var restoredHistory = WorkspaceHistory(restored.session.workspace)
                        var restoredQueue = WorkspaceSubmissionQueue()
                        restored.operations.forEach { operation ->
                            val result = restoredHistory.execute(operation)
                            check(result.succeeded && result.appliedOperation != null)
                            restoredHistory = result.history
                            restoredQueue = restoredQueue.enqueue(operation, restoredHistory.workspace)
                        }
                        adoptWorkspace(restored.session, Strings.status.queuedChanges(restoredQueue.size))
                        history = restored.history ?: restoredHistory
                        submissionQueue = restoredQueue
                        pendingDraftRecovery = null
                        pendingRecoveryRevision++
                    }
                }
            } catch (
                cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (
                _: Throwable,
            ) {
                statusMessage = Strings.status.pendingDraftReviewRequired()
            } finally {
                pendingRecoveryBusy = false
            }
        }
    }

    suspend fun refreshWorkspaceSummaries(activeSession: WorkspaceSession) {
        workspaceSummaries =
            try {
                repository.listWorkspaces(activeSession).also { available ->
                    recentWorkspaces.reconcile(available)
                    publishRecentWorkspaces()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                listOf(
                    WorkspaceSummary(
                        id = activeSession.workspace.id,
                        title = activeSession.workspace.title,
                        role = "current",
                        workspaceVersion = activeSession.workspaceVersion,
                        lastServerSeq = activeSession.lastServerSeq,
                    ),
                )
            }
    }

    fun switchWorkspace(summary: WorkspaceSummary) {
        val activeSession = session ?: return
        if (summary.id == activeSession.workspace.id) {
            showWorkspaceSwitcher = false
            return
        }
        if (workspaceSwitchInProgress || !workspaceChangeAllowed) {
            statusMessage = Strings.status.finishEditingAndWaitFor()
            return
        }
        focusManager.clearFocus()
        workspaceFormEditing = false
        workspaceSwitchInProgress = true
        uiScope.launch {
            statusMessage = Strings.status.opening(summary.title)
            try {
                val opened = repository.openWorkspace(activeSession, summary.id)
                adoptWorkspace(opened, Strings.status.connectedAllChangesSaved(opened.workspace.title))
                refreshWorkspaceSummaries(opened)
                showWorkspaceSwitcher = false
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                statusMessage = Strings.status.couldNotOpen(summary.title, error.message ?: Strings.common.unknownError())
            } finally {
                workspaceSwitchInProgress = false
            }
        }
    }

    fun createWorkspace() {
        val activeSession = session ?: return
        val title = workspaceNameDraft.trim()
        if (title.isEmpty()) return
        if (workspaceSwitchInProgress || !workspaceChangeAllowed) {
            statusMessage = Strings.status.waitForAllChangesTo()
            return
        }
        focusManager.clearFocus()
        workspaceFormEditing = false
        workspaceSwitchInProgress = true
        uiScope.launch {
            statusMessage = Strings.status.creating(title)
            try {
                var opened = repository.createWorkspace(activeSession, title)
                val initialCanvasStyle = cg.creamgod.boarderless.domain.model.CanvasStyle(
                    backgroundToken = defaultCanvasBackground,
                    gridStyle = defaultCanvasGridStyle,
                )
                if (repository.supportsCanvasStyle && opened.workspace.canvasStyle != initialCanvasStyle) {
                    val before = opened.workspace.canvasStyle
                    val operation = cg.creamgod.boarderless.domain.history.UpdateCanvasStyleOperation(
                        randomUuid(), opened.workspace.canvasStyleVersion, before, initialCanvasStyle,
                    )
                    opened = when (val outcome = repository.submit(opened, operation)) {
                        is cg.creamgod.boarderless.data.SubmitOutcome.Accepted -> opened.copy(
                            workspaceVersion = outcome.workspaceVersion,
                            lastServerSeq = outcome.lastServerSeq,
                            workspace = opened.workspace.copy(
                                version = opened.workspace.version + 1,
                                canvasStyle = initialCanvasStyle,
                                canvasStyleVersion = opened.workspace.canvasStyleVersion + 1,
                            ),
                        )
                        is cg.creamgod.boarderless.data.SubmitOutcome.Conflict -> outcome.current
                    }
                }
                adoptWorkspace(opened, Strings.status.createdAllChangesSaved(opened.workspace.title))
                refreshWorkspaceSummaries(opened)
                workspaceNameDraft = Strings.content.newThinkingSpace()
                showWorkspaceSwitcher = false
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                statusMessage = Strings.status.couldNotCreateWorkspace(error.message ?: Strings.common.unknownError())
            } finally {
                workspaceSwitchInProgress = false
            }
        }
    }

    fun renameCurrentWorkspace() {
        val activeSession = session ?: return
        val title = workspaceRenameDraft.trim()
        if (title.isEmpty() || title == activeSession.workspace.title) return
        if (!currentWorkspaceCanRename) {
            statusMessage = Strings.status.onlyOwnersAndEditorsCan()
            return
        }
        if (workspaceSwitchInProgress || !workspaceChangeAllowed) {
            statusMessage = Strings.status.waitForAllChangesToSave()
            return
        }
        focusManager.clearFocus()
        workspaceFormEditing = false
        workspaceSwitchInProgress = true
        uiScope.launch {
            statusMessage = Strings.status.renamingWorkspace()
            try {
                val renamed = repository.renameWorkspace(activeSession, activeSession.workspace.id, title)
                val renamedWorkspace = activeSession.workspace.copy(title = renamed.title)
                session = activeSession.copy(workspace = renamedWorkspace)
                history = history.copy(workspace = history.workspace.copy(title = renamed.title))
                workspaceSummaries =
                    workspaceSummaries.map { summary ->
                        if (summary.id == renamed.id) renamed else summary
                    }
                workspaceRenameDraft = renamed.title
                workspaceDeleteArmed = false
                recentWorkspaces.rename(renamed.id, renamed.title)
                publishRecentWorkspaces()
                statusMessage = Strings.status.renamedAllChangesSaved(renamed.title)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                statusMessage = Strings.status.couldNotRenameWorkspace(error.message ?: Strings.common.unknownError())
            } finally {
                workspaceSwitchInProgress = false
            }
        }
    }

    fun deleteCurrentWorkspace() {
        val activeSession = session ?: return
        if (!currentWorkspaceCanDelete) {
            statusMessage = Strings.status.onlyOwnerCanDeleteThis()
            return
        }
        if (!workspaceDeleteArmed) {
            workspaceDeleteArmed = true
            statusMessage = Strings.status.pressConfirmDeleteToPermanently(activeSession.workspace.title)
            return
        }
        if (workspaceSwitchInProgress || !workspaceChangeAllowed) {
            statusMessage = Strings.status.waitForAllChangesToSaveBefore()
            return
        }
        focusManager.clearFocus()
        workspaceFormEditing = false
        workspaceSwitchInProgress = true
        uiScope.launch {
            val deletedTitle = activeSession.workspace.title
            var deletionAccepted = false
            statusMessage = Strings.status.deleting(deletedTitle)
            try {
                repository.deleteWorkspace(activeSession, activeSession.workspace.id)
                deletionAccepted = true
                recentWorkspaces.remove(activeSession.workspace.id)
                publishRecentWorkspaces()
                val remaining = repository.listWorkspaces(activeSession)
                val opened =
                    remaining.firstOrNull()?.let { repository.openWorkspace(activeSession, it.id) }
                        ?: repository.createWorkspace(activeSession, Strings.content.myThinkingSpace())
                adoptWorkspace(opened, Strings.status.deletedOpened(deletedTitle, opened.workspace.title))
                refreshWorkspaceSummaries(opened)
                showWorkspaceSwitcher = false
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                if (deletionAccepted) connectionFailed = true
                statusMessage =
                    if (deletionAccepted) {
                        Strings.status.workspaceDeletedButReplacementCould()
                    } else {
                        Strings.status.couldNotDeleteWorkspace(error.message ?: Strings.common.unknownError())
                    }
            } finally {
                workspaceSwitchInProgress = false
            }
        }
    }

    fun saveWorkspaceMember() {
        val activeSession = session ?: return
        if (!currentWorkspaceCanManageMembers || memberMutationInProgress) return
        val targetUserId = normalizedMemberUserId(memberUserIdDraft)
        if (targetUserId == null) {
            statusMessage = Strings.members.enterValidUserId()
            return
        }
        if (targetUserId == activeSession.userId.lowercase()) {
            statusMessage = Strings.members.workspaceOwnerRoleCannotBe()
            return
        }
        focusManager.clearFocus()
        workspaceFormEditing = false
        memberMutationInProgress = true
        memberRemoveArmed = null
        uiScope.launch {
            statusMessage = Strings.members.updatingWorkspaceMember()
            try {
                repository.setWorkspaceMemberRole(activeSession, targetUserId, memberRoleDraft)
                workspaceMembers = repository.listWorkspaceMembers(activeSession)
                memberUserIdDraft = ""
                statusMessage = Strings.members.workspaceMemberUpdated()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                membersError = error.message ?: Strings.common.unknownError()
                statusMessage = Strings.members.couldNotUpdateWorkspaceMember(membersError.orEmpty())
            } finally {
                memberMutationInProgress = false
            }
        }
    }

    fun removeWorkspaceMember(member: WorkspaceMember) {
        val activeSession = session ?: return
        if (!currentWorkspaceCanManageMembers || member.role == WorkspaceMemberRole.Owner || memberMutationInProgress) {
            return
        }
        if (memberRemoveArmed != member.userId) {
            memberRemoveArmed = member.userId
            statusMessage = Strings.members.pressRemoveAgainToRevoke(member.displayName)
            return
        }
        memberMutationInProgress = true
        uiScope.launch {
            statusMessage = Strings.members.removingWorkspaceMember()
            try {
                repository.removeWorkspaceMember(activeSession, member.userId)
                workspaceMembers = repository.listWorkspaceMembers(activeSession)
                memberRemoveArmed = null
                statusMessage = Strings.members.workspaceMemberRemoved()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                membersError = error.message ?: Strings.common.unknownError()
                statusMessage = Strings.members.couldNotRemoveWorkspaceMember(membersError.orEmpty())
            } finally {
                memberMutationInProgress = false
            }
        }
    }

    fun storageModeChangeAllowed(): Boolean =
        submissionQueue.isEmpty && !syncInProgress && !workspaceSwitchInProgress && !draftPublicationBusy &&
            pendingRecovery == null && pendingDraftRecovery == null && !pendingRecoveryChecking && !pendingRecoveryBusy &&
            !mediaImportBusy && editingId == null && !inspectorTextEditing && !workspaceFormEditing && pendingNewNode == null &&
            dragPreviews.isEmpty() && transformPreviews.isEmpty() && relationGeometryDrag == null && connectionDragPreview == null &&
            marquee == null && libraryDragPreview == null && !brushMode

    LaunchedEffect(repository, connectionAttempt) {
        connectionFailed = false
        statusMessage = Strings.status.connectingToWorkspace()
        try {
            var opened = repository.openOrCreateWorkspace(WorkspaceLaunchRequests.pending.value?.takeIf { it.matches(workspaceStorageMode) }?.workspaceId)
            if (repository.supportsCanvasStyle && opened.workspace.version == 0L && opened.workspace.objects.isEmpty()) {
                val initialStyle = cg.creamgod.boarderless.domain.model.CanvasStyle(
                    backgroundToken = defaultCanvasBackground,
                    gridStyle = defaultCanvasGridStyle,
                )
                if (opened.workspace.canvasStyle != initialStyle) {
                    val before = opened.workspace.canvasStyle
                    val operation = cg.creamgod.boarderless.domain.history.UpdateCanvasStyleOperation(
                        randomUuid(), opened.workspace.canvasStyleVersion, before, initialStyle,
                    )
                    opened = when (val outcome = repository.submit(opened, operation)) {
                        is cg.creamgod.boarderless.data.SubmitOutcome.Accepted -> opened.copy(
                            workspaceVersion = outcome.workspaceVersion,
                            lastServerSeq = outcome.lastServerSeq,
                            workspace = opened.workspace.copy(
                                version = opened.workspace.version + 1,
                                canvasStyle = initialStyle,
                                canvasStyleVersion = opened.workspace.canvasStyleVersion + 1,
                            ),
                        )
                        is cg.creamgod.boarderless.data.SubmitOutcome.Conflict -> outcome.current
                    }
                }
            }
            adoptWorkspace(
                opened,
                if (repository.isLocalOnly) {
                    Strings.localStorage.opened(
                        opened.workspace.title,
                    )
                } else {
                    Strings.status.connectedLiveCatchUpAll(opened.workspace.title)
                },
            )
            refreshWorkspaceSummaries(opened)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            connectionFailed = true
            statusMessage =
                if (repository.isLocalOnly) {
                    Strings.localStorage.failed()
                } else {
                    Strings.status.couldNotConnect(error.message ?: Strings.common.unknownError())
                }
        }
    }

    // Opens workspaces requested from outside the app (Dock menu, jump list, launcher shortcut).
    val launchRequest by WorkspaceLaunchRequests.pending.collectAsState()
    LaunchedEffect(launchRequest, session?.workspace?.id, workspaceSwitchInProgress) {
        val request = launchRequest ?: return@LaunchedEffect
        if (!request.matches(workspaceStorageMode)) {
            val canChange = storageModeChangeAllowed()
            if (canChange && onRequestStorageMode?.invoke(requireNotNull(request.storageMode)) == true) return@LaunchedEffect
            WorkspaceLaunchRequests.consume(request)
            statusMessage = if (canChange) Strings.workspaceStorage.preferenceFailed() else Strings.workspaces.finishEditingAndWaitFor()
            return@LaunchedEffect
        }
        val requested = request.workspaceId
        val activeSession = session ?: return@LaunchedEffect
        if (workspaceSwitchInProgress) return@LaunchedEffect
        WorkspaceLaunchRequests.consume(request)
        if (requested == activeSession.workspace.id) return@LaunchedEffect
        val title =
            workspaceSummaries.firstOrNull { it.id == requested }?.title
                ?: recentWorkspaces.items.firstOrNull { it.id == requested.value }?.title
                ?: requested.value
        switchWorkspace(WorkspaceSummary(requested, title, role = "", workspaceVersion = 0, lastServerSeq = 0))
    }

    LaunchedEffect(session?.workspace?.id) {
        val workspaceId = session?.workspace?.id?.value ?: return@LaunchedEffect
        canvasPreferences.loadViewport(workspaceId)?.let { viewport = it }
        displaySettings = canvasPreferences.loadDisplaySettings(workspaceId)
        launch {
            snapshotFlow { viewport }
                .collectLatest {
                    delay(300)
                    canvasPreferences.saveViewport(workspaceId, it)
                }
        }
        launch {
            snapshotFlow { displaySettings }
                .collect { canvasPreferences.saveDisplaySettings(workspaceId, it, saveBackground = !repository.supportsCanvasStyle) }
        }
    }

    LaunchedEffect(session?.userId, session?.clientId, session?.workspace?.id, session?.lastServerSeq, workspaceAssetsRefreshAttempt) {
        val activeSession = session ?: return@LaunchedEffect
        val loadEpoch = ++workspaceAssetsLoadEpoch
        workspaceAssetsLoading = true
        workspaceAssetsUnavailable = false
        try {
            refreshMediaMetadata(
                read = { repository.listAssets(activeSession) },
                publish = { listed ->
                    if (loadEpoch != workspaceAssetsLoadEpoch) {
                        false
                    } else {
                        workspaceAssets = listed.associateBy(WorkspaceAsset::id)
                        workspaceAssetsLoading = false
                        true
                    }
                },
                needsFollowUp = { listed ->
                    needsMediaMetadataFollowUp(
                        activeSession.workspace.id,
                        listed,
                        history.workspace.objects.values
                            .filterIsInstance<MediaNode>(),
                    )
                },
            )
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            // Editing remains available when metadata is temporarily unreachable. Media cards
            // show an explicit unavailable state instead of pretending that a preview loaded.
            if (loadEpoch == workspaceAssetsLoadEpoch) {
                workspaceAssetsUnavailable = true
                workspaceAssets = emptyMap()
            }
        } finally {
            if (loadEpoch == workspaceAssetsLoadEpoch) workspaceAssetsLoading = false
        }
    }

    LaunchedEffect(
        showHistoryPanel,
        session?.workspace?.id,
        session?.lastServerSeq,
        activityRefreshAttempt,
    ) {
        val activeSession = session
        if (!showHistoryPanel || activeSession == null) return@LaunchedEffect
        activityLoading = true
        activityError = null
        try {
            recentWorkspaceActivity = repository.listRecentActivity(activeSession, limit = 100)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            activityError = error.message ?: Strings.common.unknownError()
        } finally {
            activityLoading = false
        }
    }

    LaunchedEffect(
        showMembersPanel,
        session?.workspace?.id,
        membersRefreshAttempt,
    ) {
        val activeSession = session
        if (!showMembersPanel || activeSession == null) return@LaunchedEffect
        membersLoading = true
        membersError = null
        try {
            workspaceMembers = repository.listWorkspaceMembers(activeSession)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            membersError = error.message ?: Strings.common.unknownError()
        } finally {
            membersLoading = false
        }
    }

    DisposableEffect(repository, presenceSubscriptionId, presenceActivity.epoch) {
        onDispose {
            (repository as? BackendWorkspaceRepository)?.unregisterRealtimeOwner(realtimeOwner)
            realtimeStartJob?.cancel(); realtimeOwner?.close(); realtimeOwner = null
            realtimeStarting = false; realtimeStatus = BackendRealtimeStatus.Disconnected
            realtimeDiagnostic = null
        }
    }
    LaunchedEffect(realtimeOwner) {
        val owner = realtimeOwner ?: return@LaunchedEffect
        coroutineScope {
            val statuses = launch {
                owner.status.collect { value ->
                    if (realtimeOwner === owner) {
                        realtimeStatus = value
                        if (value != BackendRealtimeStatus.Live) presenceState = WorkspacePresenceState()
                    }
                }
            }
            val diagnostics = launch {
                owner.diagnostic.collect { value ->
                    if (realtimeOwner === owner && value != null) realtimeDiagnostic = realtimeDiagnosticText(value)
                }
            }
            try { owner.run() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                if (realtimeOwner === owner) statusMessage = Strings.presence.realtimeFailedHint()
            } finally {
                statuses.cancel(); diagnostics.cancel(); (repository as? BackendWorkspaceRepository)?.unregisterRealtimeOwner(owner); owner.close()
                if (realtimeOwner === owner) {
                    realtimeStatus = owner.status.value; presenceState = WorkspacePresenceState()
                    owner.diagnostic.value?.let { realtimeDiagnostic = realtimeDiagnosticText(it) }
                }
            }
        }
    }

    LaunchedEffect(repository, presenceSubscriptionId, realtimeOwner) {
        presenceState = WorkspacePresenceState()
        val opened = session ?: return@LaunchedEffect
        if (connectionFailed) return@LaunchedEffect
        val subscriptionId = presenceSubscriptionId
        coroutineScope {
            val expiry =
                launch {
                    while (isActive) {
                        delay(1_000)
                        if (presenceState.belongsTo(opened, subscriptionId)) {
                            presenceState = presenceState.expire(presenceClock.elapsedNow().inWholeMilliseconds)
                        }
                    }
                }
            try {
                val owner = realtimeOwner
                collectActiveWorkspacePresence({ owner?.presence?.filterNotNull() ?: repository.observePresence(opened, subscriptionId) }) { snapshot ->
                    if (owner != null && (realtimeOwner !== owner || owner.status.value != BackendRealtimeStatus.Live))
                        return@collectActiveWorkspacePresence
                    acceptWorkspacePresence(
                        opened,
                        subscriptionId,
                        presenceState,
                        snapshot,
                        presenceClock.elapsedNow().inWholeMilliseconds,
                    )?.let { presenceState = it }
                }
            } catch (
                cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (_: Exception) {
                // No fabricated online peers when transport fails.
            } finally {
                expiry.cancel()
                if (presenceState.belongsTo(opened, subscriptionId)) presenceState = WorkspacePresenceState()
            }
        }
    }

    LaunchedEffect(repository, presencePublicationOwnerId, realtimeOwner) {
        val opened = session ?: return@LaunchedEffect
        val subscriptionId = presenceSubscriptionId
        val roomEpoch = visiblePresence.roomEpoch ?: return@LaunchedEffect
        val ownerId = presencePublicationOwnerId
        val activityEpoch = presenceActivity.epoch
        val owner = realtimeOwner

        // Read the StateFlow directly: a backgrounded UI may not have recomposed yet.
        fun liveOwner(): Boolean =
            !latestPresenceConnectionFailed &&
                mediaActivityAllowsPublication(presenceActivityFlow.value, activityEpoch) &&
                ownerId == latestPresencePublicationOwnerId &&
                (owner == null || (realtimeOwner === owner && owner.status.value == BackendRealtimeStatus.Live)) &&
                presencePublicationIsLive(
                    opened,
                    latestSession,
                    subscriptionId,
                    latestPresenceSubscriptionId,
                    roomEpoch,
                    latestPresenceState,
                    presenceClock.elapsedNow().inWholeMilliseconds,
                )
        if (!liveOwner()) return@LaunchedEffect
        try {
            currentCoroutineContext().ensureActive()
            val publisher = if (owner != null) owner.openPresencePublisher(opened, subscriptionId, roomEpoch, ::liveOwner) { latestRealtimeSharing }
                else repository.openPresencePublisher(opened, subscriptionId, roomEpoch)
            if (publisher == null) return@LaunchedEffect
            // Runner always takes ownership of cleanup, including a now-cancelled coroutine.
            presencePublisherReady = liveOwner()
            publishWorkspacePresence(publisher, {
                if (liveOwner()) latestPresenceIntent else null
            }, { presenceClock.elapsedNow().inWholeMilliseconds }, forceInitialPublication = owner != null)
        } catch (
            cancelled: CancellationException,
        ) {
            throw cancelled
        } catch (
            _: Exception,
        ) {
            // No retry or false "sharing" state on a failed transport.
            owner?.stopPublication()
        } finally {
            presencePublisherReady = false
        }
    }

    LaunchedEffect(repository, session?.userId, session?.clientId, session?.workspace?.id, connectionAttempt, realtimeOwner) {
        if (repository.isLocalOnly) return@LaunchedEffect
        val observedSession = session ?: return@LaunchedEffect
        var consecutiveFailures = 0
        workspaceCatchUpRequests(observedSession, realtimeOwner?.notifications() ?: repository.observeRemoteChanges(observedSession)).collect {
            if (!remoteCatchUpAllowed) return@collect
            val requestedFrom = latestSession ?: return@collect
            try {
                val refreshed = awaitActiveWorkspaceRefresh { repository.refresh(requestedFrom) }
                val current = latestSession
                if (
                    remoteCatchUpAllowed &&
                    current != null &&
                    shouldApplyRemoteRefresh(requestedFrom, current, refreshed)
                ) {
                    session = refreshed
                    history = history.copy(workspace = refreshed.workspace)
                    workspaceSummaries =
                        workspaceSummaries.map { summary ->
                            if (summary.id == refreshed.workspace.id) {
                                summary.copy(
                                    title = refreshed.workspace.title,
                                    role = refreshed.role.token,
                                    workspaceVersion = refreshed.workspaceVersion,
                                    lastServerSeq = refreshed.lastServerSeq,
                                )
                            } else {
                                summary
                            }
                        }
                    selectedIds =
                        selectedIds.filterTo(mutableSetOf()) {
                            refreshed.workspace.objects.containsKey(it)
                        }
                    selectedRelationId =
                        selectedRelationId?.takeIf {
                            refreshed.workspace.relations.containsKey(it)
                        }
                    nextNodeNumber = max(nextNodeNumber, refreshed.workspace.objects.size + 1)
                    workspaceDeleteArmed = false
                    statusMessage = Strings.status.receivedRemoteChangesUndoHistory()
                } else if (consecutiveFailures >= 3 && remoteCatchUpAllowed) {
                    statusMessage = Strings.status.connectedLiveCatchUpResumed()
                }
                consecutiveFailures = 0
            } catch (error: CancellationException) {
                throw error
            } catch (error: BackendContractException) {
                connectionFailed = true
                statusMessage = Strings.status.workspaceContainsContentThisApp(error.message ?: Strings.status.unsupportedProjection())
            } catch (error: BackendHttpException) {
                if (error.isWorkspaceAccessLoss) {
                    connectionFailed = true
                    showMembersPanel = false
                    workspaceDeleteArmed = false
                    memberRemoveArmed = null
                    statusMessage = Strings.members.workspaceAccessWasRevokedOr()
                } else {
                    consecutiveFailures += 1
                    if (consecutiveFailures == 3 && remoteCatchUpAllowed) {
                        statusMessage = Strings.status.connectedLiveCatchUpPaused()
                    }
                }
            } catch (_: Throwable) {
                consecutiveFailures += 1
                if (consecutiveFailures == 3 && remoteCatchUpAllowed) {
                    statusMessage = Strings.status.connectedLiveCatchUpPaused()
                }
            }
        }
    }

    LaunchedEffect(repository, session?.workspace?.id, submissionQueue.first?.token) {
        if (submissionQueue.first == null) return@LaunchedEffect
        snapshotFlow { draftPublicationBusy }.first { !it }
        val activeSession = session ?: return@LaunchedEffect
        syncInProgress = true
        statusMessage = Strings.status.savingChanges(submissionQueue.size)
        try {
            when (val step = submitNextWorkspaceChange(repository, activeSession, submissionQueue)) {
                WorkspaceSubmissionStep.Idle -> {
                    Unit
                }

                is WorkspaceSubmissionStep.Accepted -> {
                    step.submittedOperation?.let {
                        history = history.withCommittedMediaReferences(it, step.mediaReferenceOrigins)
                    }
                    session = step.session
                    submissionQueue = submissionQueue.accept(step.acceptedToken)
                    statusMessage =
                        if (submissionQueue.isEmpty) {
                            if (repository.isLocalOnly) Strings.localStorage.saved() else Strings.status.connectedLiveCatchUpAllChanges()
                        } else {
                            Strings.status.savingChanges(submissionQueue.size)
                        }
                }

                is WorkspaceSubmissionStep.Conflict -> {
                    session = step.session
                    history = WorkspaceHistory(step.session.workspace)
                    submissionQueue = submissionQueue.clear()
                    selectedIds = emptySet()
                    selectedRelationId = null
                    editingId = null
                    pendingNewNode = null
                    dragPreviews = emptyMap()
                    transformPreviews = emptyMap()
                    connectionDragPreview = null
                    alignmentGuides = AlignmentGuides()
                    statusMessage = Strings.status.updatedFromServerUnconfirmedLocal()
                }

                is WorkspaceSubmissionStep.Recovered -> {
                    session = step.session
                    history = WorkspaceHistory(step.session.workspace)
                    submissionQueue = submissionQueue.clear()
                    connectionFailed = false
                    selectedIds = emptySet()
                    selectedRelationId = null
                    editingId = null
                    pendingNewNode = null
                    dragPreviews = emptyMap()
                    transformPreviews = emptyMap()
                    connectionDragPreview = null
                    alignmentGuides = AlignmentGuides()
                    statusMessage = Strings.status.saveResponseFailedReconciledWith()
                }

                is WorkspaceSubmissionStep.Failed -> {
                    session = step.session
                    history = WorkspaceHistory(step.session.workspace)
                    submissionQueue = submissionQueue.clear()
                    connectionFailed = requiresWorkspaceReconnectAfterFailedSubmission(step.submitError, step.refreshError)
                    selectedIds = emptySet()
                    selectedRelationId = null
                    editingId = null
                    pendingNewNode = null
                    dragPreviews = emptyMap()
                    transformPreviews = emptyMap()
                    connectionDragPreview = null
                    alignmentGuides = AlignmentGuides()
                    statusMessage =
                        Strings.status.saveFailedUnconfirmedChangesReverted(
                            (step.submitError.message ?: Strings.common.unknownError()).take(180),
                        )
                }
            }
        } finally {
            syncInProgress = false
        }
    }

    fun publishRetainedHistory(result: HistoryResult, operation: WorkspaceOperation) {
        history = result.history
        workspaceDeleteArmed = false
        submissionQueue = submissionQueue.enqueue(operation, result.history.workspace)
        statusMessage = Strings.status.queuedChanges(submissionQueue.size)
    }

    fun withinAtomicOperationBudget(operation: WorkspaceOperation): Boolean {
        val limit = repository.maximumAtomicOperations ?: return true
        val count = repository.submissionOperationCount(operation)
        if (count == null || count !in 1..limit) {
            statusMessage = Strings.status.atomicOperationLimit(count ?: "—", limit)
            return false
        }
        return true
    }

    fun synchronize(result: HistoryResult): Boolean {
        if (draftPublicationBusy) return false
        val operation = result.appliedOperation
        if (!result.succeeded || operation == null || session == null) {
            statusMessage = if (result.succeeded) statusMessage else Strings.status.thatChangeCouldNotBe()
            return false
        }
        if (!withinAtomicOperationBudget(operation)) return false
        if (!repository.supportsExternalMedia && result.history.workspace.objects.values.any { it is cg.creamgod.boarderless.domain.model.ExternalMediaNode }) {
            statusMessage = Strings.giphy.unsupportedWorkspace()
            return false
        }
        try {
            repository.retainHistoryDraft(checkNotNull(session), history.workspace, operation,
                cg.creamgod.boarderless.domain.history.WorkspaceHistoryIntent.Edit, history)
        } catch (_: Exception) {
            statusMessage = Strings.status.pendingDraftSaveFailed()
            return false
        }
        publishRetainedHistory(result, operation)
        return true
    }

    suspend fun synchronizeAwaited(
        result: HistoryResult,
        beforeHistory: WorkspaceHistory = history,
        ownerSession: WorkspaceSession? = session,
        intent: cg.creamgod.boarderless.domain.history.WorkspaceHistoryIntent = cg.creamgod.boarderless.domain.history.WorkspaceHistoryIntent.Edit,
    ): Boolean {
        val owner = ownerSession ?: return false
        if (connectionFailed || workspaceSwitchInProgress || draftPublicationBusy) return false
        if (repository.awaitsDraftPublication && (syncInProgress || !submissionQueue.isEmpty)) return false
        val before = beforeHistory
        val operation = result.appliedOperation ?: return false
        if (!withinAtomicOperationBudget(operation)) return false
        if (!result.succeeded || (!repository.supportsExternalMedia && result.history.workspace.objects.values.any {
                it is cg.creamgod.boarderless.domain.model.ExternalMediaNode
            })) return false
        draftPublicationBusy = true
        statusMessage = Strings.status.savingChanges(submissionQueue.size + 1)
        try {
            return when (awaitDraftPublication(repository, owner, before, result, readLive = {
                DraftPublicationLive(session, history, !connectionFailed && !workspaceSwitchInProgress &&
                    pendingRecovery == null && pendingDraftRecovery == null && !pendingRecoveryBusy)
            }, intent = intent)) {
                DraftPublicationOutcome.Ready -> { publishRetainedHistory(result, operation); true }
                DraftPublicationOutcome.Unconfirmed -> {
                    statusMessage = Strings.status.awaitedDraftSaveUnconfirmed()
                    false
                }
                DraftPublicationOutcome.ScopeChanged -> {
                    statusMessage = Strings.status.awaitedDraftScopeChanged()
                    false
                }
                DraftPublicationOutcome.Rejected -> false
            }
        } finally { draftPublicationBusy = false }
    }

    suspend fun executeAwaited(operation: WorkspaceOperation): Boolean = synchronizeAwaited(history.execute(operation))

    fun execute(operation: WorkspaceOperation): Boolean {
        if (session == null || connectionFailed) return false
        val result = history.execute(operation)
        return synchronize(result)
    }

    fun dispatchOperation(operation: WorkspaceOperation, onSaved: () -> Unit = {}, onFailed: () -> Unit = {}) {
        if (!repository.awaitsDraftPublication) {
            if (execute(operation)) onSaved() else onFailed()
            return
        }
        val owner = session ?: run { onFailed(); return }
        if (connectionFailed || workspaceSwitchInProgress || draftPublicationBusy || syncInProgress || !submissionQueue.isEmpty) {
            onFailed()
            return
        }
        val before = history
        val result = before.execute(operation)
        uiScope.launch {
            if (synchronizeAwaited(result, before, owner)) onSaved()
            else if (session?.userId == owner.userId && session?.clientId == owner.clientId &&
                session?.workspace?.id == owner.workspace.id && history == before) onFailed()
        }
    }

    fun addTextNode(
        screenPosition: Vec2,
        shape: NodeShape? = null,
    ) {
        if (inputBlocked || pendingNewNode != null) return
        val preferredShape = shape ?: defaultNodeShape
        val resolvedShape = preferredShape.takeIf { it in repository.supportedNodeShapes }
            ?: NodeShape.RoundedRectangle.takeIf { it in repository.supportedNodeShapes }
            ?: repository.supportedNodeShapes.firstOrNull()
            ?: NodeShape.RoundedRectangle
        val id = CanvasObjectId(randomUuid())
        nextNodeNumber += 1
        val worldPosition = viewport.screenToWorld(screenPosition)
        val node =
            TextNode(
                id = id,
                transform =
                    CanvasTransform(
                        position = worldPosition,
                        size = CanvasSize(width = 260f * density, height = 132f * density),
                    ),
                text = "",
                zIndex = nextNodeNumber.toLong(),
                shape = resolvedShape,
                textPlacement = defaultNodeTextPlacement,
            )
        pendingNewNode = node
        multiSelectionMode = false
        selectedIds = setOf(id)
        selectedRelationId = null
        editingId = id
        statusMessage = Strings.status.draftingThoughtNotSavedYet()
    }

    fun addTextNodeAtCenter(shape: NodeShape? = null) {
        addTextNode(
            Vec2(
                x = canvasSize.width / 2f - 130f * density * viewport.zoom,
                y = canvasSize.height / 2f - 66f * density * viewport.zoom,
            ),
            shape = shape,
        )
    }

    fun checkRecoveredMedia(assetId: String) {
        val opened = session ?: return
        if (mediaImportBusy || assetId.isBlank()) return
        mediaImportBusy = true
        mediaImportLabel = Strings.media.checkingAsset()
        val insertionJob =
            uiScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
                try {
                    val asset = awaitActiveMediaRead { repository.getAsset(opened, assetId) }
                    val recovered = recoveredMediaAssetForSession(opened, latestSession, assetId, asset) ?: return@launch
                    // An older list request must not overwrite the explicit, newer per-ID read.
                    workspaceAssetsLoadEpoch++
                    workspaceAssetsLoading = false
                    workspaceAssetsUnavailable = false
                    workspaceAssets = workspaceAssets + (recovered.id to recovered)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    val current = latestSession
                    if (current?.userId == opened.userId && current.clientId == opened.clientId &&
                        current.workspace.id == opened.workspace.id
                    ) {
                        statusMessage = Strings.media.metadataUnavailable()
                    }
                } finally {
                    mediaImportBusy = false
                    mediaImportJob = null
                    mediaImportLabel = ""
                }
            }
    }

    fun insertStoredMedia(entry: MediaAssetLibraryEntry) {
        val openedSession = session ?: return
        if (inputBlocked || !workspaceChangeAllowed || connectionFailed || !entry.insertable) return
        fun originalMediaScope(): Boolean = latestSession?.let {
            it.userId == openedSession.userId && it.clientId == openedSession.clientId &&
                it.workspace.id == openedSession.workspace.id
        } == true
        mediaImportBusy = true
        mediaImportLabel = Strings.media.checkingAsset()
        val insertionJob =
            uiScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
                var publicationAttempted = false
                try {
                    val asset = awaitActiveMediaRead { repository.getAsset(openedSession, entry.asset.id) }
                    coroutineContext.ensureActive()
                    val current = latestSession
                    if (!canInsertMediaInSession(openedSession, current, connectionFailed)) return@launch
                    checkNotNull(current)
                    require(asset.id == entry.asset.id && asset.workspaceId == current.workspace.id)
                    workspaceAssets = workspaceAssets + (asset.id to asset)
                    val node =
                        mediaNodeFromReadyAsset(
                            asset,
                            current.workspace.id,
                            CanvasObjectId(randomUuid()),
                            viewport.screenToWorld(Vec2(canvasSize.width / 2f, canvasSize.height / 2f)),
                            density,
                            (
                                history.workspace.objects.values
                                    .maxOfOrNull { it.zIndex } ?: 0L
                            ) + 1,
                            entry.title,
                            requestedAssetId = entry.asset.id,
                        )
                    // Once this boundary is crossed, failure is not proof of rollback. The
                    // retained draft/receipt owns this node ID; do not invite a new insertion.
                    publicationAttempted = true
                    val inserted = executeAwaited(CreateObjectsOperation("reuse-media-${node.id.value}", listOf(node)))
                    if (originalMediaScope()) {
                        if (inserted) {
                            selectedIds = setOf(node.id)
                            selectedRelationId = null
                            multiSelectionMode = false
                        } else {
                            statusMessage = Strings.media.assetInsertUnconfirmed()
                        }
                    }
                } catch (
                    error: CancellationException,
                ) {
                    if (publicationAttempted && originalMediaScope()) statusMessage = Strings.media.assetInsertUnconfirmed()
                    throw error
                } catch (_: Exception) {
                    if (originalMediaScope()) statusMessage = if (publicationAttempted) Strings.media.assetInsertUnconfirmed()
                        else Strings.media.assetInsertFailed()
                } finally {
                    // A late callback from a cancelled read must not clear another import's UI.
                    if (mediaImportJob === coroutineContext[Job]) {
                        mediaImportBusy = false
                        mediaImportJob = null
                        mediaImportLabel = ""
                    }
                }
            }
        // Install ownership before a local/in-memory GET can complete synchronously.
        mediaImportJob = insertionJob
        insertionJob.start()
    }

    fun startMediaImport() {
        val picker = mediaImportRuntime.selectSource ?: return
        val importSession = session ?: return
        if (inputBlocked || !workspaceChangeAllowed) return
        if (!repository.isLocalOnly) {
            if (preparedMediaController != null) return
            try {
                preparedMediaController = repository.preparedMediaImport(importSession) {
                    latestSession?.let {
                        it.userId == importSession.userId && it.clientId == importSession.clientId &&
                            it.workspace.id == importSession.workspace.id && it.canEditContent
                    } == true && !connectionFailed
                }
                if (preparedMediaController == null) statusMessage = Strings.media.v2Unavailable()
            } catch (_: Exception) { statusMessage = Strings.media.v2Unavailable() }
            // Server imports must not silently fall back to non-durable v1 prepare.
            return
        }
        val gateway = assetGateway ?: return
        workspaceDeleteArmed = false
        mediaImportBusy = true
        mediaImportLabel = Strings.media.selecting()
        mediaImportJob =
            uiScope.launch {
                var selectedSource: AssetTransferSource? = null
                var recoveryAssetId: String? = null
                var lastImportStage: AssetImportStage? = null

                fun currentImportScope(): Boolean =
                    latestSession?.let {
                        it.userId == importSession.userId && it.clientId == importSession.clientId &&
                            it.workspace.id == importSession.workspace.id
                    } == true
                suspend fun retainMediaRecovery(assetId: String) {
                    mediaRecoveryWriteMutex.lock()
                    try {
                        withContext(kotlinx.coroutines.Dispatchers.Default) {
                            // Read back an existing reminder instead of blindly retrying its write.
                            if (assetId !in mediaRecoveryStore.list(importSession.userId, importSession.workspace.id.value)) {
                                mediaRecoveryStore.record(importSession.userId, importSession.workspace.id.value, assetId)
                            }
                        }
                    } finally { mediaRecoveryWriteMutex.unlock() }
                    if (currentImportScope()) mediaRecoveryRevision++
                }
                try {
                    val source = picker()
                    selectedSource = source
                    if (source == null) {
                        if (currentImportScope()) statusMessage = Strings.media.importCancelled()
                        return@launch
                    }
                    val imported =
                        AssetImportCoordinator(gateway, beforeComplete = ::retainMediaRecovery,
                            onRecoveryRequired = ::retainMediaRecovery).import(importSession, source) { stage ->
                            lastImportStage = stage
                            val label =
                                when (stage) {
                                    AssetImportStage.Validating, AssetImportStage.Preparing -> {
                                        Strings.media.preparing()
                                    }

                                    is AssetImportStage.Uploading -> {
                                        val percent = (stage.uploadedBytes * 100 / stage.totalBytes).toString()
                                        if (repository.isLocalOnly) Strings.media.savingLocal(percent) else Strings.media.uploading(percent)
                                    }

                                    AssetImportStage.Confirming -> {
                                        if (repository.isLocalOnly) Strings.media.confirmingLocal() else Strings.media.confirming()
                                    }

                                    is AssetImportStage.Processing -> {
                                        Strings.media.processing()
                                    }

                                    is AssetImportStage.Ready -> {
                                        recoveryAssetId = stage.imported.asset.id
                                        if (repository.isLocalOnly) Strings.media.confirmingLocal() else Strings.media.confirming()
                                    }

                                    is AssetImportStage.RecoveryRequired -> {
                                        recoveryAssetId = stage.assetId
                                        Strings.media.importRecoveryRequired(stage.assetId)
                                    }
                                }
                            if (currentImportScope()) mediaImportLabel = label
                        }
                    coroutineContext.ensureActive()
                    val current = latestSession
                    if (!canInsertMediaInSession(importSession, current, connectionFailed)) {
                        if (currentImportScope()) statusMessage = Strings.media.importNotInserted()
                        return@launch
                    }
                    checkNotNull(current)
                    val asset = imported.asset
                    val center = viewport.screenToWorld(Vec2(canvasSize.width / 2f, canvasSize.height / 2f))
                    val node =
                        mediaNodeFromReadyAsset(
                            asset,
                            current.workspace.id,
                            CanvasObjectId(randomUuid()),
                            center,
                            density,
                            (
                                history.workspace.objects.values
                                    .maxOfOrNull { it.zIndex } ?: 0L
                            ) + 1,
                            source.displayName,
                            imported.thumbnailAssetId ?: asset.thumbnailAssetId,
                        )
                    workspaceAssets = workspaceAssets + (asset.id to asset)
                    if (executeAwaited(CreateObjectsOperation("import-${node.id.value}", listOf(node)))) {
                        selectedIds = setOf(node.id)
                        selectedRelationId = null
                        multiSelectionMode = false
                    } else {
                        statusMessage = Strings.media.importNotInserted()
                    }
                } catch (error: CancellationException) {
                    if (currentImportScope()) {
                        statusMessage =
                            recoveryAssetId?.let { Strings.media.importRecoveryRequired(it) } ?: Strings.media.importCancelled()
                    }
                    throw error
                } catch (_: AssetTransferUnavailableException) {
                    if (currentImportScope()) {
                        statusMessage =
                            recoveryAssetId?.let { Strings.media.importRecoveryRequired(it) } ?: Strings.media.transferUnavailable()
                    }
                } catch (error: Exception) {
                    if (currentImportScope()) {
                        statusMessage = recoveryAssetId?.let { Strings.media.importRecoveryRequired(it) }
                            ?: mediaImportFailure(error, lastImportStage).message()
                    }
                } finally {
                    if (recoveryAssetId != null && currentImportScope()) workspaceAssetsRefreshAttempt++
                    withContext(NonCancellable) {
                        runCatching { selectedSource?.release() }
                    }
                    mediaImportBusy = false
                    mediaImportJob = null
                    mediaImportLabel = ""
                }
            }
    }

    fun startEditingSelectedNode(): Boolean {
        val node =
            selectedIds
                .singleOrNull()
                ?.let(history.workspace::objectById) as? TextNode
                ?: return false
        if (node.locked || inputBlocked) return false
        selectedRelationId = null
        compactInspectorExpanded = false
        multiSelectionMode = false
        editingId = node.id
        return true
    }

    suspend fun awaitHistoryPublicationTurn(owner: WorkspaceSession): Boolean {
        if (repository.awaitsDraftPublication || repository.awaitsHistoryCommit) {
            snapshotFlow {
                (!syncInProgress && submissionQueue.isEmpty && !draftPublicationBusy) || connectionFailed ||
                    session?.userId != owner.userId || session?.clientId != owner.clientId || session?.workspace?.id != owner.workspace.id
            }.first { it }
        }
        return !connectionFailed && !workspaceSwitchInProgress && !draftPublicationBusy &&
            session?.userId == owner.userId && session?.clientId == owner.clientId && session?.workspace?.id == owner.workspace.id
    }

    fun clearHistorySelection() {
        selectedIds = emptySet()
        selectedRelationId = null
        editingId = null
        dragPreviews = emptyMap()
        transformPreviews = emptyMap()
        alignmentGuides = AlignmentGuides()
    }

    fun undo() {
        if (inputBlocked || !history.canUndo) return
        val owner = session ?: return
        uiScope.launch {
            if (awaitHistoryPublicationTurn(owner) && history.canUndo && synchronizeAwaited(history.undo(remoteRestoration = true),
                    intent = cg.creamgod.boarderless.domain.history.WorkspaceHistoryIntent.Undo)) {
                clearHistorySelection()
            }
        }
    }

    fun redo() {
        if (inputBlocked || !history.canRedo) return
        val owner = session ?: return
        uiScope.launch {
            if (awaitHistoryPublicationTurn(owner) && history.canRedo && synchronizeAwaited(history.redo(remoteRestoration = true),
                    intent = cg.creamgod.boarderless.domain.history.WorkspaceHistoryIntent.Redo)) {
                clearHistorySelection()
            }
        }
    }

    fun deleteSelection() {
        if (inputBlocked) return
        selectedRelationId?.let { relationId ->
            history.workspace.relationById(relationId)?.let { relation ->
                dispatchOperation(DeleteRelationsOperation("delete-relation-${relation.id.value}", listOf(relation)),
                    onSaved = { selectedRelationId = null })
            }
            return
        }
        val selectedGroupIds =
            selectedIds.filterTo(mutableSetOf()) {
                history.workspace.objectById(it) is GroupFrame
            }
        val effectiveIds = selectedIds + descendantObjectIds(history.workspace, selectedGroupIds)
        val selectedObjects =
            effectiveIds
                .mapNotNull(history.workspace::objectById)
                .sortedBy { if (it is GroupFrame) 0 else 1 }
        if (selectedObjects.any { it.locked }) {
            statusMessage = Strings.status.unlockSelectedObjectsBeforeDeleting()
            return
        }
        if (selectedObjects.isNotEmpty()) {
            val touchingRelations =
                history.workspace.relations.values.filter { relation ->
                    relation.sourceObjectId in effectiveIds || relation.targetObjectId in effectiveIds
                }
            val deleting =
                DeleteObjectsOperation(
                    operationId = "delete-selection-${history.workspace.version}",
                    objects = selectedObjects,
                    relations = touchingRelations,
                )
            val operation =
                runCatching {
                    cg.creamgod.boarderless.domain.history.deleteSequenceAware(
                        history.workspace,
                        deleting,
                        "delete-sequence-metadata-${history.workspace.version}",
                    )
                }.getOrNull() ?: return
            dispatchOperation(operation, onSaved = ::clearHistorySelection)
        } else {
            selectedIds = emptySet()
            editingId = null
        }
    }

    fun updateSelectedRelation(update: (RelationAttributes) -> RelationAttributes) {
        val relation = selectedRelationId?.let(history.workspace::relationById) ?: return
        val before =
            RelationAttributes(
                direction = relation.direction,
                intent = relation.intent,
                label = relation.label,
                colorToken = relation.colorToken,
                geometry = relation.geometry,
            )
        val after = update(before)
        if (before == after) return
        dispatchOperation(
            UpdateRelationAttributesOperation(
                operationId = "update-relation-${relation.id.value}-${history.workspace.version}",
                changes =
                    listOf(
                        RelationAttributesChange(relation.id, relation.version, before, after),
                    ),
            ),
        )
    }

    fun fitContent() {
        val bounds = canvasObjectBounds(history.workspace.objects.values)
        viewport =
            if (bounds == null || canvasSize == IntSize.Zero) {
                Viewport(pan = Vec2(120f * density, 96f * density))
            } else {
                viewport.fit(
                    worldTopLeft = bounds.topLeft,
                    worldBottomRight = bounds.bottomRight,
                    screenSize = CanvasSize(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
                    padding = 64f * density,
                )
            }
    }

    fun zoomCanvas(factor: Float) {
        if (canvasSize == IntSize.Zero) return
        val screenCenter = Vec2(canvasSize.width / 2f, canvasSize.height / 2f)
        viewport = viewport.zoomAt(screenCenter, factor)
    }

    fun resetCanvasZoom() {
        if (canvasSize == IntSize.Zero) return
        zoomCanvas(1f / viewport.zoom)
    }

    fun updateSelectedNodes(
        operationName: String,
        update: (node: TextNode, index: Int) -> TextNodeAttributes,
    ) {
        val nodes =
            selectedIds
                .mapNotNull { history.workspace.objectById(it) as? TextNode }
                .sortedBy { it.zIndex }
        val changes =
            nodes.mapIndexedNotNull { index, node ->
                val before = TextNodeAttributes(node.zIndex, node.locked, node.colorToken, node.shape, node.vectorPath, node.textPlacement)
                val after = update(node, index)
                if (before == after) null else TextNodeAttributesChange(node.id, node.version, before, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateTextNodeAttributesOperation(
                    operationId = "$operationName-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun updateSelectedGroups(
        operationName: String,
        update: (group: GroupFrame, index: Int) -> GroupFrameAttributes,
    ) {
        val groups =
            selectedIds
                .mapNotNull { history.workspace.objectById(it) as? GroupFrame }
                .sortedBy { it.zIndex }
        val changes =
            groups.mapIndexedNotNull { index, group ->
                val before = GroupFrameAttributes(group.zIndex, group.locked, group.colorToken, group.title)
                val after = update(group, index)
                if (before == after) null else GroupFrameAttributesChange(group.id, group.version, before, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateGroupFrameAttributesOperation(
                    operationId = "$operationName-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun updateSelectedMedia(
        operationName: String,
        update: (node: CanvasObject, index: Int) -> MediaNodeAttributes,
    ) {
        val media =
            selectedIds
                .mapNotNull { history.workspace.objectById(it)?.takeIf { node -> node.isMediaObject } }
                .sortedBy { it.zIndex }
        val changes =
            media.mapIndexedNotNull { index, node ->
                val before = MediaNodeAttributes(node.zIndex, node.locked, node.mediaAltText)
                val after = update(node, index)
                if (before == after) null else MediaNodeAttributesChange(node.id, node.version, before, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateMediaNodeAttributesOperation(
                    operationId = "$operationName-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun reorderSelectedNodeLayers(move: LayerMove) {
        val nodes =
            history.workspace.objects.values
                .filterIsInstance<TextNode>()
        val selectedNodeIds =
            selectedIds.filterTo(mutableSetOf()) { id ->
                history.workspace.objectById(id) is TextNode
            }
        val updates = layerZIndexUpdates(nodes, selectedNodeIds, move)
        val changes =
            nodes.mapNotNull { node ->
                val nextZIndex = updates[node.id] ?: return@mapNotNull null
                TextNodeAttributesChange(
                    objectId = node.id,
                    expectedVersion = node.version,
                    before = TextNodeAttributes(node.zIndex, node.locked, node.colorToken, node.shape, node.vectorPath, node.textPlacement),
                    after = TextNodeAttributes(nextZIndex, node.locked, node.colorToken, node.shape, node.vectorPath, node.textPlacement),
                )
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateTextNodeAttributesOperation(
                    operationId = "layer-node-${move.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun reorderSelectedGroupLayers(move: LayerMove) {
        val groups =
            history.workspace.objects.values
                .filterIsInstance<GroupFrame>()
        val selectedGroupIds =
            selectedIds.filterTo(mutableSetOf()) { id ->
                history.workspace.objectById(id) is GroupFrame
            }
        val updates = layerZIndexUpdates(groups, selectedGroupIds, move)
        val changes =
            groups.mapNotNull { group ->
                val nextZIndex = updates[group.id] ?: return@mapNotNull null
                GroupFrameAttributesChange(
                    objectId = group.id,
                    expectedVersion = group.version,
                    before = GroupFrameAttributes(group.zIndex, group.locked, group.colorToken, group.title),
                    after = GroupFrameAttributes(nextZIndex, group.locked, group.colorToken, group.title),
                )
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateGroupFrameAttributesOperation(
                    operationId = "layer-group-${move.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun reorderSelectedMediaLayers(move: LayerMove) {
        val media =
            history.workspace.objects.values
                .filter { it.isMediaObject }
        val selectedMediaIds =
            selectedIds.filterTo(mutableSetOf()) { id ->
                history.workspace.objectById(id)?.isMediaObject == true
            }
        val updates = layerZIndexUpdates(media, selectedMediaIds, move)
        val changes =
            media.mapNotNull { node ->
                val nextZIndex = updates[node.id] ?: return@mapNotNull null
                MediaNodeAttributesChange(
                    objectId = node.id,
                    expectedVersion = node.version,
                    before = MediaNodeAttributes(node.zIndex, node.locked, node.mediaAltText),
                    after = MediaNodeAttributes(nextZIndex, node.locked, node.mediaAltText),
                )
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                UpdateMediaNodeAttributesOperation(
                    operationId = "layer-media-${move.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun transformSelectedNodesAsSelection(
        operationName: String,
        update: (Map<CanvasObjectId, CanvasTransform>) -> Map<CanvasObjectId, CanvasTransform>,
    ) {
        val nodesById =
            selectedIds
                .mapNotNull { id ->
                    val node = history.workspace.objectById(id) as? TextNode ?: return@mapNotNull null
                    if (node.locked) null else node.id to node
                }.toMap()
        val afterById = update(nodesById.mapValues { it.value.transform })
        val changes =
            nodesById.mapNotNull { (id, node) ->
                val after = afterById[id] ?: return@mapNotNull null
                if (after == node.transform) null else TransformChange(id, node.version, node.transform, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                TransformObjectsOperation(
                    operationId = "$operationName-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun connectNodes(
        source: CanvasObject,
        target: CanvasObject,
        intent: String,
        direction: RelationDirection,
        onConnected: (RelationId) -> Unit,
    ) {
        if (inputBlocked || source.id == target.id) return
        val duplicate =
            history.workspace.relations.values.any {
                it.sourceObjectId == source.id && it.targetObjectId == target.id && it.intent == intent
            }
        if (duplicate && !repository.supportsRelationGeometry) {
            statusMessage = Strings.status.thoseNodesAlreadyHaveConnection(relationIntentLabel(intent).lowercase())
            return
        }
        val relationId = RelationId(randomUuid())
        dispatchOperation(
                CreateRelationsOperation(
                    operationId = "connect-${history.workspace.version}",
                    relations =
                        listOf(
                            Relation(
                                id = relationId,
                                sourceObjectId = source.id,
                                targetObjectId = target.id,
                                direction = direction,
                                intent = intent,
                            ),
                        ),
                ),
                onSaved = { onConnected(relationId) },
            )
    }

    fun createSelectedSelfLoop() {
        if (!repository.supportsRelationGeometry || inputBlocked) return
        val node = selectedIds.singleOrNull()?.let(history.workspace::objectById) ?: return
        if (!relationEndpointsUnlocked(history.workspace, node.id, node.id)) {
            statusMessage = Strings.relationGeometry.lockedHint()
            return
        }
        if (node !in
            history.workspace.objects.values
                .connectableNodes() || node.transform.size.width <= 0 ||
            node.transform.size.height <= 0
        ) {
            return
        }
        val count =
            history.workspace.relations.values
                .count { it.sourceObjectId == node.id && it.targetObjectId == node.id }
        val relation =
            Relation(
                RelationId(randomUuid()),
                sourceObjectId = node.id,
                targetObjectId = node.id,
                geometry =
                    cg.creamgod.boarderless.domain.model.RelationGeometry(
                        route =
                            cg.creamgod.boarderless.domain.model.RelationRoute.Loop(
                                extent =
                                    (
                                        80f +
                                            count * 32f
                                    ).coerceAtMost(4096f),
                            ),
                    ),
            )
        if (runCatching { relationWorldRoute(relation, history.workspace.objects) }.getOrNull() == null) return
        dispatchOperation(CreateRelationsOperation(randomUuid(), listOf(relation)), onSaved = {
            selectedRelationId = relation.id
            selectedIds = emptySet()
        })
    }

    fun applyRelationGeometry(
        original: Relation,
        geometry: cg.creamgod.boarderless.domain.model.RelationGeometry,
    ) {
        if (!relationEndpointsUnlocked(history.workspace, original.sourceObjectId, original.targetObjectId)) {
            statusMessage = Strings.relationGeometry.lockedHint()
            return
        }
        if (!repository.supportsRelationGeometry || inputBlocked || selectedRelationId != original.id ||
            history.workspace.relations[original.id] != original
        ) {
            return
        }
        val candidate = runCatching { original.copy(geometry = geometry) }.getOrNull() ?: return
        val points = runCatching { relationWorldRoute(candidate, history.workspace.objects) }.getOrNull() ?: return
        val placement = geometry.labelPlacement as? cg.creamgod.boarderless.domain.model.RelationLabelPlacement.Manual
        if (placement != null && manualRelationLabelAnchor(points, placement) == null) return
        updateSelectedRelation { it.copy(geometry = geometry) }
    }

    fun connectSelected(
        intent: String,
        direction: RelationDirection,
    ) {
        val nodes =
            selectedIds
                .mapNotNull { history.workspace.objectById(it) }
                .connectableNodes()
                .sortedBy { it.zIndex }
        if (nodes.size != 2) return
        connectNodes(nodes[0], nodes[1], intent, direction) { relationId ->
            selectedIds = emptySet()
            selectedRelationId = relationId
        }
    }

    fun selectionClipboardPayload(): ClipboardPayload? = workspaceClipboardPayload(history.workspace, selectedIds)

    fun copySelection(): ClipboardPayload? {
        val payload = selectionClipboardPayload() ?: return null
        @Suppress("DEPRECATION")
        clipboardManager.setText(AnnotatedString(ClipboardJson.encodeToString(payload)))
        val objectCount = payload.nodes.size + payload.groups.size + payload.media.size + payload.externalMedia.size
        statusMessage = Strings.status.copiedObjects(objectCount)
        return payload
    }

    fun cutSelection() {
        if (inputBlocked) return
        val payload = selectionClipboardPayload() ?: return
        if (!selectionMediaAvailable(payload, session?.workspace?.id, workspaceAssets)) {
            statusMessage = Strings.media.selectionAssetsUnavailable()
            return
        }
        if (copySelection() != null) deleteSelection()
    }

    fun pastePayload(
        payload: ClipboardPayload,
        targetWorldPosition: Vec2? = null,
    ) {
        if (inputBlocked) return
        if (!repository.supportsExternalMedia && payload.externalMedia.isNotEmpty()) {
            statusMessage = Strings.giphy.unsupportedWorkspace()
            return
        }
        if (!repository.supportsSequenceDiagrams && payload.sequenceDiagrams.isNotEmpty()) {
            statusMessage = Strings.sequence.unavailable()
            return
        }
        if ((!repository.supportsVectorPaths && payload.nodes.any { it.vectorPath != null }) ||
            (!repository.isLocalOnly && payload.nodes.any { it.textPlacement != null })) {
            statusMessage = Strings.penDraft.unavailable()
            return
        }
        if (!repository.supportsRelationGeometry && payload.relations.any { it.geometry != null || it.sourceId == it.targetId }) {
            statusMessage = Strings.relationGeometry.unavailable()
            return
        }
        when (validateClipboardPayload(payload)) {
            null -> {
                Unit
            }

            ClipboardPayloadIssue.UnsupportedVersion -> {
                statusMessage = Strings.status.clipboardUsesUnsupportedBoarderlessVersion()
                return
            }

            ClipboardPayloadIssue.UnsupportedShape -> {
                statusMessage = Strings.library.thisComponentUsesUnsupportedNode()
                return
            }

            else -> {
                statusMessage = Strings.status.clipboardSelectionIsInvalid()
                return
            }
        }
        if (!selectionMediaAvailable(payload, session?.workspace?.id, workspaceAssets)) {
            statusMessage = Strings.media.selectionAssetsUnavailable()
            return
        }
        val insertion = runCatching {
            prepareClipboardInsertion(payload, history.workspace, targetWorldPosition, Vec2(32f * density, 32f * density))
        }.getOrElse {
            statusMessage = Strings.status.quickSchemeCouldNotBe()
            return
        }
        val attempt = ClipboardPasteDraft(checkNotNull(session), history.workspace, payload, insertion)
        dispatchOperation(insertion.operation,
            onSaved = {
                selectedIds = insertion.selectedIds
                selectedRelationId = null
                editingId = null
            },
            onFailed = { pendingClipboardPaste = attempt },
        )
    }

    fun pasteFromClipboard() {
        if (inputBlocked) return
        @Suppress("DEPRECATION")
        val text = clipboardManager.getText()?.text
        if (text.isNullOrBlank()) {
            statusMessage = Strings.status.clipboardIsEmpty()
            return
        }
        val payload = runCatching {
            require(text.length <= 1024 * 1024 && text.encodeToByteArray(throwOnInvalidSequence = true).size <= 1024 * 1024)
            ClipboardJson.decodeFromJsonElement(ClipboardPayload.serializer(), cg.creamgod.boarderless.data.parseStrictJsonObject(text))
        }.getOrNull()
        if (payload == null) {
            statusMessage = Strings.status.clipboardDoesNotContainBoarderless()
        } else {
            pastePayload(payload)
        }
    }

    fun duplicateSelection() {
        if (inputBlocked) return
        selectionClipboardPayload()?.let(::pastePayload)
    }

    suspend fun refreshSchemes(): Result<List<QuickScheme>> = try {
        Result.success(quickSchemeStore.list())
    } catch (cancelled: CancellationException) { throw cancelled }
    catch (failure: Exception) { Result.failure(failure) }

    fun runSchemeAction(action: suspend () -> Unit): Job? {
        if (schemesBusy || schemeTransferBusy) return null
        schemesBusy = true
        val epoch = ++schemeLibraryEpoch
        schemeLibraryJob = uiScope.launch {
            try { action() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { statusMessage = Strings.schemes.saveUnconfirmed() }
            finally { if (schemeLibraryEpoch == epoch) schemesBusy = false }
        }
        return schemeLibraryJob
    }

    suspend fun saveQuickSchemeAwaited(payload: ClipboardPayload, sourceWorkspaceId: String) {
        val saved =
            try {
                quickSchemeStore.save(
                    payload = ClipboardJson.encodeToString(payload),
                    schemaVersion = payload.version,
                    sourceWorkspaceId =
                        sourceWorkspaceId.takeIf { payload.media.isNotEmpty() },
                )
            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                statusMessage = Strings.schemes.saveUnconfirmed()
                refreshSchemes()
                    .onSuccess {
                        schemes = it
                        schemesUnavailable = false
                    }.onFailure { schemesUnavailable = true }
                return
            }
        schemes =
            try {
                quickSchemeStore.list()
            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                schemesUnavailable = true
                statusMessage = Strings.schemes.libraryUnavailable()
                return
            }
        schemesUnavailable = false
        selectedSchemeId = saved.id
        schemeNameDraft = saved.name
        statusMessage = Strings.status.saved(saved.name)
    }

    fun saveQuickScheme() {
        val payload = selectionClipboardPayload() ?: return
        val source = history.workspace.id.value
        runSchemeAction { saveQuickSchemeAwaited(payload, source) }
    }


    fun insertScheme(scheme: QuickScheme) {
        val payload = decodeQuickSchemePayload(scheme)
        if (payload == null) {
            statusMessage = Strings.status.quickSchemeCouldNotBe()
        } else if (!quickSchemeMediaAvailable(scheme, payload, session?.workspace?.id, workspaceAssets)) {
            statusMessage = Strings.schemes.mediaSourceUnavailable()
        } else {
            pastePayload(payload)
        }
    }

    fun insertLibraryComponent(
        entry: ComponentLibraryEntry,
        screenPosition: Vec2,
    ): Boolean {
        if (inputBlocked) return false
        val component = libraryComponents.firstOrNull { it.entry.id == entry.id } ?: return false
        val previousIds =
            history.workspace.objects.keys
                .toSet()
        pastePayload(component.payload, viewport.screenToWorld(screenPosition))
        if (history.workspace.objects.keys == previousIds) return false
        statusMessage = Strings.status.inserted(entry.title)
        runCatching { libraryRecent = libraryPreferences.recordInsertion(entry.id) }
            .onFailure { statusMessage = Strings.library.preferencesUnavailable() }
        return true
    }

    fun finishLibraryDrag(
        entry: ComponentLibraryEntry,
        screenPosition: Vec2,
    ) {
        libraryDragPreview = null
        val droppedOnCanvas =
            isLibraryDropOnCanvas(
                screenPosition = screenPosition,
                canvasSize = CanvasSize(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
                density = density,
            )
        if (droppedOnCanvas) {
            insertLibraryComponent(entry, screenPosition)
        } else {
            statusMessage = Strings.status.componentDragCancelled()
        }
    }

    fun exportSelectedScheme() {
        val selected = schemes.singleOrNull { it.id == selectedSchemeId } ?: return
        if (schemeTransferBusy || incomingScheme != null || draftBackupRuntime.chooseDestination == null) return
        val scopeId = draftReviewScopeId

        fun current() = latestDraftReviewScopeId == scopeId && latestSession != null && !connectionFailed && !workspaceSwitchInProgress
        schemeTransferBusy = true
        uiScope.launch {
            try {
                val result =
                    exportQuickScheme(draftBackupRuntime, selected, ::current) {
                        quickSchemeStore.list().singleOrNull { it.id == selected.id }
                    }
                if (current()) {
                    statusMessage =
                        when (result) {
                            cg.creamgod.boarderless.data.DraftBackupResult.Saved -> Strings.schemes.fileSaved()
                            cg.creamgod.boarderless.data.DraftBackupResult.DownloadRequested -> Strings.schemes.downloadRequested()
                            cg.creamgod.boarderless.data.DraftBackupResult.Cancelled -> Strings.schemes.transferCancelled()
                        }
                }
            } catch (
                cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (
                _: Exception,
            ) {
                if (current()) statusMessage = Strings.schemes.transferFailed()
            } finally {
                if (latestDraftReviewScopeId == scopeId) schemeTransferBusy = false
            }
        }
    }

    fun importSchemeFile() {
        if (schemeTransferBusy || incomingScheme != null || draftImportRuntime.selectJson == null) return
        val scopeId = draftReviewScopeId

        fun current() = latestDraftReviewScopeId == scopeId && latestSession != null && !connectionFailed && !workspaceSwitchInProgress
        schemeTransferBusy = true
        uiScope.launch {
            try {
                val content =
                    cg.creamgod.boarderless.data
                        .selectWorkspaceDraftBackup(draftImportRuntime, ::current)
                if (current()) {
                    if (content == null) {
                        statusMessage = Strings.schemes.transferCancelled()
                    } else {
                        val reviewed = QuickSchemeTransferCodec.decode(content)
                        if (current()) {
                            incomingScheme = reviewed
                            incomingSchemeRequestId = randomUuid()
                            incomingSchemeConfirmed = false
                        }
                    }
                }
            } catch (
                cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (
                _: Exception,
            ) {
                if (current()) statusMessage = Strings.schemes.transferFailed()
            } finally {
                if (latestDraftReviewScopeId == scopeId) schemeTransferBusy = false
            }
        }
    }

    suspend fun renameSelectedSchemeAwaited(id: Int, name: String) {
        val renamed =
            try {
                quickSchemeStore.rename(id, name)
            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                statusMessage = Strings.schemes.saveUnconfirmed()
                refreshSchemes()
                    .onSuccess {
                        schemes = it
                        schemesUnavailable = false
                    }.onFailure {
                        schemesUnavailable =
                            true
                    }
                return
            } ?: return
        schemes =
            try {
                quickSchemeStore.list()
            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                schemesUnavailable = true
                statusMessage = Strings.schemes.libraryUnavailable()
                return
            }
        schemeNameDraft = renamed.name
        statusMessage = Strings.status.renamed(renamed.name)
    }

    fun renameSelectedScheme() {
        val id = selectedSchemeId ?: return
        val name = schemeNameDraft
        runSchemeAction { renameSelectedSchemeAwaited(id, name) }
    }


    suspend fun deleteSelectedSchemeAwaited(id: Int, deletedName: String) {
        try {
            if (!quickSchemeStore.delete(id)) return
        } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
            statusMessage = Strings.schemes.saveUnconfirmed()
            refreshSchemes()
                .onSuccess {
                    schemes = it
                    schemesUnavailable = false
                }.onFailure {
                    schemesUnavailable =
                        true
                }
            return
        }
        schemes =
            try {
                quickSchemeStore.list()
            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                schemesUnavailable = true
                statusMessage = Strings.schemes.libraryUnavailable()
                return
            }
        selectedSchemeId = schemes.lastOrNull()?.id
        schemeNameDraft = schemes.lastOrNull()?.name.orEmpty()
        statusMessage = Strings.status.deleted(deletedName)
    }

    fun deleteSelectedScheme() {
        val id = selectedSchemeId ?: return
        val name = schemes.firstOrNull { it.id == id }?.name ?: return
        runSchemeAction { deleteSelectedSchemeAwaited(id, name) }
    }


    fun groupSelection() {
        val selectedObjects = selectedIds.mapNotNull(history.workspace::objectById)
        if (selectedObjects.size < 2 || inputBlocked) return
        if (selectedObjects.any { it.locked }) {
            statusMessage = Strings.status.unlockObjectsBeforeGroupingThem()
            return
        }
        if (selectedObjects.any { it.parentId in selectedIds }) {
            statusMessage = Strings.status.selectGroupOrItsChild()
            return
        }
        val parentIds = selectedObjects.map { it.parentId }.distinct()
        if (parentIds.size > 1) {
            statusMessage = Strings.status.objectsMustShareSameParent()
            return
        }
        val padding = 40f * density
        val groupTransform = groupFrameTransform(selectedObjects, padding) ?: return
        val group =
            GroupFrame(
                id = CanvasObjectId(randomUuid()),
                parentId = parentIds.single(),
                zIndex = selectedObjects.minOf { it.zIndex } - 1L,
                transform = groupTransform,
                title =
                    Strings.content.group(
                        history.workspace.objects.values
                            .count { it is GroupFrame } + 1,
                    ),
            )
        dispatchOperation(
            TransactionOperation(
                operationId = "group-${history.workspace.version}",
                operations =
                    listOf(
                        CreateObjectsOperation("create-group-${group.id.value}", listOf(group)),
                        ReparentObjectsOperation(
                            operationId = "parent-group-${group.id.value}",
                            changes =
                                selectedObjects.map { canvasObject ->
                                    ParentChange(canvasObject.id, canvasObject.version, canvasObject.parentId, group.id)
                                },
                        ),
                    ),
            ),
            onSaved = {
                if (history.workspace.objectById(group.id) is GroupFrame) {
                    selectedIds = setOf(group.id)
                    selectedRelationId = null
                    multiSelectionMode = false
                }
            },
        )
    }

    fun ungroup(group: GroupFrame) {
        if (inputBlocked || group.id in history.workspace.sequenceDiagrams) return
        val children =
            history.workspace.objects.values
                .filter { it.parentId == group.id }
        val touchingRelations =
            history.workspace.relations.values.filter { relation ->
                relation.sourceObjectId == group.id || relation.targetObjectId == group.id
            }
        val operations =
            buildList {
                if (children.isNotEmpty()) {
                    add(
                        ReparentObjectsOperation(
                            operationId = "unparent-${group.id.value}",
                            changes =
                                children.map { child ->
                                    ParentChange(child.id, child.version, group.id, group.parentId)
                                },
                        ),
                    )
                }
                add(
                    DeleteObjectsOperation(
                        operationId = "delete-group-${group.id.value}",
                        objects = listOf(group),
                        relations = touchingRelations,
                    ),
                )
            }
        dispatchOperation(
            if (operations.size == 1) {
                operations.single()
            } else {
                TransactionOperation("ungroup-${history.workspace.version}", operations)
            },
            onSaved = {
                selectedIds = children.mapTo(mutableSetOf()) { it.id }
                selectedRelationId = null
            },
        )
    }

    fun fitGroupToContents(group: GroupFrame) {
        if (inputBlocked || group.locked || group.id in history.workspace.sequenceDiagrams) return
        val contents =
            descendantObjectIds(history.workspace, setOf(group.id))
                .mapNotNull(history.workspace::objectById)
        val after = fittedGroupFrameTransform(group, contents, padding = 40f * density)
        if (after == null) {
            statusMessage = Strings.common.groupHasNoContentsTo()
            return
        }
        if (after == group.transform) return
        dispatchOperation(
            TransformObjectsOperation(
                operationId = "fit-group-${group.id.value}-${history.workspace.version}",
                changes =
                    listOf(
                        TransformChange(group.id, group.version, group.transform, after),
                    ),
            ),
        )
    }

    fun nudgeSelection(delta: Vec2) {
        if (inputBlocked || selectedIds.isEmpty()) return
        val movingIds = movableSelectionObjectIds(history.workspace, selectedIds)
        if (movingIds.isEmpty()) {
            statusMessage = Strings.status.unlockSelectionAndGroupedContents()
            return
        }
        val changes =
            movingIds.mapNotNull { id ->
                history.workspace.objectById(id)?.let { movingObject ->
                    TransformChange(
                        objectId = id,
                        expectedVersion = movingObject.version,
                        before = movingObject.transform,
                        after = movingObject.transform.copy(position = movingObject.transform.position + delta),
                    )
                }
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                TransformObjectsOperation(
                    operationId = "nudge-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun selectedNodesForAutoLayout(): List<TextNode> =
        selectedIds
            .mapNotNull { history.workspace.objectById(it) as? TextNode }
            .sortedWith(compareBy(TextNode::zIndex, { it.id.value }))

    fun canAutoLayoutSelection(): Boolean {
        val selectedNodes = selectedNodesForAutoLayout()
        return selectedNodes.size >= 2 &&
            selectedNodes.size == selectedIds.size &&
            selectedNodes.none(TextNode::locked) &&
            selectedNodes.map(TextNode::parentId).distinct().size == 1 &&
            !inputBlocked
    }

    fun autoLayoutSelection(mode: DiagramLayoutMode) {
        if (!canAutoLayoutSelection()) return
        val selectedNodes = selectedNodesForAutoLayout()
        val afterById =
            autoLayoutNodeTransforms(
                nodes = selectedNodes,
                relations = history.workspace.relations.values,
                mode = mode,
                horizontalGap = 88f * density,
                verticalGap = 96f * density,
            )
        val changes =
            selectedNodes.mapNotNull { node ->
                val after = afterById[node.id] ?: return@mapNotNull null
                if (after == node.transform) {
                    null
                } else {
                    TransformChange(node.id, node.version, node.transform, after)
                }
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                TransformObjectsOperation(
                    operationId = "auto-layout-${mode.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun canDistributeSelection(): Boolean =
        selectedNodesForAutoLayout().size >= 3 &&
            canAutoLayoutSelection()

    fun distributeSelection(axis: DistributionAxis) {
        if (!canDistributeSelection()) return
        val selectedNodes = selectedNodesForAutoLayout()
        val afterById = distributeNodeTransforms(selectedNodes, axis)
        val changes =
            selectedNodes.mapNotNull { node ->
                val after = afterById[node.id] ?: return@mapNotNull null
                if (after == node.transform) null else TransformChange(node.id, node.version, node.transform, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                TransformObjectsOperation(
                    operationId = "distribute-${axis.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    fun alignSelection(alignment: SelectionAlignment) {
        if (!canAutoLayoutSelection()) return
        val selectedNodes = selectedNodesForAutoLayout()
        val afterById = alignNodeTransforms(selectedNodes, alignment)
        val changes =
            selectedNodes.mapNotNull { node ->
                val after = afterById[node.id] ?: return@mapNotNull null
                if (after == node.transform) null else TransformChange(node.id, node.version, node.transform, after)
            }
        if (changes.isNotEmpty()) {
            dispatchOperation(
                TransformObjectsOperation(
                    operationId = "align-${alignment.name.lowercase()}-${history.workspace.version}",
                    changes = changes,
                ),
            )
        }
    }

    LaunchedEffect(session?.userId, session?.clientId, session?.workspace?.id, session?.role) {
        if (canvasGridScope != null && session?.let(requireNotNull(canvasGridScope)::matches) != true) {
            showCanvasGridStyle = false; canvasGridPreview = null; canvasGridScope = null
        }
        val draft = canvasBackgroundDraft
        if (draft != null && session?.let(draft::matches) != true) {
            showCanvasBackgroundPicker = false
            canvasBackgroundPreview = null
            canvasBackgroundDraft = null
            canvasBackgroundApply = null
            inspectorTextEditing = false
        }
    }

    fun openCanvasBackgroundPicker() {
        canvasBackgroundApply = null
        canvasBackgroundProblem = null
        if (repository.supportsCanvasStyle) {
            if (inputBlocked) return
            val opened = session ?: return
            canvasBackgroundDraft = CanvasStyleDraft.capture(opened, history.workspace)
        }
        colorPickerTargets = null
        colorPreviewToken = null
        canvasBackgroundPreview = null
        showCanvasBackgroundPicker = true
    }
    fun openCanvasGridEditor() {
        if (inputBlocked || !repository.supportsCanvasStyle) return
        val opened = session ?: return
        canvasGridScope = CanvasStyleDraft.capture(opened, history.workspace)
        showCanvasGridStyle = true
    }

    val commandPaletteEntries =
        prioritizeRecentPaletteEntries(
            workspacePaletteEntries(
                WorkspacePaletteContext(
                    history.workspace,
                    selectedIds,
                    selectedRelationId,
                    repository.supportsSequenceDiagrams,
                    repository.supportsVectorPaths,
                    canvasInteractionBlocked,
                    submissionQueue.isEmpty,
                    syncInProgress,
                    inputBlocked,
                    session?.canEditContent == true,
                    session != null,
                    connectionFailed,
                    workspaceSwitchInProgress,
                    pendingRecoveryBusy,
                    mediaImportRuntime.selectSource != null,
                    mediaImportBusy,
                    mediaImportLabel,
                    workspaceChangeAllowed,
                    visibleLibraryEntries,
                    areaSelectionMode,
                    history.canUndo,
                    history.canRedo,
                    canAutoLayoutSelection(),
                    canDistributeSelection(),
                    selectionClipboardPayload() != null,
                    canvasBackgroundLabel(canvasBackgroundToken),
                    displaySettings.showGrid,
                    displaySettings.snapToGrid,
                    reduceTransparency,
                    reduceMotion,
                    languagePreference,
                ),
            ) + listOf(PaletteEntry(id = "edit-sequence", title = Strings.sequence.editTitle(), subtitle = Strings.sequence.editHint(),
                keywords = "sequence edit participant message 時序 編輯 參與者 訊息",
                enabled = repository.supportsSequenceDiagrams && !inputBlocked && !mediaImportBusy && !syncInProgress && submissionQueue.isEmpty &&
                    selectedIds.singleOrNull() in history.workspace.sequenceDiagrams),
                PaletteEntry(id = "layout-default", title = Strings.preferences.layoutUsingDefault(), subtitle = Strings.preferences.defaultNodeLayout(),
                    keywords = "default automatic layout horizontal vertical 預設 自動 排列 水平 垂直",
                    enabled = canAutoLayoutSelection())) + if (canvasExportRuntime.chooseDestination != null) listOf(
                PaletteEntry(id = "export-canvas", title = Strings.canvasExport.title(), subtitle = Strings.canvasExport.hint(),
                    keywords = "export png pdf image 匯出 圖片", enabled = !canvasInteractionBlocked && !brushMode && editingId == null &&
                        !mediaImportBusy && !syncInProgress && submissionQueue.isEmpty && history.workspace.objects.isNotEmpty())
            ) else emptyList(),
            recentCommandPaletteEntryIds,
        )

    fun invokePaletteEntry(entry: PaletteEntry) {
        if (showCommandPalette && entry.enabled && commandPaletteEntries.any { it.id == entry.id }) {
            runCatching { commandPalettePreferences.recordSelection(entry.id) }
                .onSuccess { recentCommandPaletteEntryIds = it }
        }
        showCommandPalette = false
        commandPaletteQuery = ""
        when (entry.id) {
            "export-canvas" -> { if (entry.enabled) showCanvasExport = true }
            "inspect-draft-backup" -> {
                showDraftImport = true
            }

            "create-sequence" -> {
                sequenceEditTarget = null
                showSequenceCreation = true
            }
            "edit-sequence" -> if (entry.enabled) {
                sequenceEditTarget = selectedIds.singleOrNull()
                showSequenceCreation = true
            }

            "pen-path-draft" -> {
                showPenDraft = true
            }

            "ai-understanding" -> {
                showAiUnderstanding = true
            }

            "new-thought" -> {
                addTextNodeAtCenter()
            }

            "import-media" -> {
                startMediaImport()
            }

            "cancel-media-import" -> {
                mediaImportJob?.cancel()
            }

            "fit-content" -> {
                fitContent()
            }

            "zoom-in" -> {
                zoomCanvas(1.2f)
            }

            "zoom-out" -> {
                zoomCanvas(1f / 1.2f)
            }

            "reset-zoom" -> {
                resetCanvasZoom()
            }

            "toggle-area-selection" -> {
                areaSelectionMode = !areaSelectionMode
            }

            "edit-selected" -> {
                startEditingSelectedNode()
            }

            "undo" -> {
                undo()
            }

            "redo" -> {
                redo()
            }

            "group" -> {
                groupSelection()
            }

            "connect-relates" -> {
                connectSelected("relates", RelationDirection.Forward)
            }

            "connect-supports" -> {
                connectSelected("supports", RelationDirection.Forward)
            }

            "connect-conflicts" -> {
                connectSelected("conflicts", RelationDirection.Both)
            }

            "layout-horizontal" -> {
                autoLayoutSelection(DiagramLayoutMode.HorizontalFlow)
            }

            "layout-default" -> {
                autoLayoutSelection(
                    if (defaultNodeLayout == DefaultNodeLayout.Horizontal) DiagramLayoutMode.HorizontalFlow else DiagramLayoutMode.VerticalTree,
                )
            }

            "layout-tree" -> {
                autoLayoutSelection(DiagramLayoutMode.VerticalTree)
            }

            "layout-radial" -> {
                autoLayoutSelection(DiagramLayoutMode.RadialRelationship)
            }

            "layout-grid" -> {
                autoLayoutSelection(DiagramLayoutMode.Grid)
            }

            "distribute-horizontal" -> {
                distributeSelection(DistributionAxis.Horizontal)
            }

            "distribute-vertical" -> {
                distributeSelection(DistributionAxis.Vertical)
            }

            "align-left" -> {
                alignSelection(SelectionAlignment.Left)
            }

            "align-center-horizontal" -> {
                alignSelection(SelectionAlignment.HorizontalCenter)
            }

            "align-right" -> {
                alignSelection(SelectionAlignment.Right)
            }

            "align-top" -> {
                alignSelection(SelectionAlignment.Top)
            }

            "align-center-vertical" -> {
                alignSelection(SelectionAlignment.VerticalCenter)
            }

            "align-bottom" -> {
                alignSelection(SelectionAlignment.Bottom)
            }

            "fit-group" -> {
                (
                    selectedIds
                        .singleOrNull()
                        ?.let(history.workspace::objectById) as? GroupFrame
                )?.let(::fitGroupToContents)
            }

            "ungroup" -> {
                (
                    selectedIds
                        .singleOrNull()
                        ?.let(history.workspace::objectById) as? GroupFrame
                )?.let(::ungroup)
            }

            "delete" -> {
                deleteSelection()
            }

            "layers" -> {
                showLayersPanel = true
                showMembersPanel = false
                showHistoryPanel = false
                showWorkspaceSwitcher = false
                showComponentLibrary = false
                showSchemeLibrary = false
            }

            "history" -> {
                showHistoryPanel = true
                showMembersPanel = false
                showLayersPanel = false
                showWorkspaceSwitcher = false
                showComponentLibrary = false
                showSchemeLibrary = false
            }

            "workspaces" -> {
                showWorkspaceSwitcher = true
                showMembersPanel = false
                showComponentLibrary = false
                showSchemeLibrary = false
                showLayersPanel = false
                showHistoryPanel = false
                workspaceRenameDraft = session?.workspace?.title.orEmpty()
                workspaceDeleteArmed = false
            }

            "members" -> {
                showMembersPanel = true
                showWorkspaceSwitcher = false
                showComponentLibrary = false
                showSchemeLibrary = false
                showLayersPanel = false
                showHistoryPanel = false
                memberRemoveArmed = null
            }

            "library" -> {
                showComponentLibrary = true
                showMembersPanel = false
                showSchemeLibrary = false
                showWorkspaceSwitcher = false
                showLayersPanel = false
                showHistoryPanel = false
            }

            "schemes" -> {
                showSchemeLibrary = true
                showMembersPanel = false
                showComponentLibrary = false
                showWorkspaceSwitcher = false
                showLayersPanel = false
                showHistoryPanel = false
            }

            "save-scheme" -> {
                saveQuickScheme()
            }

            "canvas-background" -> {
                openCanvasBackgroundPicker()
            }

            "toggle-grid" -> {
                displaySettings = displaySettings.copy(showGrid = !displaySettings.showGrid)
            }

            "toggle-snap" -> {
                displaySettings = displaySettings.copy(snapToGrid = !displaySettings.snapToGrid)
            }

            "toggle-transparency" -> {
                onReduceTransparencyChange(!reduceTransparency)
            }

            "toggle-motion" -> {
                onReduceMotionChange(!reduceMotion)
            }

            else -> {
                when {
                    entry.id.startsWith("language:") -> {
                        onLanguagePreferenceChange(LanguagePreference.fromToken(entry.id.removePrefix("language:")))
                    }

                    entry.id.startsWith("new-shape:") -> {
                        NodeShape
                            .fromToken(entry.id.removePrefix("new-shape:"))
                            ?.let(::addTextNodeAtCenter)
                    }

                    entry.id.startsWith("insert-component:") -> {
                        val componentId = entry.id.removePrefix("insert-component:")
                        libraryComponents
                            .firstOrNull { it.entry.id == componentId }
                            ?.entry
                            ?.let { component ->
                                insertLibraryComponent(
                                    component,
                                    Vec2(canvasSize.width / 2f, canvasSize.height / 2f),
                                )
                            }
                    }

                    entry.id.startsWith("connect-target:") -> {
                        val source =
                            selectedIds
                                .singleOrNull()
                                ?.let(history.workspace::objectById)
                                ?.takeIf { it is TextNode || it is MediaNode || it is cg.creamgod.boarderless.domain.model.ExternalMediaNode }
                        val targetId = CanvasObjectId(entry.id.removePrefix("connect-target:"))
                        val target = history.workspace.objectById(targetId)?.takeIf { it is TextNode || it is MediaNode || it is cg.creamgod.boarderless.domain.model.ExternalMediaNode }
                        if (source != null && target != null) {
                            connectNodes(source, target, "relates", RelationDirection.Forward) { relationId ->
                                selectedIds = emptySet()
                                selectedRelationId = relationId
                            }
                        }
                    }

                    entry.id.startsWith("find-relation:") -> {
                        val relationId = RelationId(entry.id.removePrefix("find-relation:"))
                        val relation = history.workspace.relationById(relationId)
                        val source = relation?.sourceObjectId?.let(history.workspace::objectById)
                        val target = relation?.targetObjectId?.let(history.workspace::objectById)
                        if (relation != null && source != null && target != null) {
                            if (canvasSize != IntSize.Zero) {
                                val sourceCenter =
                                    source.transform.position +
                                        Vec2(source.transform.size.width / 2f, source.transform.size.height / 2f)
                                val targetCenter =
                                    target.transform.position +
                                        Vec2(target.transform.size.width / 2f, target.transform.size.height / 2f)
                                val relationCenter = (sourceCenter + targetCenter) / 2f
                                viewport =
                                    viewport.copy(
                                        pan =
                                            Vec2(canvasSize.width / 2f, canvasSize.height / 2f) -
                                                relationCenter * viewport.zoom,
                                    )
                            }
                            selectedIds = emptySet()
                            selectedRelationId = relation.id
                            editingId = null
                            statusMessage =
                                Strings.status.located(
                                    relation.label?.takeIf(String::isNotBlank)
                                        ?: relation.intent?.let(::relationIntentLabel)
                                        ?: Strings.objects.connection(),
                                )
                        }
                    }

                    entry.id.startsWith("find-group:") -> {
                        val groupId = CanvasObjectId(entry.id.removePrefix("find-group:"))
                        val group = history.workspace.objectById(groupId) as? GroupFrame
                        if (group != null) {
                            if (canvasSize != IntSize.Zero) {
                                val worldCenter =
                                    group.transform.position +
                                        Vec2(group.transform.size.width / 2f, group.transform.size.height / 2f)
                                viewport =
                                    viewport.copy(
                                        pan =
                                            Vec2(canvasSize.width / 2f, canvasSize.height / 2f) -
                                                worldCenter * viewport.zoom,
                                    )
                            }
                            selectedIds = setOf(group.id)
                            selectedRelationId = null
                            editingId = null
                            statusMessage =
                                Strings.status.located(
                                    group.title.take(48).ifBlank { Strings.content.untitledGroup() },
                                )
                        }
                    }

                    entry.id.startsWith("find:") -> {
                        val objectId = CanvasObjectId(entry.id.removePrefix("find:"))
                        val node = history.workspace.objectById(objectId) as? TextNode
                        if (node != null && canvasSize != IntSize.Zero) {
                            val worldCenter =
                                node.transform.position +
                                    Vec2(
                                        node.transform.size.width / 2f,
                                        node.transform.size.height / 2f,
                                    )
                            val screenCenter = Vec2(canvasSize.width / 2f, canvasSize.height / 2f)
                            viewport = viewport.copy(pan = screenCenter - worldCenter * viewport.zoom)
                            selectedIds = setOf(node.id)
                            selectedRelationId = null
                            editingId = null
                            statusMessage = Strings.status.located(node.text.take(48))
                        }
                    }
                }
            }
        }
        if (
            entry.id != "new-thought" && entry.id != "edit-selected" &&
            !entry.id.startsWith("new-shape:")
        ) {
            focusManager.clearFocus()
            canvasFocusRequester.requestFocus()
        }
    }

    fun toggleCommandPalette() {
        showCommandPalette = !showCommandPalette
        commandPaletteQuery = ""
        if (showCommandPalette) {
            showSchemeLibrary = false
            showComponentLibrary = false
            showWorkspaceSwitcher = false
            showMembersPanel = false
            showLayersPanel = false
            showHistoryPanel = false
            showCompactMenu = false
        }
    }

    fun openPreferences() {
        showPreferences = true
        showCommandPalette = false
        showCompactMenu = false
        commandPaletteQuery = ""
        showSchemeLibrary = false
        showComponentLibrary = false
        showWorkspaceSwitcher = false
        showMembersPanel = false
        showLayersPanel = false
        showHistoryPanel = false
    }

    fun selectAllObjects() {
        selectedIds = topLevelSelectionIds(history.workspace.objects.values)
        selectedRelationId = null
    }

    fun openCanvasSearch() {
        if (!showCommandPalette) toggleCommandPalette()
    }

    if (menuBridge != null) {
        val textEditing =
            draftReviewVisible || brushMode || editingId != null || inspectorTextEditing || workspaceFormEditing ||
                (showComponentLibrary && (componentLibraryFocused || giphyTextEditing))
        val hasSelection = selectedIds.isNotEmpty()
        val paletteById = commandPaletteEntries.associateBy(PaletteEntry::id)
        val menuCommands =
            buildMap {
                commandPaletteEntries.forEach { put(it.id, it.enabled && !textEditing) }
                put(WorkspaceMenuCommands.Search, !textEditing)
                put(WorkspaceMenuCommands.CommandPalette, !textEditing)
                put(WorkspaceMenuCommands.Preferences, true)
                put(WorkspaceMenuCommands.Cut, hasSelection && !inputBlocked && !textEditing)
                put(WorkspaceMenuCommands.Copy, hasSelection && !textEditing)
                put(WorkspaceMenuCommands.Paste, !inputBlocked && !textEditing)
                put(WorkspaceMenuCommands.Duplicate, hasSelection && !inputBlocked && !textEditing)
                put(WorkspaceMenuCommands.SelectAll, !textEditing)
            }
        SideEffect {
            menuBridge.commands = menuCommands
            menuBridge.handler = { id ->
                if (menuCommands[id] == true) {
                    when (id) {
                        WorkspaceMenuCommands.Search -> openCanvasSearch()
                        WorkspaceMenuCommands.CommandPalette -> toggleCommandPalette()
                        WorkspaceMenuCommands.Preferences -> openPreferences()
                        WorkspaceMenuCommands.Cut -> cutSelection()
                        WorkspaceMenuCommands.Copy -> copySelection()
                        WorkspaceMenuCommands.Paste -> pasteFromClipboard()
                        WorkspaceMenuCommands.Duplicate -> duplicateSelection()
                        WorkspaceMenuCommands.SelectAll -> selectAllObjects()
                        else -> paletteById[id]?.let(::invokePaletteEntry)
                    }
                }
            }
        }
        DisposableEffect(menuBridge) {
            onDispose {
                menuBridge.commands = emptyMap()
                menuBridge.handler = null
            }
        }
    }

    LaunchedEffect(Unit) {
        canvasFocusRequester.requestFocus()
    }

    fun commitCanvasMarquee(start: Vec2, end: Vec2, additive: Boolean) {
        marquee = null
        val worldStart = viewport.screenToWorld(start)
        val worldEnd = viewport.screenToWorld(end)
        val hits =
            history.workspace.objects.values
                .filterIsInstance<TextNode>()
                .filterNot { it.id in sequenceInternalIds }
                .filter { node ->
                    marqueeIntersectsTransform(node.transform, worldStart, worldEnd)
                }.mapTo(mutableSetOf()) { it.id }
        selectedIds = applyMarqueeSelection(selectedIds, hits, additive)
        selectedRelationId = null
        editingId = null
        canvasFocusRequester.requestFocus()
    }

    val glassHazeState = remember { HazeState() }
    // The canvas surface body is split into separately captured layers: one lambda capturing
    // every piece of workspace state (230+ values) produced DEX that ART rejected with a VerifyError.
        val compactInspectorAvailable =
            compactLayout && !brushMode && editingId == null &&
                (selectedRelationId != null || selectedIds.isNotEmpty())
        val compactModalVisible =
            compactLayout && !showCommandPalette && (
                showCompactMenu || showWorkspaceSwitcher || showComponentLibrary || showSchemeLibrary ||
                    showLayersPanel || showHistoryPanel || showMembersPanel || showPreferences
            )

    // Canvas content: the only blur source for the glass panels.
    val workspaceCanvasLayer: @Composable BoxScope.() -> Unit = {
        Box(
            Modifier.fillMaxSize()
                // The blur source: background and canvas content only, never the glass panels (siblings below).
                .background(canvasBackgroundColor(canvasBackgroundPreview ?: canvasBackgroundToken, colors))
                .hazeSource(glassHazeState)
                .presenceCursorObserver(
                enabled =
                    sharePresence && presencePublisherReady && visiblePresence.connected &&
                        presenceActivity.available && !draftReviewVisible && !workspaceSwitchInProgress,
                ownerId = presencePublicationOwnerId,
                onSample = { presenceScreenCursor = it },
            ),
        ) {
            GridCanvas(
                viewport = viewport,
                density = density,
                scrollZoomSensitivity = scrollZoomSensitivity,
                canvasPanSensitivity = canvasPanSensitivity,
                showGrid = displaySettings.showGrid,
                gridColor =
                    customNodeColor(canvasGridStyle.colorToken)?.let { Color(it.r, it.g, it.b) }
                        ?: canvasGridColor(canvasBackgroundPreview ?: canvasBackgroundToken, colors),
                gridPattern = canvasGridStyle.pattern,
                marquee = marquee,
                areaSelectionMode = areaSelectionMode,
                onViewportChange = { viewport = it },
                onTap = { screenPosition ->
                    val relationHit =
                        findRelationAt(
                            screenPosition = screenPosition,
                            relations = renderingRelations,
                            nodes =
                                history.workspace.objects.values
                                    .connectableNodes()
                                    .associateBy { it.id },
                            viewport = viewport,
                            dragPreviews = dragPreviews,
                            transformPreviews = transformPreviews,
                            tolerance = 14f * density,
                        )
                    if (compactLayout && multiSelectionMode) {
                        selectedRelationId = null
                    } else {
                        selectedRelationId = relationHit?.id
                        selectedIds = emptySet()
                    }
                    editingId = null
                    focusManager.clearFocus()
                    canvasFocusRequester.requestFocus()
                },
                onDoubleTap = { addTextNode(it) },
                onMarqueeChange = { start, end -> marquee = Marquee(start, end) },
                onMarqueeCancel = { marquee = null },
                onMarqueeCommit = ::commitCanvasMarquee,
                lineDragEnabled = repository.supportsRelationGeometry && !relationMutationBarrier && !brushMode &&
                    !sequenceMembership.blocksMutation(emptySet(), selectedRelationId) &&
                    !areaSelectionMode && !multiSelectionMode && editingId == null && pendingNewNode == null &&
                    dragPreviews.isEmpty() && transformPreviews.isEmpty() &&
                    !(repository.awaitsDraftPublication && (syncInProgress || !submissionQueue.isEmpty)),
                onLineBegin = line@{ point ->
                    if (relationGeometryDrag != null) return@line null
                    val opened = session ?: return@line null
                    val relation = selectedRelationId?.let(history.workspace::relationById) ?: return@line null
                    if (relation.sourceObjectId == relation.targetObjectId) return@line null
                    val hit = findRelationAt(point, listOf(relation), history.workspace.objects, viewport,
                        tolerance = 14f * density) ?: return@line null
                    if (hit.id != relation.id) return@line null
                    val route = relationWorldRoute(relation, history.workspace.objects) ?: return@line null
                    val projected = relationSegmentProjection(route, viewport.screenToWorld(point)) ?: return@line null
                    val gesture = runCatching { RelationGeometryGesture.begin(opened, history.workspace, relation, viewport,
                        RelationGeometryHandle.InsertWaypoint(projected.first, projected.second)) }.getOrNull() ?: return@line null
                    relationGeometryDrag = gesture
                    gesture.operationId
                },
                onLineMove = { token, delta ->
                    relationGeometryDrag?.takeIf { it.operationId == token }?.let { gesture ->
                        relationGeometryDrag = if (gesture.matches(session, history.workspace, viewport))
                            runCatching { gesture.move(delta) }.getOrNull() else null
                    }
                },
                onLineEnd = { token ->
                    val gesture = relationGeometryDrag?.takeIf { it.operationId == token }
                    val operation = if (gesture != null && !relationMutationBarrier)
                        runCatching { gesture.operation(session, history.workspace, viewport) }.getOrNull() else null
                    if (relationGeometryDrag?.operationId == token) relationGeometryDrag = null
                    if (operation != null) dispatchOperation(operation)
                },
                onLineCancel = { token -> if (relationGeometryDrag?.operationId == token) relationGeometryDrag = null },
            )

            if (session != null && history.workspace.objects.isEmpty() && pendingNewNode == null && !connectionFailed) {
                GlassSurface(modifier = Modifier.align(Alignment.Center)) {
                    Column(
                        modifier =
                            Modifier
                                .width(emptyCanvasCardWidthDp(canvasSize.width, density, compactLayout).dp)
                                .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BasicText(
                            text = Strings.emptyCanvas.startWithThought(),
                            style =
                                TextStyle(
                                    color = colors.contentText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                        )
                        BasicText(
                            text =
                                if (compactLayout) {
                                    Strings.emptyCanvas.doubleTapCanvasOrChooseComponent()
                                } else {
                                    Strings.emptyCanvas.doubleClickCanvasPressN()
                                },
                            modifier = Modifier.fillMaxWidth(),
                            style =
                                TextStyle(
                                    color = colors.contentMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                ),
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            ShellButton(
                                label = Strings.emptyCanvas.firstThought(),
                                icon = ShellIcon.Add,
                                accent = true,
                                enabled = !inputBlocked,
                                onClick = ::addTextNodeAtCenter,
                            )
                            ShellButton(
                                label = Strings.emptyCanvas.openLibrary(),
                                icon = ShellIcon.Library,
                                onClick = {
                                    showComponentLibrary = true
                                    showMembersPanel = false
                                    showSchemeLibrary = false
                                    showLayersPanel = false
                                    showHistoryPanel = false
                                },
                            )
                        }
                    }
                }
            }

            val groupDropPreviewId =
                selectedIds
                    .mapNotNull { id -> history.workspace.objectById(id) as? TextNode }
                    .takeIf { selectedNodes ->
                        selectedNodes.isNotEmpty() &&
                            selectedNodes.size == selectedIds.size &&
                            selectedNodes.all { dragPreviews.containsKey(it.id) }
                    }?.let { draggedNodes ->
                        groupDropTargetId(
                            groups =
                                history.workspace.objects.values
                                    .filterIsInstance<GroupFrame>(),
                            movingTransforms =
                                draggedNodes.map { draggedNode ->
                                    draggedNode.transform.copy(
                                        position = draggedNode.transform.position + dragPreviews.getValue(draggedNode.id),
                                    )
                                },
                        )
                    }

            sequenceMembership
                .visibleGroups(history.workspace)
                .sortedBy { it.zIndex }
                .forEach { group ->
                    GroupFrameCard(
                        group = group,
                        titleVisible = group.id !in history.workspace.sequenceDiagrams,
                        viewport = viewport,
                        previewDelta = dragPreviews[group.id] ?: Vec2.Zero,
                        selected = group.id in selectedIds,
                        dropTarget = group.id == groupDropPreviewId,
                        reduceMotion = reduceMotion,
                        interactionEnabled = !canvasInteractionBlocked,
                        mutationEnabled = !inputBlocked,
                        selectionOnly = compactLayout && multiSelectionMode,
                        onAccessibilitySelect = {
                            selectedIds =
                                hierarchyAwareSelectionAfterObjectTap(
                                    selectedIds = selectedIds,
                                    objectId = group.id,
                                    additive = compactLayout && multiSelectionMode,
                                    objectsById = history.workspace.objects,
                                )
                            selectedRelationId = null
                            editingId = null
                            canvasFocusRequester.requestFocus()
                        },
                        onKeyboardFocus = {
                            if (!(compactLayout && multiSelectionMode)) selectedIds = setOf(group.id)
                            selectedRelationId = null
                            editingId = null
                        },
                        onSelect = { localPosition, additive ->
                            val groupScreenPosition = viewport.worldToScreen(group.transform.position)
                            val relationHit =
                                findRelationAt(
                                    screenPosition = groupScreenPosition + localPosition,
                                    relations = renderingRelations,
                                    nodes =
                                        history.workspace.objects.values
                                            .connectableNodes()
                                            .associateBy { it.id },
                                    viewport = viewport,
                                    dragPreviews = dragPreviews,
                                    transformPreviews = transformPreviews,
                                    tolerance = 14f * density,
                                )
                            if (relationHit != null && !(compactLayout && multiSelectionMode)) {
                                selectedIds = emptySet()
                                selectedRelationId = relationHit.id
                            } else {
                                selectedIds =
                                    hierarchyAwareSelectionAfterObjectTap(
                                        selectedIds = selectedIds,
                                        objectId = group.id,
                                        additive = additive || (compactLayout && multiSelectionMode),
                                        objectsById = history.workspace.objects,
                                    )
                                selectedRelationId = null
                            }
                            editingId = null
                            canvasFocusRequester.requestFocus()
                        },
                        onDragPreview = { delta ->
                            val movementRoots = if (group.id in selectedIds) selectedIds else setOf(group.id)
                            val movingIds =
                                movableSelectionObjectIds(history.workspace, movementRoots)
                                    .takeIf { group.id in it }
                                    .orEmpty()
                            dragPreviews = movingIds.associateWith { delta }
                        },
                        onDragCancel = { dragPreviews = emptyMap() },
                        onDragCommit = { delta ->
                            val movementRoots = if (group.id in selectedIds) selectedIds else setOf(group.id)
                            val movingIds =
                                movableSelectionObjectIds(history.workspace, movementRoots)
                                    .takeIf { group.id in it }
                                    .orEmpty()
                            dragPreviews = emptyMap()
                            if (movingIds.isEmpty()) {
                                statusMessage = Strings.status.unlockGroupAndAllOf()
                            } else if (delta != Vec2.Zero) {
                                val changes =
                                    movingIds.mapNotNull { id ->
                                        history.workspace.objectById(id)?.let { movingObject ->
                                            TransformChange(
                                                objectId = id,
                                                expectedVersion = movingObject.version,
                                                before = movingObject.transform,
                                                after =
                                                    movingObject.transform.copy(
                                                        position = movingObject.transform.position + delta,
                                                    ),
                                            )
                                        }
                                    }
                                dispatchOperation(TransformObjectsOperation("move-group-${group.id.value}", changes))
                            }
                        },
                    )
                }

            RelationCanvas(
                relations = renderingRelations,
                nodes =
                    history.workspace.objects.values
                        .connectableNodes()
                        .associateBy { it.id },
                viewport = viewport,
                density = density,
                dragPreviews = dragPreviews,
                transformPreviews = transformPreviews,
                selectedRelationId = selectedRelationId,
            )

            connectionDragPreview?.let { preview ->
                ConnectionDragPreviewCanvas(preview = preview, density = density)
            }

            RelationLabels(
                renderingRelations,
                history.workspace.objects.values
                    .connectableNodes()
                    .associateBy { it.id },
                viewport,
                density,
                dragPreviews,
                transformPreviews,
                selectedRelationId,
                onLabelTarget = { selectedRelationLabelTarget = it },
                enabled = !canvasInteractionBlocked && !brushMode && !areaSelectionMode,
                onSelect = { id ->
                    selectedIds = emptySet(); selectedRelationId = id; editingId = null
                    focusManager.clearFocus(); canvasFocusRequester.requestFocus()
                },
            )

            WorkspaceSequenceScenes(history.workspace, viewport, dragPreviews, transformPreviews)
            (sequenceMembership.visibleNodes(history.workspace) + listOfNotNull(pendingNewNode))
                .sortedBy { it.zIndex }
                .forEach { node ->
                    val previewToken = colorPreviewToken?.takeIf { colorPickerTargets?.contains(node.id) == true }
                    TextNodeCard(
                        node = if (previewToken != null) node.copy(colorToken = previewToken) else node,
                        viewport = viewport,
                        previewDelta = dragPreviews[node.id] ?: Vec2.Zero,
                        previewTransform = transformPreviews[node.id],
                        selected = node.id in selectedIds,
                        reduceMotion = reduceMotion,
                        editing = editingId == node.id,
                        interactionEnabled = !canvasInteractionBlocked,
                        mutationEnabled = !inputBlocked,
                        tapSelectedToEdit = !compactLayout,
                        selectionOnly = compactLayout && multiSelectionMode,
                        onKeyboardFocus = {
                            selectedRelationId = null
                            if (!(compactLayout && multiSelectionMode)) selectedIds = setOf(node.id)
                            if (editingId != node.id) editingId = null
                        },
                        onSelect = { additive ->
                            selectedRelationId = null
                            selectedIds =
                                hierarchyAwareSelectionAfterObjectTap(
                                    selectedIds = selectedIds,
                                    objectId = node.id,
                                    additive = additive || (compactLayout && multiSelectionMode),
                                    objectsById = history.workspace.objects,
                                )
                            if (editingId != node.id) editingId = null
                        },
                        onStartEditing = {
                            selectedRelationId = null
                            selectedIds = setOf(node.id)
                            editingId = node.id
                        },
                        onDragPreview = preview@{ delta, bypassSnapping ->
                            val selectedMovingIds =
                                if (node.id in selectedIds) {
                                    selectedIds
                                } else {
                                    setOf(node.id).also {
                                        selectedIds = it
                                        editingId = null
                                    }
                                }
                            val movingIds = movableSelectionObjectIds(history.workspace, selectedMovingIds)
                            if (movingIds.isEmpty()) {
                                dragPreviews = emptyMap()
                                alignmentGuides = AlignmentGuides()
                                return@preview
                            }
                            val snapResult =
                                when {
                                    bypassSnapping -> {
                                        AlignmentSnapResult(delta)
                                    }

                                    displaySettings.snapToGrid -> {
                                        AlignmentSnapResult(
                                            gridSnappedSelectionDelta(
                                                anchorPosition = node.transform.position,
                                                rawDelta = delta,
                                                gridSize = GridSize * density,
                                            ),
                                        )
                                    }

                                    else -> {
                                        calculateAlignmentSnap(
                                            movingTransform = node.transform,
                                            otherTransforms =
                                                history.workspace.objects.values
                                                    .filterIsInstance<TextNode>()
                                                    .filter { it.id !in movingIds }
                                                    .map { it.transform },
                                            rawDelta = delta,
                                            threshold = 8f * density / viewport.zoom,
                                        )
                                    }
                                }
                            dragPreviews = movingIds.associateWith { snapResult.delta }
                            alignmentGuides =
                                AlignmentGuides(
                                    verticalWorldX = snapResult.verticalWorldX,
                                    horizontalWorldY = snapResult.horizontalWorldY,
                                )
                        },
                        onDragCancel = {
                            dragPreviews = emptyMap()
                            alignmentGuides = AlignmentGuides()
                        },
                        onDragCommit = commit@{ delta, bypassSnapping ->
                            val movingIds =
                                movableSelectionObjectIds(
                                    history.workspace,
                                    if (node.id in selectedIds) selectedIds else setOf(node.id),
                                )
                            val committedDelta = dragPreviews[node.id] ?: delta
                            dragPreviews = emptyMap()
                            alignmentGuides = AlignmentGuides()
                            if (movingIds.isEmpty()) {
                                statusMessage = Strings.status.unlockGroupAndAllOf()
                            } else {
                                val appliedDelta =
                                    if (displaySettings.snapToGrid && !bypassSnapping) {
                                        gridSnappedSelectionDelta(
                                            anchorPosition = node.transform.position,
                                            rawDelta = committedDelta,
                                            gridSize = GridSize * density,
                                        )
                                    } else {
                                        committedDelta
                                    }
                                if (appliedDelta == Vec2.Zero) return@commit
                                val changes =
                                    movingIds.mapNotNull { id ->
                                        history.workspace.objectById(id)?.let { movingObject ->
                                            val before = movingObject.transform
                                            TransformChange(
                                                objectId = id,
                                                expectedVersion = movingObject.version,
                                                before = before,
                                                after = before.copy(position = before.position + appliedDelta),
                                            )
                                        }
                                    }
                                val transformOperation =
                                    TransformObjectsOperation(
                                        operationId = "move-${node.id.value}-${history.workspace.version}",
                                        changes = changes,
                                    )
                                val reparentNodes =
                                    selectedIds
                                        .mapNotNull { id -> history.workspace.objectById(id) as? TextNode }
                                        .takeIf { selectedNodes ->
                                            selectedNodes.isNotEmpty() &&
                                                selectedNodes.size == selectedIds.size &&
                                                movingIds == selectedIds
                                        }
                                val nextParentId =
                                    reparentNodes?.let { selectedNodes ->
                                        groupDropTargetId(
                                            groups =
                                                history.workspace.objects.values
                                                    .filterIsInstance<GroupFrame>(),
                                            movingTransforms =
                                                selectedNodes.map { selectedNode ->
                                                    selectedNode.transform.copy(
                                                        position = selectedNode.transform.position + appliedDelta,
                                                    )
                                                },
                                        )
                                    }
                                val parentChanges =
                                    reparentNodes.orEmpty().mapNotNull { selectedNode ->
                                        if (selectedNode.parentId == nextParentId) {
                                            null
                                        } else {
                                            ParentChange(
                                                objectId = selectedNode.id,
                                                expectedVersion = selectedNode.version + 1,
                                                before = selectedNode.parentId,
                                                after = nextParentId,
                                            )
                                        }
                                    }
                                if (parentChanges.isNotEmpty()) {
                                    dispatchOperation(
                                        TransactionOperation(
                                            operationId = "move-reparent-${node.id.value}-${history.workspace.version}",
                                            operations =
                                                listOf(
                                                    transformOperation,
                                                    ReparentObjectsOperation(
                                                        operationId = "reparent-after-move-${node.id.value}",
                                                        changes = parentChanges,
                                                    ),
                                                ),
                                        ),
                                    )
                                } else {
                                    dispatchOperation(transformOperation)
                                }
                            }
                        },
                        onTextCommit = { text ->
                            if (pendingNewNode?.id == node.id) {
                                val committedNode = commitNewNodeDraft(node, text)
                                if (committedNode == null) {
                                    pendingNewNode = null
                                    editingId = null
                                    selectedIds = emptySet()
                                    statusMessage =
                                        if (submissionQueue.isEmpty) {
                                            Strings.status.draftDiscardedAllChangesSaved()
                                        } else {
                                            Strings.status.draftDiscardedSavingChanges(submissionQueue.size)
                                        }
                                } else {
                                    pendingNewNode = committedNode
                                    dispatchOperation(CreateObjectsOperation("create-${node.id.value}", listOf(committedNode)),
                                        onSaved = {
                                            pendingNewNode = null
                                            editingId = null
                                            selectedIds = setOf(node.id)
                                        },
                                        onFailed = { editingId = node.id })
                                }
                            } else if (text != node.text) {
                                dispatchOperation(
                                    EditTextOperation(
                                        operationId = "edit-${node.id.value}-${history.workspace.version}",
                                        changes = listOf(TextChange(node.id, node.version, node.text,
                                            text.ifBlank { Strings.content.untitledThought() })),
                                    ),
                                    onSaved = { editingId = null },
                                    onFailed = { editingId = node.id },
                                )
                            } else {
                                editingId = null
                            }
                            canvasFocusRequester.requestFocus()
                        },
                    )
                }

            val externalNodes = history.workspace.objects.values.filterIsInstance<cg.creamgod.boarderless.domain.model.ExternalMediaNode>()
            val giphyReferences = remember(session?.userId, session?.clientId, session?.workspace?.id, externalGiphyKey, presenceActivity.epoch) { GiphyVisibleReferences() }
            val giphyClient = remember(giphyReferences) { GiphyClient(externalGiphyKey) }
            SideEffect { giphyRetryAction = { giphyReferences.retry(it) } }
            DisposableEffect(giphyClient) { onDispose { giphyClient.close() } }
            val giphyOwner = session
            val giphyKey = externalGiphyKey
            val giphyEpoch = presenceActivity.epoch
            fun giphyScopeCurrent(): Boolean = giphyOwner != null &&
                session?.userId == giphyOwner.userId && session?.clientId == giphyOwner.clientId &&
                session?.workspace?.id == giphyOwner.workspace.id && history.workspace.id == giphyOwner.workspace.id && externalGiphyKey == giphyKey &&
                !connectionFailed && !workspaceSwitchInProgress && mediaActivityAllowsPublication(presenceActivityFlow.value, giphyEpoch)
            val visibleReferences = visibleGiphyReferences(externalNodes, viewport, canvasSize, transformPreviews,
                presenceActivity.copy(available = giphyScopeCurrent()), dragPreviews)
            key(giphyReferences) {
                val resolutions by giphyReferences.entries.collectAsState()
                val retryRevision by giphyReferences.retryRevision.collectAsState()
                LaunchedEffect(giphyReferences, visibleReferences, retryRevision) {
                    giphyReferences.replaceVisible(visibleReferences)
                    if (externalGiphyKey.isNotBlank() && giphyScopeCurrent()) {
                        delay(150) // Coalesce viewport motion; a changed set cancels this wave.
                        giphyReferences.resolvePendingWhenActive(::giphyScopeCurrent, giphyClient::resolveReferences)
                    }
                }
                externalNodes.forEach { node -> key(giphyReferences, node.id) {
                    ExternalMediaNodeCard(node, viewport, canvasSize, dragPreviews[node.id] ?: Vec2.Zero, transformPreviews[node.id], externalGiphyKey.isNotBlank(),
                        resolutions[node.reference] ?: GiphyReferenceResolution.Pending,
                        mediaImportRuntime, reduceMotion, node.id in selectedIds, !canvasInteractionBlocked, !inputBlocked,
                        canPublish = { giphyScopeCurrent() &&
                            (history.workspace.objects[node.id] as? cg.creamgod.boarderless.domain.model.ExternalMediaNode)?.reference == node.reference &&
                            giphyReferences.entries.value[node.reference] == resolutions[node.reference] },
                        onSelect = { selectedRelationId = null; editingId = null; selectedIds = setOf(node.id) },
                        onDragPreview = { delta ->
                            val movingIds = movableSelectionObjectIds(history.workspace, setOf(node.id))
                            dragPreviews = movingIds.associateWith { delta }
                        },
                        onDragCancel = { dragPreviews = emptyMap() },
                        onDragCommit = commit@{ delta ->
                            val committedDelta = dragPreviews[node.id] ?: delta
                            dragPreviews = emptyMap()
                            val current = history.workspace.objectById(node.id) ?: return@commit
                            if (inputBlocked || current.locked || current.version != node.version || committedDelta == Vec2.Zero) return@commit
                            dispatchOperation(TransformObjectsOperation("move-giphy-${node.id.value}-${history.workspace.version}",
                                listOf(TransformChange(node.id, current.version, current.transform, current.transform.copy(position = current.transform.position + committedDelta)))))
                        })
                } }
            }

            history.workspace.objects.values
                .filterIsInstance<MediaNode>()
                .sortedBy { it.zIndex }
                .forEach { node ->
                    MediaNodeCard(
                        node = node,
                        asset = workspaceAssets[node.assetId],
                        session = session,
                        mediaRuntime = mediaImportRuntime,
                        reduceMotion = reduceMotion,
                        canvasSize = canvasSize,
                        viewport = viewport,
                        previewDelta = dragPreviews[node.id] ?: Vec2.Zero,
                        previewTransform = transformPreviews[node.id],
                        selected = node.id in selectedIds,
                        interactionEnabled = !canvasInteractionBlocked,
                        mutationEnabled = !inputBlocked,
                        selectionOnly = compactLayout && multiSelectionMode,
                        onSelect = { additive ->
                            selectedRelationId = null
                            editingId = null
                            selectedIds =
                                hierarchyAwareSelectionAfterObjectTap(
                                    selectedIds = selectedIds,
                                    objectId = node.id,
                                    additive = additive || (compactLayout && multiSelectionMode),
                                    objectsById = history.workspace.objects,
                                )
                        },
                        onDragPreview = { delta ->
                            val roots =
                                if (node.id in selectedIds) {
                                    selectedIds
                                } else {
                                    setOf(node.id).also {
                                        selectedIds = it
                                        editingId = null
                                    }
                                }
                            val movingIds = movableSelectionObjectIds(history.workspace, roots)
                            dragPreviews = movingIds.associateWith { delta }
                        },
                        onDragCancel = { dragPreviews = emptyMap() },
                        onDragCommit = commit@{ delta ->
                            val movingIds =
                                movableSelectionObjectIds(
                                    history.workspace,
                                    if (node.id in selectedIds) selectedIds else setOf(node.id),
                                )
                            val committedDelta = dragPreviews[node.id] ?: delta
                            dragPreviews = emptyMap()
                            if (movingIds.isEmpty() || committedDelta == Vec2.Zero) return@commit
                            val changes =
                                movingIds.mapNotNull { id ->
                                    history.workspace.objectById(id)?.let { movingObject ->
                                        TransformChange(
                                            objectId = id,
                                            expectedVersion = movingObject.version,
                                            before = movingObject.transform,
                                            after =
                                                movingObject.transform.copy(
                                                    position = movingObject.transform.position + committedDelta,
                                                ),
                                        )
                                    }
                                }
                            dispatchOperation(
                                TransformObjectsOperation(
                                    operationId = "move-media-${node.id.value}-${history.workspace.version}",
                                    changes = changes,
                                ),
                            )
                        },
                    )
                }

            AlignmentGuideCanvas(alignmentGuides, viewport, density)

            if (editingId == null && !inputBlocked) {
                selectedIds
                    .singleOrNull()
                    ?.let(history.workspace::objectById)
                    ?.let { it as? TextNode }
                    ?.takeUnless { it.locked || (compactLayout && multiSelectionMode) }
                    ?.let { node ->
                        NodeTransformHandles(
                            node = node,
                            objectLabel = node.text,
                            previewTransform = transformPreviews[node.id] ?: node.transform,
                            viewport = viewport,
                            largeTouchTargets = compactLayout,
                            onPreview = { transformPreviews = mapOf(node.id to it) },
                            onCancel = { transformPreviews = emptyMap() },
                            onResizeCommit = { after ->
                                transformPreviews = emptyMap()
                                if (after != node.transform) {
                                    dispatchOperation(
                                        TransformObjectsOperation(
                                            operationId = "resize-handle-${node.id.value}-${history.workspace.version}",
                                            changes =
                                                listOf(
                                                    TransformChange(node.id, node.version, node.transform, after),
                                                ),
                                        ),
                                    )
                                }
                            },
                            onRotateCommit = { after ->
                                transformPreviews = emptyMap()
                                if (after != node.transform) {
                                    dispatchOperation(
                                        TransformObjectsOperation(
                                            operationId = "rotate-handle-${node.id.value}-${history.workspace.version}",
                                            changes =
                                                listOf(
                                                    TransformChange(node.id, node.version, node.transform, after),
                                                ),
                                        ),
                                    )
                                }
                            },
                            onConnectionPreview = { start, end ->
                                val sourceId = node.id
                                val targetId =
                                    connectorDropTargetId(
                                        nodes =
                                            history.workspace.objects.values
                                                .connectableNodes(),
                                        sourceId = sourceId,
                                        worldPoint = viewport.screenToWorld(end),
                                    )
                                connectionDragPreview =
                                    ConnectionDragPreview(
                                        sourceId = sourceId,
                                        startScreen = start,
                                        endScreen = end,
                                        targetId = targetId,
                                    )
                            },
                            onConnectionCancel = { connectionDragPreview = null },
                            onConnectionOpenPicker = {
                                showCommandPalette = true
                                commandPaletteQuery = Strings.palette.connectionSearchQuery()
                                showSchemeLibrary = false
                                showComponentLibrary = false
                                showWorkspaceSwitcher = false
                                showMembersPanel = false
                                showLayersPanel = false
                                showHistoryPanel = false
                                showCompactMenu = false
                            },
                            onConnectionCommit = { end ->
                                val targetId =
                                    connectorDropTargetId(
                                        nodes =
                                            history.workspace.objects.values
                                                .connectableNodes(),
                                        sourceId = node.id,
                                        worldPoint = viewport.screenToWorld(end),
                                    )
                                connectionDragPreview = null
                                val target = targetId?.let(history.workspace::objectById)
                                if (target == null) {
                                    statusMessage = Strings.status.dropConnectorOnAnotherThought()
                                } else {
                                    connectNodes(node, target, "relates", RelationDirection.Forward) { relationId ->
                                        selectedIds = emptySet()
                                        selectedRelationId = relationId
                                    }
                                }
                            },
                        )
                    }
                WorkspacePresenceOverlay(visiblePresence.peers, viewport, history.workspace)
                selectedIds
                    .singleOrNull()
                    ?.let(history.workspace::objectById)
                    ?.takeIf { it is MediaNode || it is cg.creamgod.boarderless.domain.model.ExternalMediaNode }
                    ?.takeUnless { it.locked || (compactLayout && multiSelectionMode) }
                    ?.let { node ->
                        NodeTransformHandles(
                            node = node,
                            objectLabel = node.connectionTitle,
                            connectionEnabled = true,
                            previewTransform = (transformPreviews[node.id] ?: node.transform).let { transform ->
                                transform.copy(position = transform.position + (dragPreviews[node.id] ?: Vec2.Zero))
                            },
                            viewport = viewport,
                            largeTouchTargets = compactLayout,
                            onPreview = { transformPreviews = mapOf(node.id to it) },
                            onCancel = { transformPreviews = emptyMap() },
                            onResizeCommit = { after ->
                                transformPreviews = emptyMap()
                                if (after != node.transform) {
                                    dispatchOperation(
                                        TransformObjectsOperation(
                                            operationId = "resize-media-${node.id.value}-${history.workspace.version}",
                                            changes =
                                                listOf(
                                                    TransformChange(node.id, node.version, node.transform, after),
                                                ),
                                        ),
                                    )
                                }
                            },
                            onRotateCommit = { after ->
                                transformPreviews = emptyMap()
                                if (after != node.transform) {
                                    dispatchOperation(
                                        TransformObjectsOperation(
                                            operationId = "rotate-media-${node.id.value}-${history.workspace.version}",
                                            changes =
                                                listOf(
                                                    TransformChange(node.id, node.version, node.transform, after),
                                                ),
                                        ),
                                    )
                                }
                            },
                            onConnectionPreview = { start, end ->
                                connectionDragPreview =
                                    ConnectionDragPreview(
                                        sourceId = node.id,
                                        startScreen = start,
                                        endScreen = end,
                                        targetId =
                                            connectorDropTargetId(
                                                history.workspace.objects.values,
                                                node.id,
                                                viewport.screenToWorld(end),
                                            ),
                                    )
                            },
                            onConnectionCancel = { connectionDragPreview = null },
                            onConnectionOpenPicker = {
                                showCommandPalette = true
                                commandPaletteQuery = Strings.palette.connectionSearchQuery()
                            },
                            onConnectionCommit = { end ->
                                val targetId = connectorDropTargetId(history.workspace.objects.values, node.id, viewport.screenToWorld(end))
                                connectionDragPreview = null
                                val target = targetId?.let(history.workspace::objectById)
                                if (target == null) {
                                    statusMessage = Strings.status.dropConnectorOnAnotherThought()
                                } else {
                                    connectNodes(node, target, "relates", RelationDirection.Forward) { relationId ->
                                        selectedIds = emptySet()
                                        selectedRelationId = relationId
                                    }
                                }
                            },
                        )
                    }
            }

            if (repository.supportsRelationGeometry) {
                selectedRelationId?.let(history.workspace::relationById)?.let { relation ->
                    val rendered = renderingRelations.single { it.id == relation.id }
                    RelationGeometryDragHandles(
                        relation,
                        rendered,
                        history.workspace,
                        viewport,
                        density,
                        selectedRelationLabelTarget,
                        enabled =
                            relationEndpointsUnlocked(history.workspace, relation.sourceObjectId, relation.targetObjectId) &&
                                !relationMutationBarrier && !brushMode && !areaSelectionMode && !multiSelectionMode &&
                                !sequenceMembership.blocksMutation(emptySet(), selectedRelationId) &&
                                !(repository.awaitsDraftPublication && (syncInProgress || !submissionQueue.isEmpty)) &&
                                editingId == null && pendingNewNode == null && dragPreviews.isEmpty() &&
                                transformPreviews.isEmpty(),
                        onBegin = { handle, token ->
                            val opened = session?.takeIf { relationGeometryDrag == null }
                            val gesture =
                                opened?.let {
                                    runCatching {
                                        RelationGeometryGesture.begin(
                                            it,
                                            history.workspace,
                                            relation,
                                            viewport,
                                            handle,
                                            token,
                                        )
                                    }.getOrNull()
                                }
                            if (gesture != null) relationGeometryDrag = gesture
                            gesture != null
                        },
                        onMove = { token, delta ->
                            val gesture = relationGeometryDrag?.takeIf { it.operationId == token }
                            if (gesture != null) {
                                relationGeometryDrag =
                                    if (gesture.matches(
                                            session,
                                            history.workspace,
                                            viewport,
                                        )
                                    ) {
                                        runCatching { gesture.move(delta) }.getOrNull()
                                    } else {
                                        null
                                    }
                            }
                        },
                        onEnd = { token ->
                            val gesture = relationGeometryDrag?.takeIf { it.operationId == token }
                            val operation =
                                if (gesture != null &&
                                    !relationMutationBarrier
                                ) {
                                    runCatching { gesture.operation(session, history.workspace, viewport) }.getOrNull()
                                } else {
                                    null
                                }
                            if (relationGeometryDrag?.operationId == token) relationGeometryDrag = null
                            if (operation != null) dispatchOperation(operation)
                        },
                        onCancel = { token -> if (relationGeometryDrag?.operationId == token) relationGeometryDrag = null },
                    )
                }
            }
            if (areaSelectionMode && !canvasInteractionBlocked && !brushMode) {
                AreaSelectionLayer(viewport, { viewport = it },
                    onChange = { start, end -> marquee = Marquee(start, end) },
                    onCancel = { marquee = null }, onCommit = ::commitCanvasMarquee)
            }
            CanvasBrushControls(
                supported = repository.supportsVectorPaths, active = brushMode,
                enabled = !inputBlocked && submissionQueue.isEmpty && !syncInProgress,
                viewport = viewport,
                readLive = { PenCanvasLive(session, history.workspace,
                    !canvasInteractionBlocked && session?.canEditContent == true && !mediaImportBusy && !syncInProgress && submissionQueue.isEmpty) },
                commit = { operation, target ->
                    if (executeAwaited(operation)) {
                        brushUi.lastObjectId = target; selectedIds = emptySet(); selectedRelationId = null; true
                    } else false
                },
                onClose = {
                    brushMode = false
                    selectedIds = brushUi.lastObjectId?.takeIf { history.workspace.objectById(it) != null }?.let(::setOf).orEmpty()
                },
                onToolbarHeight = { brushUi.toolbarHeightPx = it },
                onStart = {
                    editingId = null; focusManager.clearFocus(); selectedIds = emptySet(); selectedRelationId = null
                    areaSelectionMode = false; marquee = null
                    brushUi.lastObjectId = null; compactInspectorExpanded = false; brushMode = true
                },
            )
        } // Canvas-only observer excludes all sibling panels and input fields below.
    }

    // Toolbars, menus, layers, history and workspace switcher.
    val workspaceToolbarLayer: @Composable BoxScope.() -> Unit = {
        LaunchedEffect(compactLayout, compactModalVisible, showCommandPalette) {
            if (compactLayout && (compactModalVisible || showCommandPalette)) {
                compactInspectorExpanded = false
            }
        }
        if (compactModalVisible) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.contentText.copy(alpha = 0.14f))
                        .clickable {
                            showCompactMenu = false
                            showWorkspaceSwitcher = false
                            workspaceDeleteArmed = false
                            showMembersPanel = false
                            memberRemoveArmed = null
                            showComponentLibrary = false
                            libraryDragPreview = null
                            showSchemeLibrary = false
                            showLayersPanel = false
                            showHistoryPanel = false
                            focusManager.clearFocus()
                            canvasFocusRequester.requestFocus()
                        },
            )
        }

        if (shouldShowDesktopCanvasToolbar(canvasSize.width, canvasSize.height, density)) {
            GlassSurface(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .horizontalScrollWithMouseWheel(rememberScrollState())
                            .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShellButton(
                        Strings.aiProbe.title(),
                        icon = ShellIcon.Search,
                        enabled = !canvasInteractionBlocked && submissionQueue.isEmpty && !syncInProgress,
                        onClick = { showAiUnderstanding = true },
                    )
                    if (connectionFailed) {
                        ShellButton(
                            label = Strings.toolbar.retryConnection(),
                            icon = ShellIcon.Retry,
                            accent = true,
                            onClick = { connectionAttempt += 1 },
                        )
                    } else {
                        ShellButton(
                            label = Strings.objects.thought(),
                            icon = ShellIcon.Add,
                            accent = true,
                            enabled = !inputBlocked,
                            onClick = ::addTextNodeAtCenter,
                        )
                    }
                    if (mediaImportRuntime.selectSource != null) {
                        ShellButton(
                            label = if (mediaImportBusy) mediaImportLabel else Strings.media.importMedia(),
                            icon = ShellIcon.Library,
                            enabled = !inputBlocked && workspaceChangeAllowed,
                            onClick = ::startMediaImport,
                        )
                        if (mediaImportBusy) {
                            ShellButton(
                                label = Strings.media.cancelImport(),
                                icon = ShellIcon.Close,
                                onClick = { mediaImportJob?.cancel() },
                            )
                        }
                    }
                    ShellButton(
                        label = Strings.toolbar.search(),
                        hint = Strings.toolbar.searchShortcut(),
                        icon = ShellIcon.Search,
                        accent = showCommandPalette,
                        onClick = {
                            showCommandPalette = true
                            showSchemeLibrary = false
                            showComponentLibrary = false
                            showWorkspaceSwitcher = false
                            showMembersPanel = false
                            showLayersPanel = false
                            showHistoryPanel = false
                            commandPaletteQuery = ""
                        },
                    )
                    ShellButton(
                        label = Strings.toolbar.layers(),
                        icon = ShellIcon.Layers,
                        accent = showLayersPanel,
                        enabled = session != null && !connectionFailed,
                        onClick = {
                            showLayersPanel = !showLayersPanel
                            if (showLayersPanel) {
                                showHistoryPanel = false
                                showWorkspaceSwitcher = false
                                showMembersPanel = false
                                showComponentLibrary = false
                                showSchemeLibrary = false
                            }
                        },
                    )
                    ShellButton(
                        label = Strings.toolbar.history(),
                        icon = ShellIcon.History,
                        accent = showHistoryPanel,
                        enabled = session != null && !connectionFailed,
                        onClick = {
                            showHistoryPanel = !showHistoryPanel
                            if (showHistoryPanel) {
                                showLayersPanel = false
                                showWorkspaceSwitcher = false
                                showMembersPanel = false
                                showComponentLibrary = false
                                showSchemeLibrary = false
                            }
                        },
                    )
                    ShellButton(
                        label = if (workspaceSwitchInProgress) Strings.toolbar.opening() else Strings.toolbar.spaces(),
                        icon = ShellIcon.Workspaces,
                        accent = showWorkspaceSwitcher,
                        enabled = ((session != null && !connectionFailed) || onChooseStorageMode != null) && !workspaceSwitchInProgress,
                        onClick = {
                            showWorkspaceSwitcher = !showWorkspaceSwitcher
                            if (showWorkspaceSwitcher) {
                                showMembersPanel = false
                                showSchemeLibrary = false
                                showComponentLibrary = false
                                showLayersPanel = false
                                showHistoryPanel = false
                                workspaceRenameDraft = session?.workspace?.title.orEmpty()
                                workspaceDeleteArmed = false
                            }
                        },
                    )
                    ShellButton(
                        label = Strings.members.members(),
                        icon = ShellIcon.Members,
                        accent = showMembersPanel,
                        enabled = session != null && !connectionFailed,
                        onClick = {
                            showMembersPanel = !showMembersPanel
                            if (showMembersPanel) {
                                showWorkspaceSwitcher = false
                                showSchemeLibrary = false
                                showComponentLibrary = false
                                showLayersPanel = false
                                showHistoryPanel = false
                                memberRemoveArmed = null
                            }
                        },
                    )
                    ShellButton(
                        label = Strings.toolbar.library(),
                        icon = ShellIcon.Library,
                        accent = showComponentLibrary,
                        enabled = !inputBlocked,
                        onClick = {
                            showComponentLibrary = !showComponentLibrary
                            if (showComponentLibrary) {
                                showMembersPanel = false
                                showSchemeLibrary = false
                                showWorkspaceSwitcher = false
                                showLayersPanel = false
                                showHistoryPanel = false
                            }
                        },
                    )
                    ShellButton(
                        label = Strings.toolbar.schemes(),
                        icon = ShellIcon.Schemes,
                        accent = showSchemeLibrary,
                        enabled = !inputBlocked,
                        onClick = {
                            showSchemeLibrary = !showSchemeLibrary
                            if (showSchemeLibrary) {
                                showMembersPanel = false
                                showComponentLibrary = false
                                showWorkspaceSwitcher = false
                                showLayersPanel = false
                                showHistoryPanel = false
                            }
                        },
                    )
                    ShellButton(
                        label = Strings.palette.undo(),
                        icon = ShellIcon.Undo,
                        enabled = !inputBlocked && history.canUndo,
                        onClick = ::undo,
                    )
                    ShellButton(
                        label = Strings.palette.redo(),
                        icon = ShellIcon.Redo,
                        enabled = !inputBlocked && history.canRedo,
                        onClick = ::redo,
                    )
                    ShellButton(
                        label = Strings.toolbar.delete(),
                        icon = ShellIcon.Delete,
                        enabled = !inputBlocked && (selectedIds.isNotEmpty() || selectedRelationId != null),
                        onClick = ::deleteSelection,
                    )
                    ShellButton(
                        label = Strings.toolbar.zoomMinus(),
                        icon = ShellIcon.ZoomOut,
                        enabled = viewport.zoom > 0.2f,
                        onClick = { zoomCanvas(1f / 1.2f) },
                    )
                    ShellButton(
                        label = "${(viewport.zoom * 100).roundToInt()}%",
                        icon = ShellIcon.ZoomReset,
                        enabled = viewport.zoom != 1f,
                        onClick = ::resetCanvasZoom,
                    )
                    ShellButton(
                        label = Strings.toolbar.zoomPlus(),
                        icon = ShellIcon.ZoomIn,
                        enabled = viewport.zoom < 4f,
                        onClick = { zoomCanvas(1.2f) },
                    )
                    ShellButton(
                        label = Strings.toolbar.fit(),
                        icon = ShellIcon.Fit,
                        onClick = ::fitContent,
                    )
                    ShellButton(
                        label = if (areaSelectionMode) Strings.toolbar.areaSelectOn() else Strings.toolbar.areaSelect(),
                        icon = ShellIcon.AreaSelect,
                        accent = areaSelectionMode,
                        onClick = {
                            areaSelectionMode = !areaSelectionMode
                            if (!areaSelectionMode) marquee = null
                        },
                    )
                    ShellButton(
                        label = if (displaySettings.showGrid) Strings.toolbar.gridOn() else Strings.toolbar.gridOff(),
                        icon = ShellIcon.Grid,
                        onClick = { displaySettings = displaySettings.copy(showGrid = !displaySettings.showGrid) },
                    )
                    ShellButton(
                        label = if (displaySettings.snapToGrid) Strings.toolbar.snapOnBypass() else Strings.toolbar.snapOff(),
                        icon = ShellIcon.Snap,
                        onClick = { displaySettings = displaySettings.copy(snapToGrid = !displaySettings.snapToGrid) },
                    )
                    ShellButton(
                        label = Strings.toolbar.canvas(),
                        icon = ShellIcon.CanvasStyle,
                        accent = showCanvasBackgroundPicker,
                        onClick = { openCanvasBackgroundPicker() },
                    )
                    ShellButton(Strings.canvasBackground.gridTitle(), icon = ShellIcon.Grid,
                        enabled = repository.supportsCanvasStyle && !inputBlocked, onClick = { openCanvasGridEditor() })
                    ShellButton(label = Strings.menu.preferences(), onClick = ::openPreferences)
                }
            }
        }

        if (shouldShowCompactMenuEntry(compactLayout, compactModalVisible, showCommandPalette)) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(start = 10.dp, top = 8.dp),
            ) {
                GlassSurface {
                    ShellButton(
                        label = Strings.toolbar.menu(),
                        icon = ShellIcon.Menu,
                        accent = multiSelectionMode,
                        showLabel = false,
                        onClick = { showCompactMenu = true },
                    )
                }
            }
        }

        // Initial open failures have no session or draft; expose recovery without navigating a canvas menu.
        if (connectionFailed && session == null) {
            GlassSurface(
                Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(20.dp).widthIn(max = 440.dp).fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BasicText(statusMessage, style = TextStyle(color = colors.contentText, fontSize = 14.sp))
                    ShellButton(Strings.toolbar.retryConnection(), icon = ShellIcon.Retry,
                        onClick = { connectionAttempt += 1 }, modifier = Modifier.fillMaxWidth())
                    onChooseStorageMode?.let { choose ->
                        ShellButton(Strings.workspaceStorage.change(), enabled = storageModeChangeAllowed(),
                            onClick = choose, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        if (compactLayout && showCompactMenu) {
            GlassSurface(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(12.dp),
            ) {
                Column(
                    modifier =
                        Modifier
                            .width((canvasSize.width / density * 0.7f).dp)
                            .height((canvasSize.height / density * 0.7f).dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    // The menu panel is 70% of the screen, so its buttons must match that width, not the shared inspector width.
                    val inspectorWidth = (canvasSize.width / density * 0.7f).dp
                    BasicText(
                        text = Strings.toolbar.canvasMenu(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    ShellButton(
                        Strings.aiProbe.title(),
                        icon = ShellIcon.Search,
                        enabled = !canvasInteractionBlocked && submissionQueue.isEmpty && !syncInProgress,
                        onClick = {
                            showCompactMenu = false
                            showAiUnderstanding = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ShellButton(
                        label = if (multiSelectionMode) Strings.common.multiSelectOn() else Strings.common.multiSelectMode(),
                        icon = ShellIcon.AreaSelect,
                        accent = multiSelectionMode,
                        enabled = !canvasInteractionBlocked,
                        onClick = {
                            multiSelectionMode = !multiSelectionMode
                            dragPreviews = emptyMap()
                            transformPreviews = emptyMap()
                            connectionDragPreview = null
                            alignmentGuides = AlignmentGuides()
                            if (multiSelectionMode) {
                                areaSelectionMode = false
                                marquee = null
                                selectedRelationId = null
                                statusMessage = Strings.common.multiSelectModeTapNodes()
                            } else {
                                selectedIds = emptySet()
                                selectedRelationId = null
                                dragPreviews = emptyMap()
                                transformPreviews = emptyMap()
                                alignmentGuides = AlignmentGuides()
                                statusMessage = Strings.common.multiSelectModeOff()
                            }
                            showCompactMenu = false
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                    val rootSelectionIds = topLevelSelectionIds(history.workspace.objects.values)
                    if (multiSelectionMode && rootSelectionIds.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            if (selectedIds.size >= 2) {
                                ShellButton(
                                    label = Strings.palette.groupSelection(),
                                    icon = ShellIcon.Group,
                                    enabled = !inputBlocked,
                                    onClick = {
                                        showCompactMenu = false
                                        groupSelection()
                                        canvasFocusRequester.requestFocus()
                                    }, modifier = Modifier.weight(1f),
                                )
                            }
                            if (selectedIds != rootSelectionIds) {
                                ShellButton(
                                    label = Strings.common.selectAll(),
                                    icon = ShellIcon.AreaSelect,
                                    onClick = {
                                        selectedIds = rootSelectionIds
                                        selectedRelationId = null
                                        editingId = null
                                        statusMessage = Strings.common.selectedObjects(selectedIds.size)
                                        showCompactMenu = false
                                        canvasFocusRequester.requestFocus()
                                    }, modifier = Modifier.weight(1f),
                                )
                            }
                            if (selectedIds.isNotEmpty()) {
                                ShellButton(
                                    label = Strings.common.clearSelection(),
                                    onClick = {
                                        selectedIds = emptySet()
                                        selectedRelationId = null
                                        editingId = null
                                        showCompactMenu = false
                                        canvasFocusRequester.requestFocus()
                                    }, modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    val menuSectionWidth = inspectorWidth - 16.dp

                    fun isMenuSectionCollapsed(section: PanelSection): Boolean = section.token in collapsedPanelSections
                    CollapsibleSectionHeader(
                        label = Strings.common.createAndNavigate(),
                        collapsed = isMenuSectionCollapsed(PanelSection.CreateAndNavigate),
                        width = menuSectionWidth,
                        onToggle = { togglePanelSection(PanelSection.CreateAndNavigate) },
                    )
                    if (!isMenuSectionCollapsed(PanelSection.CreateAndNavigate)) {
                        FlowRow(
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            ShellButton(
                                label = if (connectionFailed) Strings.toolbar.retryConnection() else Strings.content.newThought(),
                                icon = if (connectionFailed) ShellIcon.Retry else ShellIcon.Add,
                                enabled = connectionFailed || !inputBlocked,
                                onClick = {
                                    showCompactMenu = false
                                    if (connectionFailed) connectionAttempt += 1 else addTextNodeAtCenter()
                                }, modifier = Modifier.weight(1f),
                            )
                            ShellButton(
                                label = Strings.inspector.paste(),
                                icon = ShellIcon.Paste,
                                enabled = !inputBlocked,
                                onClick = {
                                    showCompactMenu = false
                                    pasteFromClipboard()
                                    canvasFocusRequester.requestFocus()
                                }, modifier = Modifier.weight(1f),
                            )
                            if (mediaImportRuntime.selectSource != null) {
                                ShellButton(
                                    label = if (mediaImportBusy) mediaImportLabel else Strings.media.importMedia(),
                                    icon = ShellIcon.Library,
                                    enabled = !inputBlocked && workspaceChangeAllowed,
                                    onClick = ::startMediaImport, modifier = Modifier.weight(1f),
                                )
                                if (mediaImportBusy) {
                                    ShellButton(
                                        label = Strings.media.cancelImport(),
                                        icon = ShellIcon.Close,
                                        onClick = { mediaImportJob?.cancel() }, modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        if (canvasExportRuntime.chooseDestination != null) {
                            ShellButton(Strings.canvasExport.title(), enabled = commandPaletteEntries.firstOrNull { it.id == "export-canvas" }?.enabled == true,
                                onClick = { showCompactMenu = false; showCanvasExport = true },
                                modifier = Modifier.width(inspectorWidth - 16.dp))
                        }
                        listOf(
                            CompactMenuItem(Strings.toolbar.search(), ShellIcon.Search) {
                                showCommandPalette = true
                                commandPaletteQuery = ""
                            },
                            CompactMenuItem(Strings.toolbar.layers(), ShellIcon.Layers) { showLayersPanel = true },
                            CompactMenuItem(Strings.toolbar.history(), ShellIcon.History) { showHistoryPanel = true },
                            CompactMenuItem(Strings.toolbar.spaces(), ShellIcon.Workspaces) {
                                showWorkspaceSwitcher = true
                                workspaceRenameDraft = session?.workspace?.title.orEmpty()
                                workspaceDeleteArmed = false
                            },
                            CompactMenuItem(Strings.members.members(), ShellIcon.Members) {
                                showMembersPanel = true
                                memberRemoveArmed = null
                            },
                            CompactMenuItem(Strings.library.objectLibrary(), ShellIcon.Library) { showComponentLibrary = true },
                            CompactMenuItem(Strings.toolbar.quickSchemes(), ShellIcon.Schemes) { showSchemeLibrary = true },
                        ).forEach { (label, icon, action) ->
                            ShellButton(
                                label = label,
                                icon = icon,
                                enabled = session != null && !connectionFailed,
                                onClick = {
                                    showCompactMenu = false
                                    showLayersPanel = false
                                    showHistoryPanel = false
                                    showWorkspaceSwitcher = false
                                    showMembersPanel = false
                                    showComponentLibrary = false
                                    showSchemeLibrary = false
                                    action()
                                },
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                            )
                        }
                        ShellButton(Strings.menu.preferences(), onClick = ::openPreferences, modifier = Modifier.width(inspectorWidth - 16.dp))
                    }
                    CollapsibleSectionHeader(
                        label = Strings.common.historyActions(),
                        collapsed = isMenuSectionCollapsed(PanelSection.History),
                        width = menuSectionWidth,
                        onToggle = { togglePanelSection(PanelSection.History) },
                    )
                    if (!isMenuSectionCollapsed(PanelSection.History)) {
                        FlowRow(
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            ShellButton(
                                label = Strings.palette.undo(),
                                icon = ShellIcon.Undo,
                                enabled = !inputBlocked && history.canUndo,
                                onClick = ::undo, modifier = Modifier.weight(1f),
                            )
                            ShellButton(
                                label = Strings.palette.redo(),
                                icon = ShellIcon.Redo,
                                enabled = !inputBlocked && history.canRedo,
                                onClick = ::redo, modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    CollapsibleSectionHeader(
                        label = Strings.common.canvasView(),
                        collapsed = isMenuSectionCollapsed(PanelSection.CanvasView),
                        width = menuSectionWidth,
                        onToggle = { togglePanelSection(PanelSection.CanvasView) },
                    )
                    if (!isMenuSectionCollapsed(PanelSection.CanvasView)) {
                        FlowRow(
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            ShellButton(
                                label = Strings.palette.zoomOut(),
                                icon = ShellIcon.ZoomOut,
                                showLabel = false,
                                enabled = viewport.zoom > 0.2f,
                                onClick = { zoomCanvas(1f / 1.2f) }, modifier = Modifier.weight(1f),
                            )
                            ShellButton(
                                label = "${(viewport.zoom * 100).roundToInt()}%",
                                icon = null,
                                enabled = viewport.zoom != 1f,
                                onClick = ::resetCanvasZoom, modifier = Modifier.weight(1f),
                            )
                            ShellButton(
                                label = Strings.palette.zoomIn(),
                                icon = ShellIcon.ZoomIn,
                                showLabel = false,
                                enabled = viewport.zoom < 4f,
                                onClick = { zoomCanvas(1.2f) }, modifier = Modifier.weight(1f),
                            )
                            ShellButton(
                                label = Strings.palette.fitContent(),
                                icon = ShellIcon.Fit,
                                showLabel = false,
                                onClick = ::fitContent, modifier = Modifier.weight(1f),
                            )
                        }
                        ShellButton(
                            label = if (areaSelectionMode) Strings.toolbar.areaSelectOn() else Strings.toolbar.areaSelect(),
                            icon = ShellIcon.AreaSelect,
                            accent = areaSelectionMode,
                            onClick = {
                                areaSelectionMode = !areaSelectionMode
                                if (areaSelectionMode) multiSelectionMode = false
                                if (!areaSelectionMode) marquee = null
                            },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                        ShellButton(
                            label = if (displaySettings.showGrid) Strings.toolbar.gridOn() else Strings.toolbar.gridOff(),
                            icon = ShellIcon.Grid,
                            onClick = { displaySettings = displaySettings.copy(showGrid = !displaySettings.showGrid) },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                        ShellButton(
                            label = if (displaySettings.snapToGrid) Strings.toolbar.snapOn() else Strings.toolbar.snapOff(),
                            icon = ShellIcon.Snap,
                            onClick = { displaySettings = displaySettings.copy(snapToGrid = !displaySettings.snapToGrid) },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                        ShellButton(
                            label = Strings.toolbar.changeCanvasBackground(),
                            icon = ShellIcon.CanvasStyle,
                            onClick = {
                                showCompactMenu = false
                                openCanvasBackgroundPicker()
                            },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                        ShellButton(Strings.canvasBackground.gridTitle(), icon = ShellIcon.Grid,
                            enabled = repository.supportsCanvasStyle && !inputBlocked,
                            onClick = { showCompactMenu = false; openCanvasGridEditor() },
                            modifier = Modifier.width(inspectorWidth - 16.dp))
                    }
                    ShellButton(
                        label = Strings.common.close(),
                        icon = ShellIcon.Close,
                        onClick = {
                            showCompactMenu = false
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                }
            }
        }

        if (showLayersPanel) {
            val layerEntries = buildLayerTree(history.workspace.objects.values)
            val selectedLayerObject = selectedIds.singleOrNull()?.let(history.workspace::objectById)

            fun canMoveSelectedLayer(move: LayerMove): Boolean =
                when (selectedLayerObject) {
                    is TextNode -> {
                        layerZIndexUpdates(
                            history.workspace.objects.values
                                .filterIsInstance<TextNode>(),
                            setOf(selectedLayerObject.id),
                            move,
                        ).isNotEmpty()
                    }

                    is GroupFrame -> {
                        layerZIndexUpdates(
                            history.workspace.objects.values
                                .filterIsInstance<GroupFrame>(),
                            setOf(selectedLayerObject.id),
                            move,
                        ).isNotEmpty()
                    }

                    is MediaNode, is cg.creamgod.boarderless.domain.model.ExternalMediaNode -> {
                        layerZIndexUpdates(
                            history.workspace.objects.values
                                .filter { it.isMediaObject },
                            setOf(selectedLayerObject.id),
                            move,
                        ).isNotEmpty()
                    }

                    else -> {
                        false
                    }
                }

            fun moveSelectedLayer(move: LayerMove) {
                when (selectedLayerObject) {
                    is TextNode -> reorderSelectedNodeLayers(move)
                    is GroupFrame -> reorderSelectedGroupLayers(move)
                    is MediaNode, is cg.creamgod.boarderless.domain.model.ExternalMediaNode -> reorderSelectedMediaLayers(move)
                    else -> Unit
                }
            }
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(inspectorWidth)
                            .heightIn(max = if (compactLayout) 520.dp else 620.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    BasicText(
                        text = Strings.toolbar.layers(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    if (layerEntries.isEmpty()) {
                        BasicText(
                            text = Strings.layers.createThoughtOrGroupTo(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 12.sp),
                        )
                    }
                    layerEntries.forEach { entry ->
                        val prefix = "  ".repeat(entry.depth)
                        val kind =
                            when (entry.kind) {
                                LayerObjectKind.Group -> Strings.objects.group()
                                LayerObjectKind.Thought -> Strings.objects.thought()
                                LayerObjectKind.Media -> Strings.objects.media()
                            }
                        ShellButton(
                            label =
                                "$prefix${if (entry.depth > 0) "↳ " else ""}$kind • ${entry.title}" +
                                    if (entry.locked) " • ${Strings.common.locked()}" else "",
                            accent = entry.objectId in selectedIds,
                            onClick = {
                                selectedIds = setOf(entry.objectId)
                                selectedRelationId = null
                                editingId = null
                            },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                    }
                    selectedLayerObject?.let { canvasObject ->
                        BasicText(
                            text =
                                Strings.layers.selectedZ(canvasObject.zIndex) +
                                    if (canvasObject.locked) " • ${Strings.common.locked()}" else "",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                        ShellButton(
                            label = Strings.layers.centerSelected(),
                            onClick = {
                                val center =
                                    canvasObject.transform.position +
                                        Vec2(
                                            canvasObject.transform.size.width / 2f,
                                            canvasObject.transform.size.height / 2f,
                                        )
                                val screenCenter = Vec2(canvasSize.width / 2f, canvasSize.height / 2f)
                                viewport = viewport.copy(pan = screenCenter - center * viewport.zoom)
                                if (compactLayout) showLayersPanel = false
                            },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                        listOf(
                            LayerMove.Forward to Strings.layers.bringForward(),
                            LayerMove.Backward to Strings.layers.sendBackward(),
                            LayerMove.Front to Strings.layers.bringToFront(),
                            LayerMove.Back to Strings.layers.sendToBack(),
                        ).forEach { (move, label) ->
                            ShellButton(
                                label = label,
                                icon =
                                    when (move) {
                                        LayerMove.Forward -> ShellIcon.Forward
                                        LayerMove.Backward -> ShellIcon.Back
                                        else -> null
                                    },
                                enabled = !inputBlocked && !canvasObject.locked && canMoveSelectedLayer(move),
                                onClick = { moveSelectedLayer(move) },
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                            )
                        }
                    }
                    ShellButton(
                        label = Strings.common.close(),
                        icon = ShellIcon.Close,
                        onClick = {
                            showLayersPanel = false
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                }
            }
        }

        if (showHistoryPanel) {
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(inspectorWidth)
                            .heightIn(max = if (compactLayout) 520.dp else 620.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    BasicText(
                        text = Strings.history.localHistory(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    BasicText(
                        text =
                            Strings.history.workspaceVersion(session?.workspaceVersion ?: 0) + " • " +
                                Strings.history.pendingSaves(submissionQueue.size),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                    BasicText(
                        text = Strings.history.historyIsLocalToThis(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 10.sp),
                    )
                    FlowRow(
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                        verticalArrangement = Arrangement.spacedBy(ButtonGap),
                    ) {
                        ShellButton(
                            label = Strings.palette.undo(),
                            icon = ShellIcon.Undo,
                            enabled = !inputBlocked && history.canUndo,
                            onClick = ::undo,
                        )
                        ShellButton(
                            label = Strings.palette.redo(),
                            icon = ShellIcon.Redo,
                            enabled = !inputBlocked && history.canRedo,
                            onClick = ::redo,
                        )
                    }
                    BasicText(
                        text = Strings.history.availableUndo(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    if (!history.canUndo) {
                        BasicText(
                            text = Strings.history.noLocalOperationToUndo(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    history.undoOperations.asReversed().take(30).forEachIndexed { index, operation ->
                        BasicText(
                            text = "${index + 1}. ${describeHistoryOperation(operation, HistoryDirection.Undo)}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    BasicText(
                        text = Strings.history.availableRedo(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    if (!history.canRedo) {
                        BasicText(
                            text = Strings.history.noLocalOperationToRedo(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    history.redoOperations.asReversed().take(30).forEachIndexed { index, operation ->
                        BasicText(
                            text = "${index + 1}. ${describeHistoryOperation(operation, HistoryDirection.Redo)}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    BasicText(
                        text = Strings.history.recentServerActivity(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    ShellButton(
                        label = if (activityLoading) Strings.history.loadingActivity() else Strings.history.refreshActivity(),
                        icon = if (activityLoading) ShellIcon.History else ShellIcon.Retry,
                        enabled = !activityLoading && session != null && !connectionFailed,
                        onClick = { activityRefreshAttempt += 1 },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                    activityError?.let { error ->
                        BasicText(
                            text = Strings.history.couldNotLoadActivity(error),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.danger, fontSize = 10.sp),
                        )
                    }
                    if (!activityLoading && activityError == null && recentWorkspaceActivity.isEmpty()) {
                        BasicText(
                            text = Strings.history.noCommittedOperationYet(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    recentWorkspaceActivity.asReversed().forEach { activity ->
                        val actor =
                            if (activity.actorId == session?.userId) {
                                Strings.common.you()
                            } else {
                                Strings.common.user(activity.actorId.take(8))
                            }
                        BasicText(
                            text = "#${activity.serverSeq} • ${describeServerOperationType(activity.operationType)}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            style =
                                TextStyle(
                                    color = colors.contentText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                        )
                        BasicText(
                            text =
                                "$actor • v${activity.workspaceVersion} • " +
                                    activity.committedAt.replace('T', ' ').take(16),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 1.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
                        )
                    }
                    ShellButton(
                        label = Strings.common.close(),
                        icon = ShellIcon.Close,
                        onClick = {
                            showHistoryPanel = false
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                }
            }
        }

        if (showWorkspaceSwitcher) {
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(inspectorWidth)
                            .heightIn(max = if (compactLayout) 320.dp else 560.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    BasicText(
                        text = Strings.workspaces.workspaces(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    onChooseStorageMode?.let { choose ->
                        ShellButton(Strings.workspaceStorage.change(), enabled = storageModeChangeAllowed(),
                            onClick = choose, modifier = Modifier.width(inspectorWidth - 16.dp))
                    }
                    if (repository.localSyncStore != null && syncServerRepository != null) {
                        ShellButton(Strings.localSync.open(), enabled = storageModeChangeAllowed() && !draftPublicationBusy,
                            onClick = { showLocalSync = true }, modifier = Modifier.width(inspectorWidth - 16.dp))
                    }
                    workspaceSummaries
                        .sortedWith(compareBy<WorkspaceSummary>({ it.title.lowercase() }, { it.id.value }))
                        .forEach { summary ->
                            val current = summary.id == session?.workspace?.id
                            ShellButton(
                                label =
                                    buildString {
                                        if (current) append("✓ ")
                                        append(summary.title.take(40))
                                        append(" • ")
                                        append(workspaceRoleLabel(summary.role))
                                    },
                                accent = current,
                                enabled = current || workspaceChangeAllowed,
                                onClick = { switchWorkspace(summary) },
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                            )
                        }
                    BasicText(
                        text = Strings.workspaces.currentWorkspace(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                    BasicTextField(
                        value = workspaceRenameDraft,
                        onValueChange = {
                            workspaceRenameDraft = it.take(200)
                            workspaceDeleteArmed = false
                        },
                        enabled = currentWorkspaceCanRename && workspaceChangeAllowed,
                        modifier =
                            Modifier
                                .width(inspectorWidth - 16.dp)
                                .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                .onFocusChanged { workspaceFormEditing = it.isFocused }
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                        renameCurrentWorkspace()
                                        true
                                    } else {
                                        false
                                    }
                                }.padding(horizontal = 10.dp, vertical = 8.dp),
                        textStyle =
                            TextStyle(
                                color = if (currentWorkspaceCanRename) colors.contentText else colors.contentMuted,
                                fontSize = 12.sp,
                            ),
                        cursorBrush = SolidColor(colors.selection),
                        singleLine = true,
                    )
                    ShellButton(
                        label =
                            if (currentWorkspaceCanRename) {
                                Strings.workspaces.renameCurrent()
                            } else {
                                Strings.workspaces
                                    .readOnlyWorkspace()
                            },
                        icon = if (currentWorkspaceCanRename) ShellIcon.Rename else ShellIcon.Workspaces,
                        enabled =
                            currentWorkspaceCanRename && workspaceChangeAllowed &&
                                workspaceRenameDraft.trim().isNotEmpty() &&
                                workspaceRenameDraft.trim() != session?.workspace?.title,
                        onClick = ::renameCurrentWorkspace,
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                    if (currentWorkspaceCanDelete) {
                        ShellButton(
                            label =
                                if (workspaceDeleteArmed) {
                                    Strings.workspaces.confirmDelete(
                                        session
                                            ?.workspace
                                            ?.title
                                            .orEmpty()
                                            .take(28),
                                    )
                                } else {
                                    Strings.workspaces.deleteCurrentWorkspace()
                                },
                            icon = ShellIcon.Delete,
                            accent = workspaceDeleteArmed,
                            enabled = workspaceChangeAllowed,
                            onClick = ::deleteCurrentWorkspace,
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                    }
                    BasicText(
                        text =
                            if (workspaceChangeAllowed) {
                                Strings.workspaces.createAnotherThinkingSpace()
                            } else {
                                Strings.workspaces.finishEditingAndWaitFor()
                            },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                    BasicTextField(
                        value = workspaceNameDraft,
                        onValueChange = { workspaceNameDraft = it.take(200) },
                        modifier =
                            Modifier
                                .width(inspectorWidth - 16.dp)
                                .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                .onFocusChanged { workspaceFormEditing = it.isFocused }
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                        createWorkspace()
                                        true
                                    } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                                        showWorkspaceSwitcher = false
                                        focusManager.clearFocus()
                                        canvasFocusRequester.requestFocus()
                                        true
                                    } else {
                                        false
                                    }
                                }.padding(horizontal = 10.dp, vertical = 8.dp),
                        textStyle = TextStyle(color = colors.contentText, fontSize = 12.sp),
                        cursorBrush = SolidColor(colors.selection),
                        singleLine = true,
                    )
                    ShellButton(
                        label = Strings.workspaces.createAndOpen(),
                        icon = ShellIcon.Add,
                        accent = true,
                        enabled = workspaceChangeAllowed && workspaceNameDraft.trim().isNotEmpty(),
                        onClick = ::createWorkspace,
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                    ShellButton(
                        label = Strings.common.close(),
                        icon = ShellIcon.Close,
                        onClick = {
                            showWorkspaceSwitcher = false
                            workspaceDeleteArmed = false
                            focusManager.clearFocus()
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                }
            }
        }
    }

    // Members panel, media import, component and scheme libraries.
    val workspaceLibraryLayer: @Composable BoxScope.() -> Unit = {
        if (showMembersPanel) {
            val activeSession = session
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(inspectorWidth)
                            .heightIn(max = if (compactLayout) 520.dp else 620.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    BasicText(
                        text = Strings.members.workspaceMembers(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    BasicText(
                        if (visiblePresence.connected) {
                            Strings.presence.connections(visiblePresence.peers.size)
                        } else {
                            Strings.presence.unavailable()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                    BasicText(
                        if (realtimeOwner != null) Strings.presence.socketCapability() else when (repository.collaborationTransport) {
                            WorkspaceCollaborationTransport.RestPolling -> Strings.presence.restOnly()
                            WorkspaceCollaborationTransport.WebSocket -> Strings.presence.socketCapability()
                            WorkspaceCollaborationTransport.Unavailable -> Strings.presence.noLiveTransport()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                    val realtimeBackend = repository as? BackendWorkspaceRepository
                    if (realtimeBackend?.canReviewLegacyMigration == true) {
                        ShellButton(
                            label = Strings.submissionMigration.openPreview(),
                            icon = ShellIcon.History,
                            enabled = activeSession != null && !connectionFailed && !workspaceSwitchInProgress &&
                                !syncInProgress && !draftPublicationBusy && submissionQueue.isEmpty && editingId == null &&
                                !inspectorTextEditing && !workspaceFormEditing && !mediaImportBusy,
                            onClick = { showMigrationPreview = true },
                        )
                    }
                    if (realtimeBackend?.canOpenRealtime == true) {
                        BasicText(realtimeStatusText(if (realtimeStarting) BackendRealtimeStatus.Preparing else realtimeStatus),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp))
                        BasicText(if (realtimeOwner != null && realtimeStatus == BackendRealtimeStatus.Live && realtimeBackend.canSubmitRealtime)
                            Strings.presence.realtimeSocketWrites() else Strings.presence.realtimeRestWrites(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp))
                        if (realtimeBackend.missingRealtimeWritePrerequisites.isNotEmpty()) BasicText(
                            Strings.presence.writeMissingPrerequisites(realtimeWritePrerequisiteText(realtimeBackend.missingRealtimeWritePrerequisites)),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp))
                        realtimeDiagnostic?.let { message -> BasicText(message,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.accent, fontSize = 11.sp)) }
                        ShellButton(if (realtimeOwner != null || realtimeStarting) Strings.presence.disconnectRealtime() else Strings.presence.connectRealtime(),
                            enabled = realtimeOwner != null || realtimeStarting || remoteCatchUpAllowed,
                            onClick = {
                                if (realtimeOwner != null || realtimeStarting) {
                                    realtimeStartJob?.cancel(); realtimeStartJob = null; realtimeStarting = false
                                    realtimeBackend.unregisterRealtimeOwner(realtimeOwner)
                                    realtimeOwner?.close(); realtimeOwner = null; realtimeStatus = BackendRealtimeStatus.Disconnected
                                    presenceState = WorkspacePresenceState(); sharePresence = false
                                } else {
                                    val opened = session
                                    val subscription = presenceSubscriptionId
                                    val activityEpoch = presenceActivity.epoch
                                    if (opened != null && remoteCatchUpAllowed) {
                                        realtimeStarting = true
                                        realtimeDiagnostic = null
                                        realtimeStartJob = uiScope.launch {
                                            fun valid() = latestRealtimeRepository === realtimeBackend && !latestRealtimeSwitching &&
                                                mediaActivityAllowsPublication(presenceActivityFlow.value, activityEpoch) &&
                                                !latestPresenceConnectionFailed && latestPresenceSubscriptionId == subscription &&
                                                latestSession?.let { it.userId == opened.userId && it.clientId == opened.clientId &&
                                                    it.workspace.id == opened.workspace.id && it.role == opened.role } == true
                                            var created: BackendRealtimeOwner? = null
                                            try {
                                                created = realtimeBackend.createRealtimeOwner(opened, subscription, ::valid)
                                                currentCoroutineContext().ensureActive(); check(valid())
                                                realtimeBackend.registerRealtimeOwner(checkNotNull(created), opened)
                                                realtimeOwner = created; sharePresence = false
                                            } catch (cancelled: CancellationException) {
                                                created?.close(); throw cancelled
                                            } catch (error: Exception) {
                                                created?.close()
                                                if (valid()) {
                                                    realtimeStatus = BackendRealtimeStatus.Failed
                                                    realtimeDiagnostic = realtimeFailureText(error); statusMessage = realtimeDiagnostic!!
                                                }
                                            } finally {
                                                if (realtimeStartJob === currentCoroutineContext()[Job]) { realtimeStarting = false; realtimeStartJob = null }
                                            }
                                        }
                                    }
                                }
                            })
                    }
                    visiblePresence.peers.take(8).forEach { peer ->
                        BasicText(
                            peer.displayName,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            maxLines = 1,
                            style = TextStyle(color = colors.accent, fontSize = 11.sp),
                        )
                    }
                    ShellButton(
                        label =
                            if (sharePresence && presencePublisherReady) {
                                Strings.presence.stopSharing()
                            } else {
                                Strings.presence.startSharing()
                            },
                        icon = ShellIcon.AreaSelect,
                        accent = sharePresence && presencePublisherReady,
                        enabled = presencePublisherReady && visiblePresence.connected && presenceActivity.available,
                        onClick = {
                            presenceScreenCursor = null
                            sharePresence = !sharePresence
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                    BasicText(
                        if (presencePublisherReady) {
                            Strings.presence.sharingHint()
                        } else {
                            Strings.presence.sharingUnavailable()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 10.sp),
                    )
                    activeSession?.let { opened ->
                        BasicText(
                            text = Strings.members.yourUserId(opened.userId),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
                        )
                        ShellButton(
                            label = Strings.members.copyMyUserId(),
                            icon = ShellIcon.Copy,
                            onClick = {
                                clipboardManager.setText(AnnotatedString(opened.userId))
                                statusMessage = Strings.members.userIdCopied()
                            },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                    }
                    if (membersLoading) {
                        BasicText(
                            text = Strings.members.loadingMembers(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    membersError?.let { error ->
                        BasicText(
                            text = Strings.members.couldNotLoadMembers(error.take(160)),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = TextStyle(color = colors.danger, fontSize = 10.sp),
                        )
                        ShellButton(
                            label = Strings.members.retryMembers(),
                            icon = ShellIcon.Retry,
                            enabled = !membersLoading,
                            onClick = { membersRefreshAttempt += 1 },
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                    }
                    workspaceMembers.forEach { member ->
                        BasicText(
                            text = "${member.displayName} • ${workspaceRoleLabel(member.role.token)}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            style =
                                TextStyle(
                                    color = colors.contentText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                        )
                        BasicText(
                            text = member.userId,
                            modifier = Modifier.padding(horizontal = 12.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
                        )
                        if (currentWorkspaceCanManageMembers && member.role != WorkspaceMemberRole.Owner) {
                            FlowRow(
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                verticalArrangement = Arrangement.spacedBy(ButtonGap),
                            ) {
                                ShellButton(
                                    label = Strings.members.editAccess(),
                                    enabled = !memberMutationInProgress,
                                    onClick = {
                                        memberUserIdDraft = member.userId
                                        memberRoleDraft = member.role
                                        memberRemoveArmed = null
                                    },
                                )
                                ShellButton(
                                    label =
                                        if (memberRemoveArmed == member.userId) {
                                            Strings.members.confirmRemove()
                                        } else {
                                            Strings.members.removeAccess()
                                        },
                                    icon = ShellIcon.Delete,
                                    accent = memberRemoveArmed == member.userId,
                                    enabled = !memberMutationInProgress,
                                    onClick = { removeWorkspaceMember(member) },
                                )
                            }
                        }
                    }
                    if (currentWorkspaceCanManageMembers) {
                        BasicText(
                            text = Strings.members.addOrUpdateAccess(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                        BasicTextField(
                            value = memberUserIdDraft,
                            onValueChange = {
                                memberUserIdDraft = it.take(36)
                                memberRemoveArmed = null
                            },
                            enabled = !memberMutationInProgress,
                            modifier =
                                Modifier
                                    .width(inspectorWidth - 16.dp)
                                    .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                    .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                    .onFocusChanged { workspaceFormEditing = it.isFocused }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            textStyle = TextStyle(color = colors.contentText, fontSize = 11.sp),
                            cursorBrush = SolidColor(colors.selection),
                            singleLine = true,
                        )
                        BasicText(
                            text = Strings.members.pasteAnotherBoarderlessUserId(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
                        )
                        FlowRow(
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                            verticalArrangement = Arrangement.spacedBy(ButtonGap),
                        ) {
                            assignableWorkspaceMemberRoles.forEach { role ->
                                ShellButton(
                                    label = workspaceRoleLabel(role.token),
                                    accent = memberRoleDraft == role,
                                    enabled = !memberMutationInProgress,
                                    onClick = { memberRoleDraft = role },
                                )
                            }
                        }
                        ShellButton(
                            label = if (memberMutationInProgress) Strings.members.updatingMember() else Strings.members.saveMemberAccess(),
                            icon = ShellIcon.Members,
                            accent = true,
                            enabled =
                                !memberMutationInProgress &&
                                    normalizedMemberUserId(memberUserIdDraft) != null &&
                                    normalizedMemberUserId(memberUserIdDraft) != activeSession?.userId?.lowercase(),
                            onClick = ::saveWorkspaceMember,
                            modifier = Modifier.width(inspectorWidth - 16.dp),
                        )
                    } else {
                        BasicText(
                            text = Strings.members.onlyOwnerCanChangeMember(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 10.sp),
                        )
                    }
                    ShellButton(
                        label = Strings.common.close(),
                        icon = ShellIcon.Close,
                        onClick = {
                            showMembersPanel = false
                            memberRemoveArmed = null
                            focusManager.clearFocus()
                            canvasFocusRequester.requestFocus()
                        },
                        modifier = Modifier.width(inspectorWidth - 16.dp),
                    )
                }
            }
        }

        LaunchedEffect(pendingPreparedAsset, preparedMediaController, inputBlocked) {
            val asset = pendingPreparedAsset
            if (asset != null && preparedMediaController == null) {
                pendingPreparedAsset = null
                if (!inputBlocked && session?.workspace?.id == asset.workspaceId && session?.userId == asset.ownerId) {
                    insertStoredMedia(MediaAssetLibraryEntry(asset, asset.id))
                } else statusMessage = Strings.media.importNotInserted()
            }
        }
        preparedMediaController?.let { controller ->
            PreparedMediaImportDialog(controller, picker = checkNotNull(mediaImportRuntime.selectSource),
                onReady = { asset ->
                    if (controller.isActive()) {
                        workspaceAssets = workspaceAssets + (asset.id to asset)
                        workspaceAssetsRefreshAttempt++
                        pendingPreparedAsset = asset
                    } else statusMessage = Strings.media.importNotInserted()
                },
                onDismiss = { preparedMediaController = null })
        }

        if (showComponentLibrary) {
            ComponentLibrary(
                entries = visibleLibraryEntries,
                favorites = libraryFavorites,
                recent = libraryRecent,
                category = libraryCategory,
                categoriesExpanded = libraryCategoriesExpanded,
                onCategoryChange = { selected ->
                    libraryCategory = selected
                    runCatching { libraryPreferences.setSelectedCategory(selected.token) }
                        .onFailure { statusMessage = Strings.library.preferencesUnavailable() }
                },
                onCategoriesExpandedChange = { expanded ->
                    libraryCategoriesExpanded = expanded
                    runCatching { libraryPreferences.setCategoriesExpanded(expanded) }
                        .onFailure { statusMessage = Strings.library.preferencesUnavailable() }
                },
                onToggleFavorite = { entry ->
                    runCatching { libraryFavorites = libraryPreferences.toggleFavorite(entry.id) }
                        .onFailure { statusMessage = Strings.library.preferencesUnavailable() }
                },
                onFocusWithinChange = { componentLibraryFocused = it },
                giphyContent = {
                    GiphyBrowserContent(
                        mediaImportRuntime,
                        reduceMotion,
                        onTextEditingChange = { giphyTextEditing = it },
                        onKeyChange = { externalGiphyKey = it },
                        sessionKey = externalGiphyKey,
                        onInsertReference = if (!repository.supportsExternalMedia || inputBlocked || history.workspace.objects.values.any { it.zIndex == Long.MAX_VALUE }) null else ({ item, key ->
                            externalGiphyKey = key
                            val node = cg.creamgod.boarderless.domain.model.ExternalMediaNode(
                                id = CanvasObjectId(randomUuid()), reference = item.durableReference(),
                                altText = item.alt_text.ifBlank { item.title }.take(8192),
                                zIndex = (history.workspace.objects.values.maxOfOrNull { it.zIndex } ?: 0) + 1,
                                transform = CanvasTransform(viewport.screenToWorld(Vec2(canvasSize.width / 2f, canvasSize.height / 2f)),
                                    giphyInsertionSize(item, density)))
                            dispatchOperation(CreateObjectsOperation("giphy-${node.id.value}", listOf(node)), onSaved = {
                                selectedIds = setOf(node.id); showComponentLibrary = false
                            })
                        }),
                    )
                },
                workspaceMediaContent = {
                    val recoveryIds =
                        remember(session?.userId, session?.workspace?.id, mediaRecoveryRevision) {
                            session?.let { runCatching { mediaRecoveryStore.list(it.userId, it.workspace.id.value) }.getOrNull() }
                        }
                    MediaAssetLibraryContent(
                        session,
                        workspaceAssets.values,
                        history.workspace.objects.values,
                        mediaImportRuntime,
                        workspaceAssetsLoading,
                        workspaceAssetsUnavailable,
                        !inputBlocked && workspaceChangeAllowed && !connectionFailed,
                        onRefresh = { workspaceAssetsRefreshAttempt++ },
                        onInsert = ::insertStoredMedia,
                        recoveryAssetIds = recoveryIds.orEmpty(),
                        recoveryUnavailable = session != null && recoveryIds == null,
                        recoveryChecking = mediaImportBusy,
                        onCheckRecovery = ::checkRecoveredMedia,
                        onDismissRecovery = { assetId ->
                            session?.let { active ->
                                uiScope.launch {
                                    try {
                                        mediaRecoveryWriteMutex.lock()
                                        try {
                                            withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                mediaRecoveryStore.dismiss(active.userId, active.workspace.id.value, assetId)
                                            }
                                        } finally {
                                            mediaRecoveryWriteMutex.unlock()
                                        }
                                        mediaRecoveryRevision++
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (_: Exception) {
                                        if (latestSession?.userId == active.userId && latestSession?.workspace?.id == active.workspace.id) {
                                            statusMessage = Strings.media.recoveryUnavailable()
                                        }
                                    }
                                }
                            }
                        },
                    )
                },
                modifier =
                    Modifier
                        .then(
                            if (compactLayout) {
                                Modifier
                                    .align(Alignment.Center)
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                                    .padding(12.dp)
                            } else {
                                Modifier.align(Alignment.CenterStart).padding(start = 18.dp)
                            },
                        ),
                onInsert = { entry ->
                    val inserted =
                        insertLibraryComponent(
                            entry,
                            Vec2(canvasSize.width / 2f, canvasSize.height / 2f),
                        )
                    if (inserted && compactLayout) showComponentLibrary = false
                },
                onDragStart = { entry, position ->
                    libraryDragPreview = LibraryDragPreview(entry.title, position)
                },
                onDragMove = { entry, position ->
                    libraryDragPreview = LibraryDragPreview(entry.title, position)
                },
                onDragEnd = ::finishLibraryDrag,
                onDragCancel = {
                    libraryDragPreview = null
                    statusMessage = Strings.status.componentDragCancelled()
                },
                onDismiss = {
                    showComponentLibrary = false
                    canvasFocusRequester.requestFocus()
                },
            )
        }

        if (showSchemeLibrary) {
            val selectedScheme = selectedSchemeId?.let { id -> schemes.firstOrNull { it.id == id } }
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        Modifier.align(Alignment.CenterStart).padding(start = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(276.dp)
                            .heightIn(max = 430.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    BasicText(
                        text = Strings.toolbar.quickSchemes(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style =
                            TextStyle(
                                color = colors.contentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                    )
                    if (quickSchemeStore.cloudSyncRuntime != null && repository.cloudQuickSchemeServer != null)
                        ShellButton(Strings.cloudSchemes.title(), enabled = !inputBlocked && session != null,
                            onClick = { showCloudSchemes = true })
                    if (legacySchemeReader != null && quickSchemeStore.supportsIdentifiedSave)
                        ShellButton(Strings.schemes.legacyTitle(),
                            enabled = !inputBlocked && !schemesBusy && session != null,
                            onClick = { showLegacySchemeImport = true })
                    if (schemeBundleRuntime.chooseSource != null) ShellButton(Strings.bundle.importTitle(),
                        enabled = !inputBlocked && submissionQueue.isEmpty && !syncInProgress && session?.canEditContent == true,
                        onClick = { showSchemeBundleImport = true })
                    if (quickSchemeStore.supportsIdentifiedSave) {
                        ShellButton(Strings.schemes.recoverImports(), enabled = !schemesBusy && !schemeTransferBusy && incomingScheme == null && session != null,
                            onClick = { runSchemeAction {
                                recoverableSchemeImports = quickSchemeStore.pendingIdentifiedSaves()
                            } })
                        recoverableSchemeImports.forEach { intent ->
                            ShellButton(Strings.schemes.reviewPendingImport(intent.scheme.name),
                                enabled = !schemesBusy && !schemeTransferBusy && incomingScheme == null && session != null,
                                onClick = {
                                    incomingScheme = intent.scheme
                                    incomingSchemeRequestId = intent.requestId
                                    incomingSchemeConfirmed = false
                                })
                        }
                    }
                    ShellButton(
                        label = Strings.schemes.importFile(),
                        icon = ShellIcon.Schemes,
                        enabled =
                            draftImportRuntime.selectJson != null && !schemeTransferBusy && incomingScheme == null && session != null &&
                                !connectionFailed,
                        onClick = ::importSchemeFile,
                    )
                    if (schemesBusy) BasicText(Strings.schemes.loading(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                    if (schemesUnavailable) {
                        BasicText(Strings.schemes.libraryUnavailable(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                        ShellButton(label = Strings.schemes.retry(), icon = ShellIcon.Retry, onClick = {
                            runSchemeAction {
                            refreshSchemes()
                                .onSuccess {
                                    schemes = it
                                    schemesUnavailable = false
                                }.onFailure { statusMessage = Strings.schemes.libraryUnavailable() }
                            }
                        })
                    }
                    if (schemes.isEmpty() && !schemesUnavailable && !schemesBusy) {
                        BasicText(
                            text = Strings.schemes.selectObjectsAndChooseSave(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 12.sp),
                        )
                    }
                    schemes.asReversed().forEach { scheme ->
                        val preview = decodeQuickSchemePayload(scheme)
                        val summary =
                            preview?.let {
                                val objectCount = it.nodes.size + it.groups.size + it.media.size + it.externalMedia.size
                                val linkCount = it.relations.size
                                Strings.schemes.objects(objectCount) + " • " +
                                    Strings.schemes.links(linkCount) + " • v${it.version}"
                            }
                        ShellButton(
                            label = scheme.name,
                            accent = scheme.id == selectedSchemeId,
                            onClick = {
                                selectedSchemeId = scheme.id
                                schemeNameDraft = scheme.name
                            },
                        )
                        BasicText(
                            text =
                                if (preview == null) {
                                    Strings.schemes.unsupportedSchemeSchema(scheme.schemaVersion)
                                } else {
                                    summary.orEmpty()
                                },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 10.sp),
                        )
                    }
                    selectedScheme?.let { scheme ->
                        val payload = decodeQuickSchemePayload(scheme)
                        val mediaAvailable =
                            payload != null &&
                                quickSchemeMediaAvailable(scheme, payload, session?.workspace?.id, workspaceAssets)
                        payload?.let { payload ->
                            QuickSchemePreview(
                                payload = payload,
                                modifier =
                                    Modifier
                                        .width(256.dp)
                                        .height(116.dp),
                            )
                        }
                        BasicTextField(
                            value = schemeNameDraft,
                            onValueChange = { schemeNameDraft = it.take(80) },
                            modifier =
                                Modifier
                                    .width(256.dp)
                                    .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                    .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                    .onFocusChanged { inspectorTextEditing = it.isFocused }
                                    .onPreviewKeyEvent { event ->
                                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                            renameSelectedScheme()
                                            focusManager.clearFocus()
                                            canvasFocusRequester.requestFocus()
                                            true
                                        } else {
                                            false
                                        }
                                    }.padding(horizontal = 10.dp, vertical = 8.dp),
                            textStyle = TextStyle(color = colors.contentText, fontSize = 12.sp),
                            cursorBrush = SolidColor(colors.selection),
                            singleLine = true,
                        )
                        ShellButton(
                            label = Strings.schemes.insert(),
                            enabled = !inputBlocked && payload != null && mediaAvailable &&
                                (repository.supportsSequenceDiagrams || payload.sequenceDiagrams.isEmpty()),
                            onClick = {
                                insertScheme(scheme)
                                if (compactLayout) showSchemeLibrary = false
                            },
                        )
                        if (payload != null && payload.sequenceDiagrams.isNotEmpty() && !repository.supportsSequenceDiagrams) {
                            BasicText(Strings.sequence.unavailable(), style = TextStyle(color = colors.contentMuted, fontSize = 11.sp))
                        }
                        if (payload != null && !mediaAvailable) {
                            BasicText(
                                Strings.schemes.mediaSourceUnavailable(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                            )
                            if (scheme.sourceWorkspaceId == null || scheme.sourceWorkspaceId == session?.workspace?.id?.value) {
                                ShellButton(
                                    label = Strings.media.refreshAssets(),
                                    icon = ShellIcon.Retry,
                                    enabled = session != null && !workspaceAssetsLoading,
                                    onClick = { workspaceAssetsRefreshAttempt++ },
                                )
                            }
                        }
                        ShellButton(
                            label = Strings.schemes.exportFile(),
                            icon = ShellIcon.Schemes,
                            enabled =
                                draftBackupRuntime.chooseDestination != null && payload != null && !schemeTransferBusy &&
                                    incomingScheme == null &&
                                    session != null &&
                                    !connectionFailed,
                            onClick = ::exportSelectedScheme,
                        )
                        if (schemeBundleRuntime.chooseDestination != null) ShellButton(Strings.bundle.exportTitle(),
                            enabled = !canvasInteractionBlocked && !mediaImportBusy && payload != null && submissionQueue.isEmpty && !syncInProgress,
                            onClick = { exportSchemeBundle = scheme })
                        ShellButton(
                            label = Strings.schemes.rename(),
                            icon = ShellIcon.Rename,
                            enabled = !schemesBusy && schemeNameDraft.trim().isNotEmpty() && schemeNameDraft.trim() != scheme.name,
                            onClick = ::renameSelectedScheme,
                        )
                        ShellButton(
                            label = Strings.schemes.deleteScheme(),
                            icon = ShellIcon.Delete,
                            enabled = !schemesBusy,
                            onClick = ::deleteSelectedScheme,
                        )
                    }
                    if (compactLayout) {
                        ShellButton(
                            label = Strings.common.close(),
                            icon = ShellIcon.Close,
                            onClick = {
                                showSchemeLibrary = false
                                canvasFocusRequester.requestFocus()
                            },
                        )
                    }
                }
            }
        }
    }

    // Selection inspectors, minimap, status and drag previews.
    val workspaceInspectorLayer: @Composable BoxScope.() -> Unit = {
        (
            if (
                brushMode || (!compactLayout && (
                    showSchemeLibrary || showComponentLibrary || showWorkspaceSwitcher || showMembersPanel ||
                        showLayersPanel || showHistoryPanel || showCompactMenu
                ))
            ) {
                null
            } else {
                selectedRelationId
            }
        )?.let(history.workspace::relationById)
            ?.let { relation ->
                var labelDraft by remember(relation.id, relation.version) {
                    mutableStateOf(relation.label.orEmpty())
                }
                GlassSurface(
                    modifier =
                        if (compactLayout) {
                            Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        } else {
                            Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 18.dp)
                        },
                ) {
                    Column(
                        modifier =
                            Modifier
                                .width(if (compactLayout) compactBottomSheetWidth else inspectorWidth)
                                .then(
                                    if (compactLayout && !compactInspectorExpanded) {
                                        Modifier.height(64.dp).clip(RoundedCornerShape(18.dp))
                                    } else {
                                        Modifier
                                            .heightIn(max = if (compactLayout) compactInspectorMaxHeight else 520.dp)
                                            .verticalScroll(rememberScrollState())
                                    },
                                ).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(ButtonGap),
                    ) {
                        // Bottom sheets span the compact sheet width; their controls must fill it.
                        val inspectorWidth = if (compactLayout) compactBottomSheetWidth else 284.dp
                        val relationTitle = relation.intent?.let(::relationIntentLabel) ?: Strings.objects.connection()
                        if (compactLayout) {
                            CompactBottomSheetHeader(
                                title = relationTitle,
                                expanded = compactInspectorExpanded,
                                width = compactBottomSheetWidth - 16.dp,
                                density = density,
                                onExpandedChange = { compactInspectorExpanded = it },
                                onClose = {
                                    selectedIds = emptySet(); selectedRelationId = null
                                    compactInspectorExpanded = false; inspectorTextEditing = false
                                    focusManager.clearFocus()
                                },
                            )
                        } else {
                            BasicText(
                                text = relationTitle,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                style =
                                    TextStyle(
                                        color = colors.contentMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                            )
                        }
                        val relationSectionWidth =
                            if (compactLayout) {
                                compactBottomSheetWidth - 16.dp
                            } else {
                                inspectorWidth - 16.dp
                            }

                        fun isRelationSectionCollapsed(section: InspectorSection): Boolean = section.token in collapsedInspectorSections
                        CollapsibleSectionHeader(
                            label = Strings.common.connectionProperties(),
                            collapsed = isRelationSectionCollapsed(InspectorSection.Content),
                            width = relationSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Content) },
                        )
                        if (!isRelationSectionCollapsed(InspectorSection.Content)) {
                            FlowRow(
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                verticalArrangement = Arrangement.spacedBy(ButtonGap),
                            ) {
                                listOf(
                                    "relates" to Strings.objects.relates(),
                                    "supports" to Strings.objects.supports(),
                                    "conflicts" to Strings.objects.conflicts(),
                                ).forEach { (intent, label) ->
                                    ShellButton(
                                        label = label,
                                        enabled = !inputBlocked,
                                        accent = relation.intent == intent,
                                        onClick = { updateSelectedRelation { it.copy(intent = intent) } }, modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            FlowRow(
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                verticalArrangement = Arrangement.spacedBy(ButtonGap),
                            ) {
                                listOf(
                                    RelationDirection.Forward to "→",
                                    RelationDirection.Backward to "←",
                                    RelationDirection.Both to "↔",
                                ).forEach { (direction, label) ->
                                    ShellButton(
                                        label = label,
                                        enabled = !inputBlocked,
                                        accent = relation.direction == direction,
                                        onClick = { updateSelectedRelation { it.copy(direction = direction) } }, modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            BasicTextField(
                                value = labelDraft,
                                onValueChange = { labelDraft = it.take(500) },
                                modifier =
                                    Modifier
                                        .width(inspectorWidth - 16.dp)
                                        .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                        .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                        .onFocusChanged { inspectorTextEditing = it.isFocused }
                                        .onPreviewKeyEvent { event ->
                                            if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                                val nextLabel = labelDraft.trim().ifBlank { null }
                                                updateSelectedRelation { it.copy(label = nextLabel) }
                                                focusManager.clearFocus()
                                                canvasFocusRequester.requestFocus()
                                                true
                                            } else {
                                                false
                                            }
                                        }.padding(horizontal = 10.dp, vertical = 8.dp),
                                textStyle = TextStyle(color = colors.contentText, fontSize = 12.sp),
                                cursorBrush = SolidColor(colors.selection),
                                singleLine = true,
                            )
                            ShellButton(
                                label = Strings.inspector.saveLabel(),
                                enabled = !inputBlocked && labelDraft.trim().ifBlank { null } != relation.label,
                                onClick = {
                                    val nextLabel = labelDraft.trim().ifBlank { null }
                                    updateSelectedRelation { it.copy(label = nextLabel) }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        CollapsibleSectionHeader(
                            label = Strings.common.actions(),
                            collapsed = isRelationSectionCollapsed(InspectorSection.Reuse),
                            width = relationSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Reuse) },
                        )
                        if (!isRelationSectionCollapsed(InspectorSection.Reuse)) {
                            if (repository.supportsRelationGeometry) {
                                val geometryUnlocked = relationEndpointsUnlocked(history.workspace,
                                    relation.sourceObjectId, relation.targetObjectId)
                                if (!geometryUnlocked) BasicText(Strings.relationGeometry.lockedHint(),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                                RelationGeometryControls(
                                    relation,
                                    history.workspace.objects,
                                    !inputBlocked && geometryUnlocked,
                                    onApply = { applyRelationGeometry(relation, it) },
                                    onEditingChange = { inspectorTextEditing = it },
                                )
                            }
                            ShellButton(
                                Strings.relationInsert.title(),
                                enabled =
                                    !inputBlocked && pendingNewNode == null && editingId == null,
                                onClick = {
                                    relationInsertionOwner = session
                                    relationInsertion =
                                        runCatching { RelationInsertionDraft(history.workspace, relation.id) }.getOrNull()
                                    if (relationInsertion == null) statusMessage = Strings.relationInsert.failed()
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.deleteConnection(),
                                icon = ShellIcon.Delete,
                                enabled = !inputBlocked,
                                onClick = ::deleteSelection, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (compactLayout) {
                            ShellButton(
                                label = Strings.common.collapseProperties(),
                                onClick = {
                                    compactInspectorExpanded = false
                                    canvasFocusRequester.requestFocus()
                                },
                            )
                        }
                    }
                }
            }

        if (
            (
                compactLayout || (
                    !showSchemeLibrary && !showComponentLibrary && !showWorkspaceSwitcher && !showMembersPanel &&
                        !showLayersPanel && !showHistoryPanel && !showCompactMenu
                )
            ) && !brushMode && selectedIds.isNotEmpty() &&
            selectedRelationId == null && editingId == null
        ) {
            val selectedNodes = selectedIds.mapNotNull { history.workspace.objectById(it) as? TextNode }
            val selectedGroups = selectedIds.mapNotNull { history.workspace.objectById(it) as? GroupFrame }
            val selectedMedia = selectedIds.mapNotNull { history.workspace.objectById(it)?.takeIf { node -> node.isMediaObject } }
            val allLocked = selectedNodes.isNotEmpty() && selectedNodes.all { it.locked }
            val anyLocked = selectedNodes.any { it.locked }
            val allGroupsLocked = selectedGroups.isNotEmpty() && selectedGroups.all { it.locked }
            val anyGroupLocked = selectedGroups.any { it.locked }
            val nodeLockSummary =
                selectionPropertySummary(selectedNodes.map { it.locked }) {
                    if (it) Strings.common.locked() else Strings.common.unlocked()
                }
            val nodeColorSummary = selectionPropertySummary(selectedNodes.map { it.colorToken }, valueLabel = ::nodeColorLabel)
            val nodeShapeSummary = selectionPropertySummary(selectedNodes.map { it.shape }, valueLabel = ::nodeShapeLabel)
            val groupLockSummary =
                selectionPropertySummary(selectedGroups.map { it.locked }) {
                    if (it) Strings.common.locked() else Strings.common.unlocked()
                }
            val groupColorSummary = selectionPropertySummary(selectedGroups.map { it.colorToken }, valueLabel = ::colorTokenLabel)
            val singleGroup = selectedGroups.singleOrNull()
            val singleNode = selectedNodes.singleOrNull()
            val singleMedia = selectedMedia.singleOrNull()
            val allMediaLocked = selectedMedia.isNotEmpty() && selectedMedia.all { it.locked }
            val anyMediaLocked = selectedMedia.any { it.locked }
            val allNodes =
                history.workspace.objects.values
                    .filterIsInstance<TextNode>()
            val allGroups =
                history.workspace.objects.values
                    .filterIsInstance<GroupFrame>()
            val selectedNodeIds = selectedNodes.mapTo(mutableSetOf()) { it.id }
            val selectedGroupIds = selectedGroups.mapTo(mutableSetOf()) { it.id }

            fun canMoveNodes(move: LayerMove): Boolean = layerZIndexUpdates(allNodes, selectedNodeIds, move).isNotEmpty()

            fun canMoveGroups(move: LayerMove): Boolean = layerZIndexUpdates(allGroups, selectedGroupIds, move).isNotEmpty()
            var groupTitleDraft by remember(singleGroup?.id, singleGroup?.version) {
                mutableStateOf(singleGroup?.title.orEmpty())
            }
            var mediaAltTextDraft by remember(singleMedia?.id, singleMedia?.version) {
                mutableStateOf(singleMedia?.mediaAltText.orEmpty())
            }

            fun submitMediaAltText() {
                val media = singleMedia ?: return
                val next = mediaAltTextDraft.trim().take(500)
                if (next == media.mediaAltText) return
                updateSelectedMedia("media-alt-text") { node, _ ->
                    MediaNodeAttributes(node.zIndex, node.locked, next)
                }
                focusManager.clearFocus()
                canvasFocusRequester.requestFocus()
            }

            fun submitGroupTitle() {
                val title = groupTitleDraft.trim()
                if (singleGroup == null || title.isEmpty() || title == singleGroup.title) return
                updateSelectedGroups("rename-group") { group, _ ->
                    GroupFrameAttributes(group.zIndex, group.locked, group.colorToken, title)
                }
            }
            val initialTransformValues = singleNode?.transform?.toInspectorValues(density)
            var transformX by remember(singleNode?.id, singleNode?.version) {
                mutableStateOf(initialTransformValues?.x?.let(::formatInspectorNumber).orEmpty())
            }
            var transformY by remember(singleNode?.id, singleNode?.version) {
                mutableStateOf(initialTransformValues?.y?.let(::formatInspectorNumber).orEmpty())
            }
            var transformWidth by remember(singleNode?.id, singleNode?.version) {
                mutableStateOf(initialTransformValues?.width?.let(::formatInspectorNumber).orEmpty())
            }
            var transformHeight by remember(singleNode?.id, singleNode?.version) {
                mutableStateOf(initialTransformValues?.height?.let(::formatInspectorNumber).orEmpty())
            }
            var transformRotation by remember(singleNode?.id, singleNode?.version) {
                mutableStateOf(initialTransformValues?.rotationDegrees?.let(::formatInspectorNumber).orEmpty())
            }

            fun submitPreciseTransform() {
                val node = singleNode ?: return
                val values =
                    TransformInspectorValues(
                        x = transformX.toFloatOrNull() ?: Float.NaN,
                        y = transformY.toFloatOrNull() ?: Float.NaN,
                        width = transformWidth.toFloatOrNull() ?: Float.NaN,
                        height = transformHeight.toFloatOrNull() ?: Float.NaN,
                        rotationDegrees = transformRotation.toFloatOrNull() ?: Float.NaN,
                    )
                val after =
                    values.toCanvasTransform(
                        unitScale = density,
                        minimumSize = CanvasSize(120f * density, 72f * density),
                    )
                if (after == null) {
                    statusMessage = Strings.inspector.enterValidPositionSizeAnd()
                    return
                }
                if (after != node.transform) {
                    dispatchOperation(
                        TransformObjectsOperation(
                            operationId = "precise-transform-${node.id.value}-${history.workspace.version}",
                            changes = listOf(TransformChange(node.id, node.version, node.transform, after)),
                        ),
                    )
                }
                focusManager.clearFocus()
                canvasFocusRequester.requestFocus()
            }
            GlassSurface(
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    } else {
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 18.dp)
                    },
            ) {
                Column(
                    modifier =
                        Modifier
                            .width(if (compactLayout) compactBottomSheetWidth else inspectorWidth)
                            .then(
                                if (compactLayout && !compactInspectorExpanded) {
                                    Modifier.height(64.dp).clip(RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                        .heightIn(max = if (compactLayout) compactInspectorMaxHeight else 520.dp)
                                        .verticalScroll(rememberScrollState())
                                },
                            ).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                ) {
                    val inspectorWidth = if (compactLayout) compactBottomSheetWidth else 284.dp
                    val inspectorTitle =
                        when {
                            selectedGroups.size == 1 -> selectedGroups.single().title
                            selectedMedia.size == 1 -> selectedMedia.single().mediaAltText.ifBlank { Strings.objects.media() }
                            selectedIds.size == 1 -> Strings.objects.node()
                            else -> Strings.objects.nodeCount(selectedIds.size)
                        }
                    if (compactLayout) {
                        CompactBottomSheetHeader(
                            title = inspectorTitle,
                            expanded = compactInspectorExpanded,
                            width = compactBottomSheetWidth - 16.dp,
                            density = density,
                            onExpandedChange = { compactInspectorExpanded = it },
                            onClose = {
                                selectedIds = emptySet(); selectedRelationId = null
                                compactInspectorExpanded = false; inspectorTextEditing = false
                                focusManager.clearFocus()
                            },
                        )
                    } else {
                        BasicText(
                            text = inspectorTitle,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style =
                                TextStyle(
                                    color = colors.contentMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                        )
                    }
                    val inspectorSectionWidth =
                        if (compactLayout) {
                            compactBottomSheetWidth - 16.dp
                        } else {
                            inspectorWidth - 16.dp
                        }

                    fun isSectionCollapsed(section: InspectorSection): Boolean = section.token in collapsedInspectorSections
                    if (selectedGroups.isNotEmpty()) {
                        CollapsibleSectionHeader(
                            label = Strings.common.groupProperties(),
                            collapsed = isSectionCollapsed(InspectorSection.Content),
                            width = inspectorSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Content) },
                        )
                        if (!isSectionCollapsed(InspectorSection.Content)) {
                            BasicText(
                                text = Strings.inspector.groupStateLockColor(groupLockSummary, groupColorSummary),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                            )
                            singleGroup?.let {
                                if (it.id in history.workspace.sequenceDiagrams) ShellButton(
                                    Strings.sequence.editTitle(), enabled = repository.supportsSequenceDiagrams && !inputBlocked &&
                                        !mediaImportBusy && !syncInProgress && submissionQueue.isEmpty,
                                    onClick = { sequenceEditTarget = it.id; showSequenceCreation = true }, modifier = Modifier.fillMaxWidth(),
                                )
                                BasicTextField(
                                    value = groupTitleDraft,
                                    onValueChange = { groupTitleDraft = it.take(120) },
                                    modifier =
                                        Modifier
                                            .width(inspectorWidth - 24.dp)
                                            .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                            .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                            .onFocusChanged { inspectorTextEditing = it.isFocused }
                                            .onPreviewKeyEvent { event ->
                                                if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                                    submitGroupTitle()
                                                    focusManager.clearFocus()
                                                    canvasFocusRequester.requestFocus()
                                                    true
                                                } else {
                                                    false
                                                }
                                            }.padding(horizontal = 10.dp, vertical = 8.dp),
                                    textStyle = TextStyle(color = colors.contentText, fontSize = 12.sp),
                                    cursorBrush = SolidColor(colors.selection),
                                    singleLine = true,
                                )
                                ShellButton(
                                    label = Strings.inspector.saveGroupName(),
                                    enabled =
                                        !inputBlocked && groupTitleDraft.trim().isNotEmpty() &&
                                            groupTitleDraft.trim() != it.title,
                                    onClick = ::submitGroupTitle, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ShellButton(
                                label =
                                    when {
                                        allGroupsLocked -> Strings.inspector.unlockGroup()
                                        anyGroupLocked -> Strings.inspector.lockAllGroups()
                                        else -> Strings.inspector.lockGroup()
                                    },
                                icon = if (allGroupsLocked) ShellIcon.Unlock else ShellIcon.Lock,
                                enabled = !inputBlocked,
                                onClick = {
                                    updateSelectedGroups("lock-group") { group, _ ->
                                        GroupFrameAttributes(group.zIndex, !allGroupsLocked, group.colorToken, group.title)
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.bringGroupForward(),
                                enabled = !inputBlocked && !anyGroupLocked && canMoveGroups(LayerMove.Forward),
                                onClick = { reorderSelectedGroupLayers(LayerMove.Forward) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.sendGroupBackward(),
                                enabled = !inputBlocked && !anyGroupLocked && canMoveGroups(LayerMove.Backward),
                                onClick = { reorderSelectedGroupLayers(LayerMove.Backward) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.bringGroupToFront(),
                                enabled = !inputBlocked && !anyGroupLocked && canMoveGroups(LayerMove.Front),
                                onClick = { reorderSelectedGroupLayers(LayerMove.Front) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.sendGroupToBack(),
                                enabled = !inputBlocked && !anyGroupLocked && canMoveGroups(LayerMove.Back),
                                onClick = { reorderSelectedGroupLayers(LayerMove.Back) }, modifier = Modifier.fillMaxWidth(),
                            )
                            listOf(
                                "group" to Strings.inspector.groupDefault(),
                                "lilac" to Strings.inspector.groupLilac(),
                                "amber" to Strings.inspector.groupAmber(),
                                "mint" to Strings.inspector.groupMint(),
                            ).forEach { (token, label) ->
                                ShellButton(
                                    label = label,
                                    enabled = !inputBlocked && !anyGroupLocked,
                                    accent = selectedGroups.all { it.colorToken == token },
                                    onClick = {
                                        updateSelectedGroups("color-group") { group, _ ->
                                            GroupFrameAttributes(group.zIndex, group.locked, token, group.title)
                                        }
                                    }, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    if (selectedMedia.isNotEmpty()) {
                        CollapsibleSectionHeader(
                            label = Strings.objects.media(),
                            collapsed = isSectionCollapsed(InspectorSection.Content),
                            width = inspectorSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Content) },
                        )
                        if (!isSectionCollapsed(InspectorSection.Content)) {
                            singleMedia?.let { media ->
                                BasicText(
                                    text = when (media) {
                                        is MediaNode -> "${when (media.mediaKind) {
                                            MediaKind.Image -> Strings.objects.image()
                                            MediaKind.Gif -> Strings.objects.gif()
                                            MediaKind.Video -> Strings.objects.video()
                                        }} • ${Strings.media.assetReference(media.assetId.take(12))}"
                                        is cg.creamgod.boarderless.domain.model.ExternalMediaNode -> "GIPHY • ${media.reference.id}"
                                        else -> error("Unsupported media inspector object")
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                                )
                                if (media is cg.creamgod.boarderless.domain.model.ExternalMediaNode) {
                                    ShellButton(
                                        label = Strings.giphy.refreshPreview(),
                                        enabled = !inputBlocked && giphyRetryAction != null,
                                        onClick = { giphyRetryAction?.invoke(media.reference) }, modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                BasicTextField(
                                    value = mediaAltTextDraft,
                                    onValueChange = { mediaAltTextDraft = it.take(500) },
                                    modifier =
                                        Modifier
                                            .width(inspectorWidth - 24.dp)
                                            .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                            .border(1.dp, colors.contentBorder, RoundedCornerShape(10.dp))
                                            .onFocusChanged { inspectorTextEditing = it.isFocused }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                    textStyle = TextStyle(color = colors.contentText, fontSize = 12.sp),
                                    cursorBrush = SolidColor(colors.selection),
                                    singleLine = true,
                                )
                                ShellButton(
                                    label = Strings.media.saveAlternativeText(),
                                    enabled = !inputBlocked && mediaAltTextDraft.trim() != media.mediaAltText,
                                    onClick = ::submitMediaAltText, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ShellButton(
                                label = if (allMediaLocked) Strings.media.unlockMedia() else Strings.media.lockMedia(),
                                icon = if (allMediaLocked) ShellIcon.Unlock else ShellIcon.Lock,
                                enabled = !inputBlocked,
                                onClick = {
                                    updateSelectedMedia("lock-media") { media, _ ->
                                        MediaNodeAttributes(
                                            media.zIndex,
                                            !allMediaLocked,
                                            media.mediaAltText,
                                        )
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            if (anyMediaLocked && !allMediaLocked) {
                                BasicText(
                                    text = Strings.common.mixed(),
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 10.sp),
                                )
                            }
                        }
                    }
                    if (selectedNodes.isNotEmpty()) {
                        CollapsibleSectionHeader(
                            label = Strings.common.contentAndState(),
                            collapsed = isSectionCollapsed(InspectorSection.Content),
                            width = inspectorSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Content) },
                        )
                        if (!isSectionCollapsed(InspectorSection.Content)) {
                            BasicText(
                                text = Strings.inspector.nodeStateLockColorShape(nodeLockSummary, nodeColorSummary, nodeShapeSummary),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                            )
                            singleNode?.let { node ->
                                ShellButton(
                                    label = Strings.common.editText(),
                                    enabled = !inputBlocked && !node.locked,
                                    onClick = ::startEditingSelectedNode, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ShellButton(
                                label =
                                    when {
                                        allLocked -> Strings.inspector.unlock()
                                        anyLocked -> Strings.inspector.lockAll()
                                        else -> Strings.inspector.lock()
                                    },
                                icon = if (allLocked) ShellIcon.Unlock else ShellIcon.Lock,
                                enabled = !inputBlocked,
                                onClick = {
                                    updateSelectedNodes("lock") { node, _ ->
                                        TextNodeAttributes(node.zIndex, !allLocked, node.colorToken, node.shape, node.vectorPath, node.textPlacement)
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        CollapsibleSectionHeader(
                            label = Strings.common.appearanceTransformAndLayout(),
                            collapsed = isSectionCollapsed(InspectorSection.Appearance),
                            width = inspectorSectionWidth,
                            onToggle = { toggleInspectorSection(InspectorSection.Appearance) },
                        )
                        if (!isSectionCollapsed(InspectorSection.Appearance)) {
                            singleNode?.let { node ->
                                BasicText(
                                    text = Strings.inspector.positionSizeAndRotation(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                                )
                                Row(
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                ) {
                                    InspectorNumberField(
                                        label = "X",
                                        value = transformX,
                                        onValueChange = { transformX = it },
                                        enabled = !inputBlocked && !node.locked,
                                        onEditingChange = { inspectorTextEditing = it },
                                        onSubmit = ::submitPreciseTransform,
                                        modifier = Modifier.weight(1f),
                                    )
                                    InspectorNumberField(
                                        label = "Y",
                                        value = transformY,
                                        onValueChange = { transformY = it },
                                        enabled = !inputBlocked && !node.locked,
                                        onEditingChange = { inspectorTextEditing = it },
                                        onSubmit = ::submitPreciseTransform,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                ) {
                                    InspectorNumberField(
                                        label = Strings.inspector.width(),
                                        value = transformWidth,
                                        onValueChange = { transformWidth = it },
                                        enabled = !inputBlocked && !node.locked,
                                        onEditingChange = { inspectorTextEditing = it },
                                        onSubmit = ::submitPreciseTransform,
                                        modifier = Modifier.weight(1f),
                                    )
                                    InspectorNumberField(
                                        label = Strings.inspector.height(),
                                        value = transformHeight,
                                        onValueChange = { transformHeight = it },
                                        enabled = !inputBlocked && !node.locked,
                                        onEditingChange = { inspectorTextEditing = it },
                                        onSubmit = ::submitPreciseTransform,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                InspectorNumberField(
                                    label = Strings.inspector.rotationDegrees(),
                                    value = transformRotation,
                                    onValueChange = { transformRotation = it },
                                    enabled = !inputBlocked && !node.locked,
                                    onEditingChange = { inspectorTextEditing = it },
                                    onSubmit = ::submitPreciseTransform,
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                )
                                ShellButton(
                                    label = Strings.inspector.applyPreciseTransform(),
                                    enabled = !inputBlocked && !node.locked,
                                    onClick = ::submitPreciseTransform,
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                )
                            }
                            ShellButton(
                                label = Strings.layers.bringForward(),
                                icon = ShellIcon.Forward,
                                enabled = !inputBlocked && !anyLocked && canMoveNodes(LayerMove.Forward),
                                onClick = { reorderSelectedNodeLayers(LayerMove.Forward) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.layers.sendBackward(),
                                icon = ShellIcon.Back,
                                enabled = !inputBlocked && !anyLocked && canMoveNodes(LayerMove.Backward),
                                onClick = { reorderSelectedNodeLayers(LayerMove.Backward) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.layers.bringToFront(),
                                enabled = !inputBlocked && !anyLocked && canMoveNodes(LayerMove.Front),
                                onClick = { reorderSelectedNodeLayers(LayerMove.Front) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.layers.sendToBack(),
                                enabled = !inputBlocked && !anyLocked && canMoveNodes(LayerMove.Back),
                                onClick = { reorderSelectedNodeLayers(LayerMove.Back) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.rotatePlus15Degrees(),
                                icon = ShellIcon.Rotate,
                                enabled = !inputBlocked && !anyLocked,
                                onClick = {
                                    transformSelectedNodesAsSelection("rotate-selection") { transforms ->
                                        rotateSelectionTransforms(transforms, 15f)
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.larger(),
                                enabled = !inputBlocked && !anyLocked,
                                onClick = {
                                    transformSelectedNodesAsSelection("scale-selection-up") { transforms ->
                                        scaleSelectionTransforms(
                                            transforms = transforms,
                                            factor = 1.1f,
                                            minimumSize = CanvasSize(120f * density, 72f * density),
                                        )
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.inspector.smaller(),
                                enabled = !inputBlocked && !anyLocked,
                                onClick = {
                                    transformSelectedNodesAsSelection("scale-selection-down") { transforms ->
                                        scaleSelectionTransforms(
                                            transforms = transforms,
                                            factor = 0.9f,
                                            minimumSize = CanvasSize(120f * density, 72f * density),
                                        )
                                    }
                                }, modifier = Modifier.fillMaxWidth(),
                            )
                            BasicText(
                                text = Strings.objects.shape(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                            )
                            FlowRow(
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                verticalArrangement = Arrangement.spacedBy(ButtonGap),
                            ) {
                                NodeShape.entries.forEach { shape ->
                                    ShellButton(
                                        label = nodeShapeLabel(shape),
                                        enabled = !inputBlocked && !anyLocked,
                                        accent = selectedNodes.all { it.vectorPath == null && it.shape == shape },
                                        onClick = {
                                            updateSelectedNodes("shape") { node, _ ->
                                                TextNodeAttributes(
                                                    node.zIndex,
                                                    node.locked,
                                                    node.colorToken,
                                                    shape,
                                                    textPlacement = node.textPlacement,
                                                )
                                            }
                                        }, modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            if (selectedNodes.size >= 2) {
                                BasicText(
                                    text = Strings.layout.autoLayout(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                                )
                                FlowRow(
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                                ) {
                                    ShellButton(
                                        label = Strings.layout.horizontalFlow(),
                                        icon = ShellIcon.Forward,
                                        enabled = canAutoLayoutSelection(),
                                        onClick = { autoLayoutSelection(DiagramLayoutMode.HorizontalFlow) }, modifier = Modifier.weight(1f),
                                    )
                                    ShellButton(
                                        label = Strings.layout.treeHierarchy(),
                                        icon = ShellIcon.Layers,
                                        enabled = canAutoLayoutSelection(),
                                        onClick = { autoLayoutSelection(DiagramLayoutMode.VerticalTree) }, modifier = Modifier.weight(1f),
                                    )
                                    ShellButton(
                                        label = Strings.layout.radialMap(),
                                        icon = ShellIcon.Radial,
                                        enabled = canAutoLayoutSelection(),
                                        onClick = { autoLayoutSelection(DiagramLayoutMode.RadialRelationship) }, modifier = Modifier.weight(1f),
                                    )
                                    ShellButton(
                                        label = Strings.layout.gridLayout(),
                                        icon = ShellIcon.Grid,
                                        enabled = canAutoLayoutSelection(),
                                        onClick = { autoLayoutSelection(DiagramLayoutMode.Grid) }, modifier = Modifier.weight(1f),
                                    )
                                    ShellButton(
                                        label = Strings.layout.distributeHorizontally(),
                                        icon = ShellIcon.DistributeHorizontal,
                                        enabled = canDistributeSelection(),
                                        onClick = { distributeSelection(DistributionAxis.Horizontal) }, modifier = Modifier.weight(1f),
                                    )
                                    ShellButton(
                                        label = Strings.layout.distributeVertically(),
                                        icon = ShellIcon.DistributeVertical,
                                        enabled = canDistributeSelection(),
                                        onClick = { distributeSelection(DistributionAxis.Vertical) }, modifier = Modifier.weight(1f),
                                    )
                                }
                                BasicText(
                                    text = Strings.layout.align(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                                )
                                FlowRow(
                                    modifier = Modifier.width(inspectorWidth - 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                    verticalArrangement = Arrangement.spacedBy(ButtonGap),
                                ) {
                                    listOf(
                                        Strings.layout.alignLeft() to SelectionAlignment.Left,
                                        Strings.layout.alignHorizontalCenters() to SelectionAlignment.HorizontalCenter,
                                        Strings.layout.alignRight() to SelectionAlignment.Right,
                                        Strings.layout.alignTop() to SelectionAlignment.Top,
                                        Strings.layout.alignVerticalCenters() to SelectionAlignment.VerticalCenter,
                                        Strings.layout.alignBottom() to SelectionAlignment.Bottom,
                                    ).forEach { (label, alignment) ->
                                        ShellButton(
                                            label = label,
                                            icon =
                                                when (alignment) {
                                                    SelectionAlignment.Left -> ShellIcon.AlignLeft
                                                    SelectionAlignment.HorizontalCenter -> ShellIcon.AlignHorizontalCenter
                                                    SelectionAlignment.Right -> ShellIcon.AlignRight
                                                    SelectionAlignment.Top -> ShellIcon.AlignTop
                                                    SelectionAlignment.VerticalCenter -> ShellIcon.AlignVerticalCenter
                                                    SelectionAlignment.Bottom -> ShellIcon.AlignBottom
                                                },
                                            enabled = canAutoLayoutSelection(),
                                            onClick = { alignSelection(alignment) }, modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                            if (repository.isLocalOnly && selectedNodes.isNotEmpty()) {
                                TextPlacementSettings(selectedNodes.first().textPlacement, !inputBlocked && !anyLocked) { placement ->
                                    updateSelectedNodes("text-placement") { node, _ ->
                                        TextNodeAttributes(node.zIndex, node.locked, node.colorToken, node.shape, node.vectorPath, placement)
                                    }
                                }
                            }
                            val sharedCustomColor =
                                selectedNodes
                                    .map { it.colorToken }
                                    .distinct()
                                    .singleOrNull()
                                    ?.let(::customNodeColor)
                            FlowRow(
                                modifier = Modifier.width(inspectorWidth - 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGap),
                                verticalArrangement = Arrangement.spacedBy(ButtonGap),
                            ) {
                                NodeColorPresetTokens.forEach { token ->
                                    ColorSwatchButton(
                                        label = nodeColorLabel(token),
                                        color = presetNodeColor(token, colors),
                                        enabled = !inputBlocked && !anyLocked,
                                        selected = selectedNodes.all { it.colorToken == token },
                                        onClick = {
                                            updateSelectedNodes("color") { node, _ ->
                                                TextNodeAttributes(
                                                    node.zIndex,
                                                    node.locked,
                                                    token,
                                                    node.shape,
                                                    node.vectorPath?.withPrimaryPaint(token),
                                                    node.textPlacement,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                            ColorSwatchButton(
                                label =
                                    sharedCustomColor?.let { Strings.colorPicker.customColorHex(it.toHex()) }
                                        ?: Strings.colorPicker.customColor(),
                                color = sharedCustomColor?.let { Color(it.r, it.g, it.b) },
                                enabled = !inputBlocked && !anyLocked,
                                selected = colorPickerTargets != null || sharedCustomColor != null,
                                onClick = {
                                    colorPickerInitialToken = selectedNodes.map { it.colorToken }.distinct().singleOrNull()
                                        ?: selectedNodes.first().colorToken
                                    colorPreviewToken = null
                                    showCanvasBackgroundPicker = false
                                    canvasBackgroundPreview = null
                                    colorPickerTargets = selectedNodes.mapTo(mutableSetOf()) { it.id }
                                },
                            )
                            if (selectedNodes.size == 2) {
                                ShellButton(
                                    label = Strings.inspector.relate(),
                                    enabled = !inputBlocked,
                                    onClick = { connectSelected("relates", RelationDirection.Forward) }, modifier = Modifier.fillMaxWidth(),
                                )
                                ShellButton(
                                    label = Strings.inspector.supports(),
                                    enabled = !inputBlocked,
                                    onClick = { connectSelected("supports", RelationDirection.Forward) }, modifier = Modifier.fillMaxWidth(),
                                )
                                ShellButton(
                                    label = Strings.inspector.conflicts(),
                                    enabled = !inputBlocked,
                                    onClick = { connectSelected("conflicts", RelationDirection.Both) }, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    if (selectedMedia.isNotEmpty() && selectedNodes.size + selectedMedia.size == 2 && selectedIds.size == 2) {
                        ShellButton(
                            label = Strings.inspector.relate(),
                            enabled = !inputBlocked,
                            onClick = { connectSelected("relates", RelationDirection.Forward) }, modifier = Modifier.fillMaxWidth(),
                        )
                        ShellButton(
                            label = Strings.inspector.supports(),
                            enabled = !inputBlocked,
                            onClick = { connectSelected("supports", RelationDirection.Forward) }, modifier = Modifier.fillMaxWidth(),
                        )
                        ShellButton(
                            label = Strings.inspector.conflicts(),
                            enabled = !inputBlocked,
                            onClick = { connectSelected("conflicts", RelationDirection.Both) }, modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    CollapsibleSectionHeader(
                        label = Strings.common.reuseAndActions(),
                        collapsed = isSectionCollapsed(InspectorSection.Reuse),
                        width = inspectorSectionWidth,
                        onToggle = { toggleInspectorSection(InspectorSection.Reuse) },
                    )
                    if (!isSectionCollapsed(InspectorSection.Reuse)) {
                        singleGroup?.let { group ->
                            ShellButton(
                                label = Strings.common.fitGroupToContents(),
                                enabled =
                                    !inputBlocked && !group.locked && group.id !in history.workspace.sequenceDiagrams &&
                                        descendantObjectIds(history.workspace, setOf(group.id)).isNotEmpty(),
                                onClick = { fitGroupToContents(group) }, modifier = Modifier.fillMaxWidth(),
                            )
                            ShellButton(
                                label = Strings.palette.ungroup(),
                                enabled = !inputBlocked && !group.locked && group.id !in history.workspace.sequenceDiagrams,
                                onClick = { ungroup(group) }, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (selectedNodes.size + selectedGroups.size + selectedMedia.size >= 2) {
                            ShellButton(
                                label = Strings.palette.groupSelection(),
                                icon = ShellIcon.Group,
                                enabled = !inputBlocked,
                                onClick = ::groupSelection, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        WorkspaceReuseActions(
                            history.workspace,
                            selectedIds,
                            !inputBlocked,
                            repository.supportsRelationGeometry,
                            repository.supportsVectorPaths,
                            onCopy = { copySelection() },
                            onCut = ::cutSelection,
                            onDuplicate = ::duplicateSelection,
                            onLoop = ::createSelectedSelfLoop,
                            onPen = { showPenDraft = true },
                            onScheme = ::saveQuickScheme,
                            onDelete = ::deleteSelection,
                        )
                    }
                    if (compactLayout) {
                        ShellButton(
                            label = Strings.common.collapseProperties(),
                            onClick = {
                                compactInspectorExpanded = false
                                canvasFocusRequester.requestFocus()
                            },
                        )
                    }
                }
            }
        }

        if (
            !compactLayout && !showLayersPanel && !showHistoryPanel && !showMembersPanel &&
            history.workspace.objects.isNotEmpty() &&
            canvasSize != IntSize.Zero
        ) {
            CanvasMiniMap(
                objects = history.workspace.objects.values,
                viewport = viewport,
                canvasSize = canvasSize,
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 18.dp),
                onNavigate = { worldPoint ->
                    val screenCenter = Vec2(canvasSize.width / 2f, canvasSize.height / 2f)
                    viewport = viewport.copy(pan = screenCenter - worldPoint * viewport.zoom)
                },
            )
        }

        if (shouldShowStatusOverlay(compactModalVisible || compactInspectorAvailable || showOriginalSubmissionReview || showPreferences, showCommandPalette)) {
            CanvasStatusSurface(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .then(if (compactLayout) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)
                        .padding(horizontal = if (compactLayout) 16.dp else 0.dp)
                        .padding(bottom = if (brushMode) (brushUi.toolbarHeightPx / density).dp + 36.dp else 18.dp),
            ) {
                BasicText(
                    text = if (repository.isLocalOnly) Strings.localStorage.mode() + " · " + statusMessage else statusMessage,
                    modifier =
                        Modifier
                            .then(
                                if (compactLayout) {
                                    Modifier.widthIn(max = compactStatusMaxWidthDp(canvasSize.width, density).dp)
                                } else {
                                    Modifier
                                },
                            ).padding(horizontal = 14.dp, vertical = 9.dp),
                    style =
                        TextStyle(
                            color = colors.contentMuted,
                            fontSize = 12.sp,
                        ),
                    maxLines = if (compactLayout) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
                if (pendingRecovery != null || pendingDraftRecovery != null) ShellButton(
                    Strings.draftReview.originalTransactions(), enabled = !pendingRecoveryBusy && !connectionFailed,
                    onClick = { showOriginalSubmissionReview = true })
                if (stoppedRecovery.isNotEmpty()) {
                    ShellButton(
                        label = Strings.status.stoppedArchiveOpen(),
                        enabled = !pendingRecoveryBusy && !connectionFailed && submissionQueue.isEmpty,
                        onClick = { showStoppedRecovery = true },
                    )
                }
                if (stoppedRecoveryUnavailable) {
                    BasicText(
                        Strings.status.stoppedArchiveUnavailable(),
                        modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                    )
                }
                if (pendingRecovery == null && pendingDraftRecovery != null) {
                    if (pendingRecoveryDismissArmed) {
                        BasicText(
                            Strings.status.pendingDraftDismissWarning(),
                            modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    FlowRow(
                        Modifier.widthIn(max = 360.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ShellButton(
                            label = Strings.draftReview.review(),
                            enabled = !pendingRecoveryBusy && !connectionFailed,
                            onClick = { reviewPendingDraft() },
                        )
                        ShellButton(
                            label = Strings.status.pendingDraftRestore(),
                            icon = ShellIcon.Retry,
                            enabled =
                                !pendingRecoveryBusy && pendingDraftRecovery?.requiresReview == false &&
                                    session?.canEditContent == true,
                            onClick = { recoverPendingDraft(false) },
                        )
                        ShellButton(
                            label =
                                if (pendingRecoveryDismissArmed) {
                                    Strings.status.pendingDraftConfirmDismiss()
                                } else {
                                    Strings.status.pendingDraftDismiss()
                                },
                            enabled = !pendingRecoveryBusy,
                            onClick = {
                                if (pendingRecoveryDismissArmed) {
                                    recoverPendingDraft(true)
                                } else {
                                    pendingRecoveryDismissArmed =
                                        true
                                }
                            },
                        )
                        if (pendingRecoveryDismissArmed) {
                            ShellButton(
                                label = Strings.common.cancel(),
                                enabled = !pendingRecoveryBusy,
                                onClick = { pendingRecoveryDismissArmed = false },
                            )
                        }
                    }
                    if (pendingDraftRecovery?.requiresReview == true) {
                        BasicText(
                            Strings.status.pendingDraftReviewRequired(),
                            modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                }
                if (pendingRecovery != null) {
                    if (pendingFenceTransaction == pendingRecovery?.transactionId) {
                        BasicText(
                            Strings.status.pendingFenceWarning(),
                            modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    pendingReceiptMessage?.let {
                        BasicText(
                            it,
                            modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    if (pendingDraftRecovery != null) {
                        ShellButton(
                            label = Strings.draftReview.review(),
                            enabled = !pendingRecoveryBusy && !connectionFailed,
                            onClick = { reviewPendingDraft() },
                        )
                    }
                    if (pendingRecoveryDismissArmed) {
                        BasicText(
                            Strings.status.pendingRecoveryDismissWarning(),
                            modifier = Modifier.widthIn(max = 320.dp).padding(horizontal = 14.dp, vertical = 4.dp),
                            style = TextStyle(color = colors.contentMuted, fontSize = 11.sp),
                        )
                    }
                    FlowRow(
                        Modifier.widthIn(max = 360.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ShellButton(
                            label = Strings.status.pendingRecoveryRetry(),
                            icon = ShellIcon.Retry,
                            enabled =
                                !pendingRecoveryBusy && pendingRecovery?.resendBlocked != true &&
                                    pendingFenceUncertain != pendingRecovery?.transactionId &&
                                    pendingReceiptStatus != PendingReceiptStatus.Fenced &&
                                    pendingReceiptStatus != PendingReceiptStatus.Committed &&
                                    session?.canEditContent == true &&
                                    submissionQueue.isEmpty,
                            onClick = { recoverPendingChange(false) },
                        )
                        ShellButton(
                            label = Strings.status.pendingReceiptCheck(),
                            enabled = !pendingRecoveryBusy && !connectionFailed && submissionQueue.isEmpty,
                            onClick = { inspectPendingReceipt() },
                        )
                        if (pendingReceiptStatus == PendingReceiptStatus.Unknown) {
                            ShellButton(
                                label =
                                    if (pendingFenceTransaction == pendingRecovery?.transactionId) {
                                        Strings.status.pendingFenceConfirm()
                                    } else {
                                        Strings.status.pendingFenceStart()
                                    },
                                enabled =
                                    !pendingRecoveryBusy && !connectionFailed && session?.canEditContent == true &&
                                        submissionQueue.isEmpty,
                                onClick = {
                                    if (pendingFenceTransaction == pendingRecovery?.transactionId) {
                                        inspectPendingReceipt(fence = true)
                                    } else {
                                        pendingFenceTransaction = pendingRecovery?.transactionId
                                        pendingRecoveryDismissArmed = false
                                    }
                                },
                            )
                            if (pendingFenceTransaction != null) {
                                ShellButton(
                                    label = Strings.common.cancel(),
                                    enabled = !pendingRecoveryBusy,
                                    onClick = { pendingFenceTransaction = null },
                                )
                            }
                        }
                        if (pendingReceiptStatus == PendingReceiptStatus.Committed) {
                            ShellButton(
                                label = Strings.status.pendingReceiptConfirm(),
                                enabled = !pendingRecoveryBusy && !connectionFailed && submissionQueue.isEmpty,
                                onClick = { recoverPendingChange(false, confirmReceipt = true) },
                            )
                        }
                        ShellButton(
                            label =
                                if (pendingRecoveryDismissArmed) {
                                    Strings.status.pendingRecoveryConfirmDismiss()
                                } else {
                                    Strings.status.pendingRecoveryDismiss()
                                },
                            enabled = !pendingRecoveryBusy && submissionQueue.isEmpty,
                            onClick = {
                                if (pendingRecoveryDismissArmed) {
                                    recoverPendingChange(true)
                                } else {
                                    pendingRecoveryDismissArmed =
                                        true
                                }
                            },
                        )
                        if (pendingRecoveryDismissArmed) {
                            ShellButton(
                                label = Strings.common.cancel(),
                                enabled = !pendingRecoveryBusy,
                                onClick = { pendingRecoveryDismissArmed = false },
                            )
                        }
                    }
                }
            }
        }

        libraryDragPreview?.let { preview ->
            GlassSurface(
                modifier =
                    Modifier.offset {
                        IntOffset(
                            x = preview.screenPosition.x.roundToInt() + 14,
                            y = preview.screenPosition.y.roundToInt() + 14,
                        )
                    },
            ) {
                BasicText(
                    text = preview.title,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style =
                        TextStyle(
                            color = colors.contentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                )
            }
        }
    }

    // Color, scheme, grid, background and relation dialogs.
    val workspaceEditorDialogLayer: @Composable BoxScope.() -> Unit = {
        colorPickerTargets?.let { targets ->
            val targetsEditable =
                targets == selectedIds && !inputBlocked &&
                    targets.all { (history.workspace.objectById(it) as? TextNode)?.locked == false }
            if (!targetsEditable) {
                LaunchedEffect(targets) {
                    colorPickerTargets = null
                    colorPreviewToken = null
                }
            } else {
                val closePicker = {
                    colorPickerTargets = null
                    colorPreviewToken = null
                    inspectorTextEditing = false
                }
                ColorPickerWindow(
                    initialToken = colorPickerInitialToken,
                    initialColor =
                        nodeFillColor(colorPickerInitialToken, colors)
                            .let { RgbColor(it.red, it.green, it.blue) },
                    presets =
                        NodeColorPresetTokens.map { token ->
                            ColorSwatchOption(token, nodeColorLabel(token), presetNodeColor(token, colors))
                        },
                    recentColors =
                        history.workspace.objects.values
                            .filterIsInstance<TextNode>()
                            .mapNotNull { customNodeColor(it.colorToken) }
                            .distinctBy { it.toHex() }
                            .take(12),
                    model = colorPickerModel,
                    onModelChange = { model ->
                        colorPickerModel = model
                        uiPreferences.colorPickerModel = model
                    },
                    onPreview = { token -> colorPreviewToken = token },
                    onApply = { token ->
                        updateSelectedNodes("color") { node, _ ->
                            TextNodeAttributes(node.zIndex, node.locked, token, node.shape, node.vectorPath?.withPrimaryPaint(token), node.textPlacement)
                        }
                        closePicker()
                    },
                    onCancel = closePicker,
                    onEditingChange = { inspectorTextEditing = it },
                    modifier =
                        if (compactLayout) {
                            Modifier
                                .align(Alignment.Center)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(12.dp)
                        } else {
                            // Top-anchored so the window grows downward instead of shifting as content changes.
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 84.dp, end = inspectorWidth + 30.dp)
                        },
                    fieldSize = if (compactLayout) (inspectorWidth - 148.dp).coerceIn(140.dp, 188.dp) else 188.dp,
                )
            }
        }

        if (showMigrationPreview && session != null && repository is BackendWorkspaceRepository) {
            val owner = checkNotNull(session)
            LegacyMigrationPreviewDialog(repository, owner,
                canContinue = { session?.userId == owner.userId && session?.clientId == owner.clientId &&
                    session?.workspace?.id == owner.workspace.id && !connectionFailed && !workspaceSwitchInProgress && !syncInProgress },
                onDismiss = { showMigrationPreview = false })
        }
        if (showLegacySchemeImport && session != null && legacySchemeReader != null) {
            val owner = checkNotNull(session)
            val ownerScope = draftReviewScopeId
            LegacyQuickSchemeImportDialog(legacySchemeReader, quickSchemeStore,
                canContinue = { session?.userId == owner.userId && session?.clientId == owner.clientId &&
                    session?.workspace?.id == owner.workspace.id && !connectionFailed && !workspaceSwitchInProgress && !syncInProgress },
                onSaved = { saved ->
                    uiScope.launch {
                        val loaded = refreshSchemes()
                        if (ownerScope != latestDraftReviewScopeId) return@launch
                        loaded.onSuccess {
                            schemes = it
                            schemesUnavailable = false
                            selectedSchemeId = saved.id
                            schemeNameDraft = saved.name
                        }.onFailure { schemesUnavailable = true }
                    }
                },
                onDismiss = { showLegacySchemeImport = false })
        }
        if (showCloudSchemes && session != null) {
            val owner = checkNotNull(session)
            val cloudLibraryScope = draftReviewScopeId
            CloudSchemeDialog(repository, quickSchemeStore, owner,
                schemes.firstOrNull { it.id == selectedSchemeId },
                canContinue = { session?.userId == owner.userId && session?.clientId == owner.clientId &&
                    session?.workspace?.id == owner.workspace.id && !connectionFailed && !workspaceSwitchInProgress && !syncInProgress },
                onDismiss = {
                    showCloudSchemes = false
                    runSchemeAction {
                        val loaded = quickSchemeStore.list()
                        if (cloudLibraryScope == latestDraftReviewScopeId) schemes = loaded
                    }
                }, onLocalSaved = { saved ->
                    uiScope.launch {
                        val loaded = refreshSchemes()
                        if (cloudLibraryScope != latestDraftReviewScopeId) return@launch
                        loaded.onSuccess {
                            schemes = it; schemesUnavailable = false
                            selectedSchemeId = saved.id; schemeNameDraft = saved.name
                        }.onFailure { schemesUnavailable = true }
                    }
                })
        }
        if ((showSchemeBundleImport || exportSchemeBundle != null) && session != null) {
            SchemeBundleDialog(schemeBundleRuntime, repository, quickSchemeStore, checkNotNull(session), history.workspace,
                exportSchemeBundle,
                readLive = { PenCanvasLive(session, history.workspace,
                    !connectionFailed && !workspaceSwitchInProgress && !syncInProgress && !mediaImportBusy &&
                        submissionQueue.isEmpty && pendingRecovery == null && pendingDraftRecovery == null) },
                onSaved = { saved ->
                    val ownerScope = draftReviewScopeId
                    uiScope.launch {
                        val loaded = refreshSchemes()
                        if (ownerScope != latestDraftReviewScopeId) return@launch
                        loaded.onSuccess {
                            schemes = it
                            schemesUnavailable = false
                            selectedSchemeId = saved.id
                            schemeNameDraft = saved.name
                            workspaceAssetsRefreshAttempt++
                            statusMessage = Strings.status.saved(saved.name)
                        }.onFailure {
                            schemesUnavailable = true
                            statusMessage = Strings.schemes.libraryUnavailable()
                        }
                    }
                },
                onDismiss = { showSchemeBundleImport = false; exportSchemeBundle = null })
        }
        incomingScheme?.let { reviewed ->
            DisposableEffect(reviewed) { onDispose { schemeImportJob?.cancel() } }
            val payload = remember(reviewed) { checkNotNull(decodeQuickSchemePayload(reviewed)) }
            GlassSurface(modifier = Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
                Column(
                    Modifier
                        .width(320.dp)
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BasicText(Strings.schemes.reviewImport(), style = TextStyle(color = colors.contentText, fontSize = 16.sp))
                    BasicText(reviewed.name, style = TextStyle(color = colors.contentText, fontSize = 14.sp))
                    QuickSchemePreview(payload, Modifier.width(288.dp).height(140.dp))
                    BasicText(Strings.schemes.importReviewHint(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                    if (payload.media.isNotEmpty()) {
                        BasicText(
                            Strings.schemes.mediaSourceUnavailable(),
                            style = TextStyle(color = colors.contentMuted, fontSize = 12.sp),
                        )
                    }
                    ShellButton(
                        label = if (incomingSchemeConfirmed) Strings.schemes.confirmed() else Strings.schemes.confirmImport(),
                        accent = incomingSchemeConfirmed,
                        onClick = { incomingSchemeConfirmed = !incomingSchemeConfirmed },
                    )
                    if (schemesBusy) BasicText(Strings.schemes.loading(), style = TextStyle(color = colors.contentMuted, fontSize = 12.sp))
                    ShellButton(
                        label = Strings.schemes.saveImported(),
                        enabled =
                            incomingSchemeConfirmed && !schemesBusy && !schemeTransferBusy && session != null && !connectionFailed &&
                                !workspaceSwitchInProgress,
                        onClick = {
                            schemeImportJob = runSchemeAction {
                            try {
                                val saved =
                                    saveMaterializedBundle(quickSchemeStore, reviewed,
                                        incomingSchemeRequestId ?: randomUuid().also { incomingSchemeRequestId = it })
                                schemes = quickSchemeStore.list()
                                schemesUnavailable = false
                                selectedSchemeId = saved.id
                                schemeNameDraft = saved.name
                                incomingScheme = null
                                recoverableSchemeImports = recoverableSchemeImports.filterNot { it.requestId == incomingSchemeRequestId }
                                incomingSchemeRequestId = null
                                incomingSchemeConfirmed = false
                                statusMessage = Strings.status.saved(saved.name)
                            } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {
                                incomingSchemeConfirmed = false
                                statusMessage = Strings.schemes.saveUnconfirmed()
                                refreshSchemes()
                                    .onSuccess {
                                        schemes = it
                                        schemesUnavailable = false
                                    }.onFailure {
                                        schemesUnavailable =
                                            true
                                    }
                            }
                            }
                        },
                    )
                    ShellButton(label = Strings.common.cancel(), onClick = {
                        schemeLibraryJob?.cancel()
                        incomingScheme = null
                        incomingSchemeConfirmed = false
                    })
                }
            }
        }

        if (showCanvasGridStyle && session?.canEditContent == true && repository.supportsCanvasStyle) {
            val gridOwner = requireNotNull(session)
            CanvasGridStyleDialog(gridOwner, history.workspace, colorPickerModel,
                onModelChange = { colorPickerModel = it; uiPreferences.colorPickerModel = it },
                busy = draftPublicationBusy,
                readLive = { PenCanvasLive(session, history.workspace,
                    !connectionFailed && !workspaceSwitchInProgress && !draftPublicationBusy && submissionQueue.isEmpty &&
                        pendingRecovery == null && pendingDraftRecovery == null && !syncInProgress) },
                onPreview = { canvasGridPreview = it },
                onApply = { operation, saved, failed -> dispatchOperation(operation, onSaved = saved, onFailed = failed) },
                onDismiss = { showCanvasGridStyle = false; canvasGridPreview = null; canvasGridScope = null },
                onReviewOriginalSubmission = { openOriginalSubmissionReviewFor(gridOwner) })
        }
        if (showCanvasBackgroundPicker) {
            val backgroundOwner = remember(canvasBackgroundDraft) { session }
            val closeBackgroundPicker = {
                showCanvasBackgroundPicker = false
                canvasBackgroundPreview = null
                canvasBackgroundDraft = null
                canvasBackgroundApply = null
                canvasBackgroundProblem = null
                inspectorTextEditing = false
            }
            ColorPickerWindow(
                busy = draftPublicationBusy,
                readOnly = canvasBackgroundApply != null,
                statusText = canvasBackgroundProblem ?: canvasBackgroundApply?.let { Strings.canvasBackground.publicationPending() }
                    ?: canvasBackgroundDraft?.let { Strings.canvasBackground.documentStyleVersion(it.styleVersion.toString()) }
                    ?: if (repository.supportsCanvasStyle) Strings.canvasBackground.changedWhileEditing()
                        else Strings.canvasBackground.localPreferenceOnly(),
                onReviewPending = {
                    closeBackgroundPicker()
                    backgroundOwner?.let(::openOriginalSubmissionReviewFor)
                },
                initialToken = canvasBackgroundToken,
                initialColor =
                    canvasBackgroundColor(canvasBackgroundToken, colors)
                        .let { RgbColor(it.red, it.green, it.blue) },
                presets =
                    CanvasBackgroundPresetTokens.map { token ->
                        ColorSwatchOption(token, canvasBackgroundLabel(token), presetCanvasBackground(token, colors))
                    },
                recentColors =
                    history.workspace.objects.values
                        .filterIsInstance<TextNode>()
                        .mapNotNull { customNodeColor(it.colorToken) }
                        .distinctBy { it.toHex() }
                        .take(12),
                model = colorPickerModel,
                onModelChange = { model ->
                    colorPickerModel = model
                    uiPreferences.colorPickerModel = model
                },
                title = Strings.canvasBackground.title(),
                onPreview = { token -> canvasBackgroundPreview = token },
                onApply = { token ->
                    if (canvasBackgroundApply != null) return@ColorPickerWindow
                    if (repository.supportsCanvasStyle) {
                        val operation =
                            try {
                                val frozen = canvasBackgroundApply
                                require(frozen == null || frozen.after.backgroundToken == token.lowercase())
                                checkNotNull(canvasBackgroundDraft).operation(
                                    checkNotNull(session),
                                    history.workspace,
                                    token,
                                    frozen?.operationId ?: randomUuid(),
                                )
                            } catch (_: Exception) {
                                statusMessage = Strings.canvasBackground.changedWhileEditing()
                                canvasBackgroundProblem = Strings.canvasBackground.changedWhileEditing()
                                return@ColorPickerWindow
                            }
                        if (operation == null) {
                            closeBackgroundPicker()
                        } else {
                            canvasBackgroundApply = operation
                            dispatchOperation(operation, onSaved = closeBackgroundPicker,
                                onFailed = {
                                    canvasBackgroundProblem = Strings.canvasBackground.publicationUnconfirmed()
                                    statusMessage = Strings.canvasBackground.publicationUnconfirmed()
                                })
                        }
                    } else {
                        displaySettings = displaySettings.copy(backgroundToken = token)
                        closeBackgroundPicker()
                    }
                },
                onCancel = closeBackgroundPicker,
                onEditingChange = { inspectorTextEditing = it },
                modifier =
                    if (compactLayout) {
                        Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(12.dp)
                    } else {
                        // Left side, clear of the inspector, so the whole canvas stays visible while previewing.
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 84.dp, start = 18.dp)
                    },
                fieldSize = if (compactLayout) (inspectorWidth - 148.dp).coerceIn(140.dp, 188.dp) else 188.dp,
            )
        }
    }

    // Relation insertion and AI understanding/diagram dialogs.
    val workspaceAiDialogLayer: @Composable BoxScope.() -> Unit = {
        relationInsertion?.let { draft ->
            val insertionOwner = relationInsertionOwner
            fun insertionCurrent() =
                !connectionFailed && !workspaceSwitchInProgress && session?.canEditContent == true &&
                    session?.userId == relationInsertionOwner?.userId && session?.clientId == relationInsertionOwner?.clientId &&
                    session?.workspace?.id == draft.baseline.id &&
                    draft.isCurrent(history.workspace) && pendingNewNode == null && editingId == null && dragPreviews.isEmpty() &&
                    transformPreviews.isEmpty() &&
                    submissionQueue.isEmpty &&
                    !syncInProgress &&
                    pendingRecovery == null &&
                    pendingDraftRecovery == null && !pendingRecoveryBusy && !mediaImportBusy
            RelationInsertionDialog(draft, isCurrent = { insertionCurrent() }, onConfirm = { plan ->
                if (!insertionCurrent()) {
                    RelationInsertionApplyResult.Rejected
                } else if (executeAwaited(plan.operation)) {
                    if (session?.userId == insertionOwner?.userId && session?.clientId == insertionOwner?.clientId &&
                        session?.workspace?.id == draft.baseline.id && !workspaceSwitchInProgress) {
                        selectedRelationId = null
                        selectedIds = setOf(plan.node.id)
                        RelationInsertionApplyResult.Queued
                    } else RelationInsertionApplyResult.Unconfirmed
                } else {
                    RelationInsertionApplyResult.Unconfirmed
                }
            }, onDismiss = {
                relationInsertion = null
                relationInsertionOwner = null
            }, onReviewPending = { insertionOwner?.let { openOriginalSubmissionReviewFor(it) } })
        }

        if ((showAiUnderstanding || showAiDiagram) && !connectionFailed && !workspaceSwitchInProgress) {
            val opened = remember(draftReviewScopeId) { session }
            val snapshot = remember(draftReviewScopeId) { history.workspace }
            if (opened != null) {
                fun diagramCurrent(): Boolean =
                    showAiDiagram && !connectionFailed && !workspaceSwitchInProgress &&
                        session?.userId == opened.userId && session?.clientId == opened.clientId &&
                        session?.workspace?.id == opened.workspace.id && session?.workspaceVersion == opened.workspaceVersion &&
                        session?.canEditContent == true && history.workspace == snapshot && submissionQueue.isEmpty &&
                        !syncInProgress && pendingRecovery == null && pendingDraftRecovery == null && !pendingRecoveryBusy &&
                        !mediaImportBusy

                suspend fun diagramFresh(): Boolean {
                    if (!diagramCurrent()) throw AiProbePreflightException(AiProbeFailure.WorkspaceScopeChanged)
                    val fresh =
                        try {
                            repository.refresh(opened)
                        } catch (
                            cancelled: CancellationException,
                        ) {
                            throw cancelled
                        } catch (failure: Exception) {
                            throw AiProbePreflightException(
                                AiProbeFailure.WorkspaceBackend,
                                (failure as? BackendHttpException)?.status?.value,
                            )
                        }
                    if (!diagramCurrent()) throw AiProbePreflightException(AiProbeFailure.WorkspaceScopeChanged)
                    if (!fresh.canEditContent) throw AiProbePreflightException(AiProbeFailure.WorkspaceScopeChanged)
                    if (fresh.workspaceVersion !=
                        opened.workspaceVersion
                    ) {
                        throw AiProbePreflightException(AiProbeFailure.WorkspaceVersionChanged)
                    }
                    if (fresh.workspace != snapshot) throw AiProbePreflightException(AiProbeFailure.WorkspaceSnapshotChanged)
                    return true
                }
                if (showAiDiagram) {
                    AiDiagramToolDialog(
                        snapshot,
                        selectedIds,
                        previewBackupRuntime = draftBackupRuntime,
                        supportsRelationGeometry = repository.supportsRelationGeometry,
                        validateScope = { diagramFresh() },
                        isSessionCurrent = { diagramCurrent() },
                        onApply = { proposal ->
                            if (!diagramCurrent()) {
                                AiDiagramApplyOutcome.Rejected
                            } else {
                                val fresh = withTimeout(15_000) { repository.refresh(opened) }
                                val live = session
                                if (!diagramCurrent() || live == null) {
                                    AiDiagramApplyOutcome.Rejected
                                } else {
                                    when (val review = reviewAiDiagramApply(proposal, snapshot, history.workspace, opened, live, fresh)) {
                                        is AiDiagramApplyReview.Ready -> {
                                            if (executeAwaited(
                                                    review.operation,
                                                )
                                            ) {
                                                AiDiagramApplyOutcome.Queued
                                            } else {
                                                AiDiagramApplyOutcome.Unconfirmed
                                            }
                                        }

                                        is AiDiagramApplyReview.Rejected -> {
                                            AiDiagramApplyOutcome.Rejected
                                        }
                                    }
                                }
                            }
                        },
                        onDismiss = { showAiDiagram = false },
                        onReviewOriginalSubmission = {
                            openOriginalSubmissionReviewFor(opened)
                        },
                        initialChangesExpanded = PanelSection.AiChanges.token !in collapsedPanelSections,
                        onChangesExpandedChange = { expanded ->
                            val next = if (expanded) collapsedPanelSections - PanelSection.AiChanges.token else collapsedPanelSections + PanelSection.AiChanges.token
                            collapsedPanelSections = next; uiPreferences.collapsedPanelSections = next
                        },
                    )
                } else {
                    AiUnderstandingDialog(
                        snapshot,
                        selectedIds,
                        viewport,
                        CanvasSize(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
                        validateScope = {
                            fun checkCurrent() {
                                if (latestDraftReviewScopeId != draftReviewScopeId || latestSession?.userId != opened.userId ||
                                    latestSession?.clientId != opened.clientId || latestSession?.workspace?.id != opened.workspace.id
                                ) {
                                    throw AiProbePreflightException(AiProbeFailure.WorkspaceScopeChanged)
                                }
                                if (latestSession?.workspaceVersion != opened.workspaceVersion) {
                                    throw AiProbePreflightException(AiProbeFailure.WorkspaceVersionChanged)
                                }
                            }
                            checkCurrent()
                            val fresh = repository.refresh(opened)
                            checkCurrent()
                            if (fresh.workspaceVersion != opened.workspaceVersion) {
                                throw AiProbePreflightException(AiProbeFailure.WorkspaceVersionChanged)
                            }
                            if (fresh.workspace != snapshot) {
                                throw AiProbePreflightException(AiProbeFailure.WorkspaceSnapshotChanged)
                            }
                            true
                        },
                        onDismiss = { showAiUnderstanding = false },
                        onTools =
                            if (opened.canEditContent && submissionQueue.isEmpty && pendingRecovery == null &&
                                pendingDraftRecovery == null
                            ) {
                                ({ showAiDiagram = true })
                            } else {
                                null
                            },
                    )
                }
            }
        }
    }

    // Clipboard, sequence, export, pen, recovery and sync dialogs.
    val workspaceSessionDialogLayer: @Composable BoxScope.() -> Unit = {
        pendingClipboardPaste?.let { draft ->
            val canRetry = draft.canRetry(session, history.workspace,
                !connectionFailed && !workspaceSwitchInProgress && !syncInProgress && !mediaImportBusy &&
                    pendingRecovery == null && pendingDraftRecovery == null &&
                    (repository.supportsSequenceDiagrams || draft.payload.sequenceDiagrams.isEmpty()) &&
                    selectionMediaAvailable(draft.payload, session?.workspace?.id, workspaceAssets))
            ClipboardPasteRetryDialog(draft, canRetry, onRetry = {
                if (canRetry && draft.canRetry(session, history.workspace, !connectionFailed && !workspaceSwitchInProgress) &&
                    executeAwaited(draft.insertion.operation)) {
                    selectedIds = draft.insertion.selectedIds
                    selectedRelationId = null
                    editingId = null
                    pendingClipboardPaste = null
                    true
                } else false
            }, onDismiss = { pendingClipboardPaste = null })
        }
        if (showSequenceCreation && session?.canEditContent == true && repository.supportsSequenceDiagrams && !connectionFailed &&
            !workspaceSwitchInProgress
        ) {
            val sequenceOwner = checkNotNull(session)
            SequenceCreationDialog(
                sequenceOwner,
                history.workspace,
                viewport.screenToWorld(
                    Vec2(
                        canvasSize.width / 2f,
                        canvasSize.height / 2f,
                    ),
                ),
                editingContainerId = sequenceEditTarget,
                sourceBackupRuntime = draftBackupRuntime,
                sourceImportRuntime = draftImportRuntime,
                maximumAtomicOperations = repository.maximumAtomicOperations,
                submissionOperationCount = repository::submissionOperationCount,
                readLive = {
                    PenCanvasLive(
                        session,
                        history.workspace,
                        showSequenceCreation && !connectionFailed && !workspaceSwitchInProgress && !draftPublicationBusy &&
                            submissionQueue.isEmpty && pendingRecovery == null && pendingDraftRecovery == null && !syncInProgress &&
                            !mediaImportBusy,
                    )
                },
                commit = { operation, target ->
                    if (executeAwaited(operation)) {
                        selectedIds = setOf(target)
                        selectedRelationId = null
                        history.workspace.objects[target]?.transform?.let { transform ->
                            viewport =
                                viewport.fit(
                                    transform.position,
                                    transform.position + Vec2(transform.size.width, transform.size.height),
                                    CanvasSize(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
                                )
                        }
                        true
                    } else {
                        false
                    }
                },
                onDismiss = { showSequenceCreation = false; sequenceEditTarget = null },
                onReviewOriginalSubmission = { openOriginalSubmissionReviewFor(sequenceOwner) },
            )
        }
        if (showCanvasExport && session != null && !connectionFailed && !workspaceSwitchInProgress) {
            val exportOwner = remember { checkNotNull(session) }
            val exportEpoch = remember { draftReviewScopeId }
            val exportSelection = remember { selectedIds.toSet() }
            val exportBackground = remember { canvasBackgroundToken }
            val exportCapture = remember { runCatching { CanvasExportCapture(exportOwner, history.workspace, exportEpoch) }.getOrNull() }
            if (exportCapture != null) {
                CanvasExportDialog(exportCapture, exportSelection, exportEpoch, configuredCanvasExportRuntime, mediaImportRuntime,
                    exportBackground, readLive = {
                        CanvasExportLive(session, history.workspace, draftReviewScopeId,
                            showCanvasExport && !connectionFailed && !workspaceSwitchInProgress && !mediaImportBusy &&
                                !syncInProgress && submissionQueue.isEmpty && pendingRecovery == null && pendingDraftRecovery == null &&
                                !pendingRecoveryBusy && !pendingRecoveryChecking)
                    }, onDismiss = { showCanvasExport = false })
            } else {
                LaunchedEffect(Unit) { statusMessage = Strings.canvasExport.invalid(); showCanvasExport = false }
            }
        }

        if (showPenDraft && session?.canEditContent == true && !connectionFailed && !workspaceSwitchInProgress) {
            val penOwner = checkNotNull(session)
            PenCanvasDialog(
                penOwner,
                history.workspace,
                viewport.screenToWorld(Vec2(canvasSize.width / 2f, canvasSize.height / 2f)),
                selectedIds,
                repository.supportsVectorPaths,
                readLive = {
                    PenCanvasLive(
                        session,
                        history.workspace,
                        showPenDraft && !connectionFailed && !workspaceSwitchInProgress && !draftPublicationBusy &&
                            !syncInProgress && !mediaImportBusy && submissionQueue.isEmpty && pendingRecovery == null && pendingDraftRecovery == null,
                    )
                },
                commit = { operation, target ->
                    if (executeAwaited(operation)) {
                        selectedIds = setOf(target)
                        selectedRelationId = null
                        true
                    } else {
                        false
                    }
                },
                onDismiss = { showPenDraft = false },
                onReviewOriginalSubmission = { openOriginalSubmissionReviewFor(penOwner) },
            )
        }
        if (showOriginalSubmissionReview) {
            OriginalSubmissionReviewDialog(pendingRecovery, pendingDraftRecovery,
                busy = pendingRecoveryBusy || pendingRecoveryChecking || !submissionQueue.isEmpty || syncInProgress,
                enabled = session != null && !connectionFailed && !workspaceSwitchInProgress,
                message = pendingReceiptMessage ?: statusMessage,
                onReadLocal = { pendingRecoveryRevision++ },
                onReadReceipt = { inspectPendingReceipt(false) },
                onReviewDraft = { showOriginalSubmissionReview = false; reviewPendingDraft() },
                onDismiss = { showOriginalSubmissionReview = false })
        }
        if (showStoppedRecovery && !connectionFailed && !workspaceSwitchInProgress) {
            val opened = session
            val ownerScope = draftReviewScopeId
            if (opened != null) {
                StoppedSubmissionDialog(
                    entries = stoppedRecovery,
                    canPublish = {
                        showStoppedRecovery && latestDraftReviewScopeId == ownerScope && !connectionFailed && !workspaceSwitchInProgress &&
                            latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                            latestSession?.workspace?.id == opened.workspace.id
                    },
                    inspect = { repository.inspectStoppedReceipt(opened, it) },
                    verify = { repository.verifyStoppedSubmission(opened, it) },
                    saveEvidence =
                        if (repository.supportsAtomicStoppedEvidence) {
                            (
                                {
                                    repository.saveStoppedSubmissionEvidence(
                                        opened,
                                        it,
                                    )
                                }
                            )
                        } else {
                            null
                        },
                    onEvidenceSaved = { stoppedRecoveryRevision++ },
                    onReload = { stoppedRecoveryRevision++ },
                    onDismiss = { showStoppedRecovery = false },
                )
            }
        }
        if (showDraftImport && !connectionFailed && !workspaceSwitchInProgress) {
            val opened = session
            if (opened != null) {
                WorkspaceDraftImportDialog(
                    onInspect = { content ->
                        fun stillCurrent(): Boolean =
                            latestDraftImportAllowed && latestDraftReviewScopeId == draftReviewScopeId &&
                                latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                                latestSession?.workspace?.id == opened.workspace.id
                        try {
                            inspectWorkspaceDraftBackup(content, opened, ::stillCurrent) { repository.refresh(it) }
                        } catch (error: Exception) {
                            if (stillCurrent() && (error as? BackendHttpException)?.isWorkspaceAccessLoss == true) connectionFailed = true
                            throw error
                        }
                    },
                    onSelectJson =
                        if (draftImportRuntime.selectJson != null) {
                            (
                                {
                                    selectWorkspaceDraftBackup(draftImportRuntime) {
                                        latestDraftImportAllowed && latestDraftReviewScopeId == draftReviewScopeId &&
                                            latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                                            latestSession?.workspace?.id == opened.workspace.id
                                    }
                                }
                            )
                        } else {
                            null
                        },
                    onCheckMerge = { plan, choices ->
                        fun stillCurrent(): Boolean =
                            latestDraftImportAllowed && latestDraftReviewScopeId == draftReviewScopeId &&
                                latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                                latestSession?.workspace?.id == opened.workspace.id

                        suspend fun <T> read(block: suspend () -> T): T =
                            try {
                                block()
                            } catch (error: Exception) {
                                if (stillCurrent() &&
                                    (error as? BackendHttpException)?.isWorkspaceAccessLoss == true
                                ) {
                                    connectionFailed = true
                                }
                                throw error
                            }
                        checkDraftMergeProposal(
                            plan,
                            choices,
                            opened,
                            ::stillCurrent,
                            refresh = { read { repository.refresh(it) } },
                            pendingChange = { read { repository.pendingChange(it) } },
                            pendingDraft = { read { repository.pendingDraft(it) } },
                            getAsset = {
                                owner,
                                id,
                                ->
                                read { repository.getAsset(owner, id) }
                            },
                        )
                    },
                    onReloadReview = { review, current ->
                        val allowed =
                            latestDraftImportAllowed && latestDraftReviewScopeId == draftReviewScopeId &&
                                latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                                latestSession?.workspace?.id == opened.workspace.id
                        if (allowed) {
                            refreshDraftMergeReview(review, current, opened)
                        } else {
                            showDraftImport = false
                            review
                        }
                    },
                    onDismiss = { showDraftImport = false },
                )
            }
        }

        val reviewOwner = draftReviewOwner
        val reviewed = draftReview
        if (!showDraftImport && reviewed != null && reviewOwner != null && !connectionFailed &&
            session?.userId == reviewOwner.userId && session?.clientId == reviewOwner.clientId &&
            session?.workspace?.id == reviewOwner.workspace.id && pendingDraftRecovery?.id == reviewed.draftId
        ) {
            WorkspaceDraftReviewDialog(
                reviewed,
                pendingRecoveryBusy,
                draftReviewMessage,
                onCopyBackup = { reviewPendingDraft(copyBackup = true) },
                onSaveBackup = if (draftBackupRuntime.chooseDestination != null) ({ reviewPendingDraft(saveBackup = true) }) else null,
                saveChoosesFolder = draftBackupRuntime.choosesFolder,
                saveUsesBrowserDownload = draftBackupRuntime.usesBrowserDownload,
                onDismiss = {
                    draftReview = null
                    draftReviewOwner = null
                    draftReviewMessage = null
                },
            )
        }

        if (showLocalSync && syncServerRepository != null) {
            val opened = session
            val ownerScope = draftReviewScopeId
            if (opened != null) LocalWorkspaceSyncDialog(repository, opened, syncServerRepository,
                backupRuntime = draftBackupRuntime,
                canContinue = {
                    showLocalSync && latestDraftReviewScopeId == ownerScope && !connectionFailed && !workspaceSwitchInProgress &&
                        latestSession?.userId == opened.userId && latestSession?.clientId == opened.clientId &&
                        latestSession?.workspace?.id == opened.workspace.id
                }, onApply = { snapshot, operation, verification, materialized ->
                    check(repository.isLocalOnly && latestDraftReviewScopeId == ownerScope && storageModeChangeAllowed())
                    val before = latestSyncApplyHistory
                    check(before.workspace == snapshot.local.workspace)
                    val next = before.execute(operation)
                    check(next.succeeded)
                    draftPublicationBusy = true
                    try {
                        val rebase = snapshot.rebaseProposal
                        if (materialized != null) check(materialized.reviewed == snapshot && materialized.localTarget == operation.after)
                        else if (rebase != null) cg.creamgod.boarderless.data.validateLocalSyncTargetAssets(repository, snapshot.local, rebase.target)
                        else cg.creamgod.boarderless.data.validateLocalSyncAssets(repository, snapshot)
                        check(latestDraftReviewScopeId == ownerScope && latestSyncApplyHistory == before)
                        val store = requireNotNull(repository.localSyncStore)
                        val applied = if (rebase != null && materialized != null) store.applyMaterializedSyncRebaseProposal(materialized, operation, requireNotNull(verification))
                            else if (rebase != null) store.applySyncRebaseProposal(snapshot.local, rebase.id, operation, requireNotNull(verification))
                            else if (materialized != null) store.applyMaterializedSyncProposal(materialized, operation)
                            else store.applySyncProposal(snapshot.local, requireNotNull(snapshot.proposal).id, operation)
                        check(applied.snapshot.local.workspace == next.history.workspace)
                        if (latestDraftReviewScopeId == ownerScope && latestSyncApplyHistory == before) {
                            history = next.history
                            session = applied.snapshot.local
                            selectedIds = selectedIds.intersect(history.workspace.objects.keys)
                            if (selectedRelationId !in history.workspace.relations) selectedRelationId = null
                            workspaceSummaries = workspaceSummaries.map {
                                if (it.id == history.workspace.id) it.copy(title = history.workspace.title, workspaceVersion = history.workspace.version) else it
                            }
                            statusMessage = if (rebase != null) Strings.localSync.rebaseApplied() else Strings.localSync.appliedLocal()
                        }
                        applied
                    } finally { draftPublicationBusy = false }
                }, onDismiss = { showLocalSync = false })
        }
    }

    // Preferences and the command palette.
    val workspacePreferencesLayer: @Composable BoxScope.() -> Unit = {
        if (showPreferences) {
            val preferenceOnlineStatus = when {
                repository.isLocalOnly -> Strings.preferences.onlineUnused()
                session == null -> Strings.preferences.onlineWaiting()
                connectionFailed -> Strings.preferences.onlineOffline()
                realtimeOwner != null && realtimeStatus == BackendRealtimeStatus.Live -> Strings.preferences.onlineRealtime()
                else -> Strings.preferences.onlineConnected()
            }
            val localStorageStatus = if (repository.isLocalOnly) Strings.preferences.localActive() else Strings.preferences.localDrafts()
            val onlineStorageStatus = when {
                repository.isLocalOnly -> Strings.preferences.onlineUnused()
                connectionFailed -> Strings.preferences.onlineOffline()
                session != null -> Strings.preferences.onlineConnected()
                else -> Strings.preferences.onlineWaiting()
            }
            PreferencesDialog(
                languagePreference = languagePreference,
                themePreference = themePreference,
                onThemePreferenceChange = onThemePreferenceChange,
                languages = Localization.languages,
                onLanguagePreferenceChange = onLanguagePreferenceChange,
                onlineStatus = preferenceOnlineStatus,
                storageMode = workspaceStorageMode ?: if (repository.isLocalOnly) cg.creamgod.boarderless.data.WorkspaceStorageMode.Local else cg.creamgod.boarderless.data.WorkspaceStorageMode.Server,
                localStorageStatus = localStorageStatus,
                onlineStorageStatus = onlineStorageStatus,
                savedStatus = statusMessage.ifBlank { Strings.preferences.noPendingChanges() },
                pendingSaveCount = submissionQueue.size,
                appVersion = AppVersion,
                defaultNodeTextPlacement = defaultNodeTextPlacement,
                defaultCanvasBackground = defaultCanvasBackground,
                defaultCanvasGridStyle = defaultCanvasGridStyle,
                defaultNodeShape = defaultNodeShape,
                defaultNodeLayout = defaultNodeLayout,
                keyboardShortcuts = keyboardShortcuts,
                scrollZoomSensitivity = scrollZoomSensitivity,
                canvasPanSensitivity = canvasPanSensitivity,
                exportMaxDimension = exportMaxDimension,
                exportMaxPixels = exportMaxPixels,
                onDefaultNodeTextPlacementChange = { value ->
                    runCatching { uiPreferences.defaultNodeTextPlacement = value }
                        .onSuccess { defaultNodeTextPlacement = value }
                },
                onDefaultCanvasBackgroundChange = { value ->
                    runCatching { uiPreferences.defaultCanvasBackground = value }
                        .onSuccess { defaultCanvasBackground = value }
                },
                onDefaultCanvasGridStyleChange = { value ->
                    runCatching { uiPreferences.defaultCanvasGridStyle = value }
                        .onSuccess { defaultCanvasGridStyle = value }
                },
                onDefaultNodeShapeChange = { value ->
                    runCatching { uiPreferences.defaultNodeShape = value }
                        .onSuccess { defaultNodeShape = value }
                },
                onDefaultNodeLayoutChange = { value ->
                    runCatching { uiPreferences.defaultNodeLayout = value }
                        .onSuccess { defaultNodeLayout = value }
                },
                onKeyboardShortcutChange = { action, shortcut ->
                    val conflict = shortcut != null && keyboardShortcuts.any { (otherAction, current) ->
                        otherAction != action && (current == shortcut ||
                            (otherAction == KeyboardShortcutAction.Delete &&
                                current == KeyboardShortcutPreferences.defaults[KeyboardShortcutAction.Delete] &&
                                action != KeyboardShortcutAction.Delete && shortcut.keyCode == Key.Backspace.keyCode))
                    }
                    if (conflict) false else runCatching {
                        keyboardShortcutPreferences.set(action, shortcut)
                        keyboardShortcuts = keyboardShortcuts + (action to shortcut)
                    }.isSuccess
                },
                onResetKeyboardShortcuts = {
                    keyboardShortcutPreferences.reset()
                    keyboardShortcuts = KeyboardShortcutAction.entries.associateWith(keyboardShortcutPreferences::get)
                },
                onScrollZoomSensitivityChange = { value ->
                    runCatching { uiPreferences.scrollZoomSensitivity = value }
                        .onSuccess { scrollZoomSensitivity = value }
                },
                onCanvasPanSensitivityChange = { value ->
                    runCatching { uiPreferences.canvasPanSensitivity = value }
                        .onSuccess { canvasPanSensitivity = value }
                },
                onExportMaxDimensionChange = { value ->
                    runCatching { uiPreferences.exportMaxDimension = value }
                        .onSuccess { exportMaxDimension = value }
                },
                onExportMaxPixelsChange = { value ->
                    runCatching { uiPreferences.exportMaxPixels = value }
                        .onSuccess { exportMaxPixels = value }
                },
                onDismiss = { showPreferences = false },
            )
        }
        if (showCommandPalette) {
            CommandPalette(
                query = commandPaletteQuery,
                entries = commandPaletteEntries,
                compact = compactLayout,
                onQueryChange = { commandPaletteQuery = it },
                onInvoke = ::invokePaletteEntry,
                onDismiss = {
                    showCommandPalette = false
                    commandPaletteQuery = ""
                    focusManager.clearFocus()
                    canvasFocusRequester.requestFocus()
                },
            )
        }
    }

    CompositionLocalProvider(LocalGlassHazeState provides glassHazeState) {
    WorkspaceCanvasSurface(
        modifier =
            Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .onKeyEvent { event ->
                    val command = event.isMetaPressed || event.isCtrlPressed
                    // Bubble only: focused text fields process editing before canvas shortcuts.
                    // The focus guard also protects keys a field intentionally leaves unhandled.
                    if (draftReviewVisible || editingId != null || inspectorTextEditing || workspaceFormEditing ||
                        (showComponentLibrary && (componentLibraryFocused || giphyTextEditing))
                    ) {
                        return@onKeyEvent false
                    }
                    if (brushMode) {
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                            brushMode = false
                            selectedIds = brushUi.lastObjectId?.takeIf { history.workspace.objectById(it) != null }?.let(::setOf).orEmpty()
                        }
                        return@onKeyEvent true
                    }
                    if (event.type == KeyEventType.KeyDown && shortcutMatches(KeyboardShortcutAction.CommandPalette, event)) {
                        toggleCommandPalette()
                        return@onKeyEvent true
                    }
                    if (
                        event.type != KeyEventType.KeyDown || editingId != null || inspectorTextEditing ||
                        workspaceFormEditing ||
                        showCommandPalette
                    ) {
                        return@onKeyEvent false
                    }
                    when {
                        shortcutMatches(KeyboardShortcutAction.NewNode, event) -> {
                            addTextNodeAtCenter()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Search, event) -> {
                            openCanvasSearch()
                            true
                        }

                        !command && event.key == Key.F -> {
                            fitContent()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Redo, event) -> {
                            redo()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Undo, event) -> {
                            undo()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.SelectAll, event) -> {
                            selectAllObjects()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Copy, event) -> {
                            copySelection()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Cut, event) -> {
                            cutSelection()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Paste, event) -> {
                            pasteFromClipboard()
                            true
                        }

                        shortcutMatches(KeyboardShortcutAction.Duplicate, event) -> {
                            duplicateSelection()
                            true
                        }

                        command && event.key == Key.G && event.isShiftPressed -> {
                            (
                                selectedIds
                                    .singleOrNull()
                                    ?.let(history.workspace::objectById) as? GroupFrame
                            )?.let(::ungroup)
                            true
                        }

                        command && event.key == Key.G -> {
                            groupSelection()
                            true
                        }

                        !command && event.key == Key.Enter -> {
                            startEditingSelectedNode()
                        }

                        shortcutMatches(KeyboardShortcutAction.Delete, event) -> {
                            deleteSelection()
                            true
                        }

                        event.key == Key.DirectionLeft -> {
                            nudgeSelection(Vec2(if (event.isShiftPressed) -10f * density else -density, 0f))
                            true
                        }

                        event.key == Key.DirectionRight -> {
                            nudgeSelection(Vec2(if (event.isShiftPressed) 10f * density else density, 0f))
                            true
                        }

                        event.key == Key.DirectionUp -> {
                            nudgeSelection(Vec2(0f, if (event.isShiftPressed) -10f * density else -density))
                            true
                        }

                        event.key == Key.DirectionDown -> {
                            nudgeSelection(Vec2(0f, if (event.isShiftPressed) 10f * density else density))
                            true
                        }

                        event.key == Key.Escape -> {
                            if (multiSelectionMode) {
                                multiSelectionMode = false
                                selectedIds = emptySet()
                                selectedRelationId = null
                                dragPreviews = emptyMap()
                                transformPreviews = emptyMap()
                                alignmentGuides = AlignmentGuides()
                            } else if (areaSelectionMode) {
                                areaSelectionMode = false
                                marquee = null
                            } else if (showCommandPalette) {
                                showCommandPalette = false
                                commandPaletteQuery = ""
                            } else if (showCompactMenu) {
                                showCompactMenu = false
                            } else if (showWorkspaceSwitcher) {
                                showWorkspaceSwitcher = false
                                workspaceDeleteArmed = false
                            } else if (showMembersPanel) {
                                showMembersPanel = false
                                memberRemoveArmed = null
                            } else if (showComponentLibrary) {
                                showComponentLibrary = false
                                libraryDragPreview = null
                            } else if (showSchemeLibrary) {
                                showSchemeLibrary = false
                            } else if (showLayersPanel) {
                                showLayersPanel = false
                            } else if (showHistoryPanel) {
                                showHistoryPanel = false
                            } else {
                                selectedIds = emptySet()
                                selectedRelationId = null
                                editingId = null
                                dragPreviews = emptyMap()
                                transformPreviews = emptyMap()
                                alignmentGuides = AlignmentGuides()
                            }
                            true
                        }

                        else -> {
                            false
                        }
                    }
                }.focusRequester(canvasFocusRequester)
                .focusable(),
    ) {
        workspaceCanvasLayer()
        workspaceToolbarLayer()
        workspaceLibraryLayer()
        workspaceInspectorLayer()
        workspaceEditorDialogLayer()
        workspaceAiDialogLayer()
        workspaceSessionDialogLayer()
        workspacePreferencesLayer()
    }
    } // CompositionLocalProvider(LocalGlassHazeState)
}

@Composable
private fun CompactBottomSheetHeader(
    title: String,
    expanded: Boolean,
    width: Dp,
    density: Float,
    onExpandedChange: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val colors = BoarderLessTheme.colors
    Column(
        modifier =
            Modifier
                .width(width)
                .pointerInput(expanded, density) {
                    var dragY = 0f
                    detectDragGestures(
                        onDragStart = { dragY = 0f },
                        onDrag = { change, amount ->
                            change.consume()
                            dragY += amount.y
                        },
                        onDragEnd = {
                            onExpandedChange(compactSheetExpandedAfterDrag(expanded, dragY, density))
                        },
                    )
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .padding(top = 6.dp, bottom = 4.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .background(colors.contentMuted.copy(alpha = 0.45f), RoundedCornerShape(99.dp)),
        )
        Row(
            modifier =
                Modifier
                    .width(width)
                    .padding(start = 12.dp, end = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = title,
                modifier = Modifier.weight(1f),
                style =
                    TextStyle(
                        color = colors.contentText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
            )
            ShellButton(
                label = if (expanded) Strings.common.collapseProperties() else Strings.common.showProperties(),
                icon = if (expanded) ShellIcon.Back else ShellIcon.Forward,
                showLabel = false,
                onClick = { onExpandedChange(!expanded) },
            )
            ShellButton(
                label = Strings.common.close(), icon = ShellIcon.Close,
                showLabel = false, onClick = onClose,
            )
        }
    }
}

@Composable
private fun CollapsibleSectionHeader(
    label: String,
    collapsed: Boolean,
    width: Dp,
    onToggle: () -> Unit,
) {
    val colors = BoarderLessTheme.colors
    Row(
        modifier =
            Modifier
                .width(width)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.canvas.copy(alpha = 0.5f))
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics {
                    stateDescription = if (collapsed) Strings.common.collapsed() else Strings.common.expanded()
                }.padding(horizontal = 11.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = label,
            style =
                TextStyle(
                    color = colors.contentText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
        )
        BasicText(
            text = if (collapsed) "+" else "−",
            style = TextStyle(color = colors.contentMuted, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
private fun CanvasMiniMap(
    objects: Collection<CanvasObject>,
    viewport: Viewport,
    canvasSize: IntSize,
    modifier: Modifier = Modifier,
    onNavigate: (Vec2) -> Unit,
) {
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current.density
    val contentBounds = canvasObjectBounds(objects) ?: return
    val miniMapSize = CanvasSize(width = 180f * density, height = 112f * density)
    val projection =
        createMiniMapProjection(
            contentBounds = contentBounds,
            viewport = viewport,
            canvasSize = CanvasSize(canvasSize.width.toFloat(), canvasSize.height.toFloat()),
            miniMapSize = miniMapSize,
            padding = 8f * density,
        )

    GlassSurface(modifier = modifier) {
        Canvas(
            modifier =
                Modifier
                    .width(180.dp)
                    .height(112.dp)
                    .semantics {
                        contentDescription = Strings.a11y.canvasMinimapClickToCenter()
                        role = Role.Button
                        onClick(label = Strings.a11y.centerWorkspaceOnContent()) {
                            onNavigate(contentBounds.center)
                            true
                        }
                    }.pointerInput(projection) {
                        detectTapGestures { position ->
                            onNavigate(projection.miniMapToWorld(Vec2(position.x, position.y)))
                        }
                    },
        ) {
            drawRect(colors.canvas.copy(alpha = 0.56f))
            objects.sortedBy(CanvasObject::zIndex).forEach { canvasObject ->
                val bounds = canvasObjectBounds(listOf(canvasObject)) ?: return@forEach
                val topLeft = projection.worldToMiniMap(bounds.topLeft)
                val bottomRight = projection.worldToMiniMap(bounds.bottomRight)
                drawRect(
                    color = miniMapObjectColor(canvasObject, colors),
                    topLeft = Offset(topLeft.x, topLeft.y),
                    size =
                        Size(
                            width = (bottomRight.x - topLeft.x).coerceAtLeast(2f),
                            height = (bottomRight.y - topLeft.y).coerceAtLeast(2f),
                        ),
                )
            }
            val viewportTopLeft = projection.viewportRect.topLeft
            val viewportBottomRight = projection.viewportRect.bottomRight
            drawRect(
                color = colors.selection,
                topLeft = Offset(viewportTopLeft.x, viewportTopLeft.y),
                size =
                    Size(
                        width = (viewportBottomRight.x - viewportTopLeft.x).coerceAtLeast(2f),
                        height = (viewportBottomRight.y - viewportTopLeft.y).coerceAtLeast(2f),
                    ),
                style = Stroke(width = 2f * density),
            )
        }
    }
}

private fun miniMapObjectColor(
    canvasObject: CanvasObject,
    colors: BoarderLessColors,
) = if (canvasObject is GroupFrame) colors.accent.copy(alpha = 0.24f) else colors.contentText.copy(alpha = 0.58f)

@Composable
private fun RelationLabels(
    relations: Collection<Relation>,
    nodes: Map<CanvasObjectId, CanvasObject>,
    viewport: Viewport,
    density: Float,
    dragPreviews: Map<CanvasObjectId, Vec2>,
    transformPreviews: Map<CanvasObjectId, CanvasTransform>,
    selectedId: RelationId?,
    onLabelTarget: (RelationLabelDragTarget?) -> Unit,
    enabled: Boolean,
    onSelect: (RelationId) -> Unit,
) {
    if (relations.none { !it.label.isNullOrBlank() }) {
        SideEffect { onLabelTarget(null) }
        return
    }
    val colors = BoarderLessTheme.colors
    val style = TextStyle(color = colors.contentText, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    val measurer = rememberTextMeasurer()
    val measured = measureRelationLabels(relations, nodes, viewport, density, dragPreviews, transformPreviews, measurer, style)
    val selectedTarget = selectedId?.let { id -> measured[id]?.let {
        RelationLabelDragTarget(id, it.position + Vec2(it.size.width / 2f, it.size.height / 2f), it.size)
    } }
    SideEffect { onLabelTarget(selectedTarget) }
    measured.forEach { (id, label) ->
        RelationLabel(label.text, label.position, enabled) { onSelect(id) }
    }
}

@Composable
internal fun RelationLabel(
    label: String,
    topLeft: Vec2,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    val colors = BoarderLessTheme.colors
    BasicText(
        text = label,
        modifier =
            Modifier
                .offset {
                    IntOffset(
                        x = topLeft.x.roundToInt(),
                        y = topLeft.y.roundToInt(),
                    )
                }.widthIn(max = 240.dp)
                .clickable(enabled = enabled, role = Role.Button, onClick = onSelect)
                .background(colors.canvas.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                .border(1.dp, colors.contentBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 7.dp, vertical = 3.dp),
        style =
            TextStyle(
                color = colors.contentText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            ),
    )
}

@Composable
internal fun GroupFrameCard(
    group: GroupFrame,
    titleVisible: Boolean = true,
    viewport: Viewport,
    previewDelta: Vec2,
    selected: Boolean,
    dropTarget: Boolean,
    reduceMotion: Boolean,
    interactionEnabled: Boolean,
    mutationEnabled: Boolean,
    selectionOnly: Boolean,
    onAccessibilitySelect: () -> Unit,
    onKeyboardFocus: () -> Unit,
    onSelect: (Vec2, additive: Boolean) -> Unit,
    onDragPreview: (Vec2) -> Unit,
    onDragCancel: () -> Unit,
    onDragCommit: (Vec2) -> Unit,
) {
    val currentSelect by rememberUpdatedState(onSelect)
    val currentPreview by rememberUpdatedState(onDragPreview)
    val currentCommit by rememberUpdatedState(onDragCommit)
    val currentCancel by rememberUpdatedState(onDragCancel)
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current
    val screenPosition = viewport.worldToScreen(group.transform.position + previewDelta)
    val screenWidth = with(density) { (group.transform.size.width * viewport.zoom).toDp() }
    val screenHeight = with(density) { (group.transform.size.height * viewport.zoom).toDp() }
    // The frame lives in world space, so its corners and title scale with it instead of staying fixed
    // on screen (a fixed 20dp radius turns a zoomed-out frame into a pill).
    val shape = RoundedCornerShape((20f * viewport.zoom).coerceAtLeast(4f).dp)
    val titleScale = viewport.zoom.coerceIn(0.55f, 1.5f)
    val targetAlpha =
        when {
            dropTarget -> 0.26f
            selected -> 0.18f
            else -> 0.09f
        }
    val animatedAlpha by animateFloatAsState(targetValue = targetAlpha, label = "group-selection")
    val groupAlpha = if (reduceMotion) targetAlpha else animatedAlpha
    val groupColor =
        when (group.colorToken) {
            "lilac" -> colors.nodeLilac
            "amber" -> colors.nodeAmber
            "mint" -> colors.nodeMint
            else -> colors.selection
        }
    Box(
        modifier =
            Modifier
                .canvasObjectBounds(screenPosition, screenWidth, screenHeight)
                .graphicsLayer(rotationZ = group.transform.rotationDegrees)
                .clip(shape)
                .background(groupColor.copy(alpha = groupAlpha))
                .border(
                    width =
                        when {
                            dropTarget -> 3.dp
                            selected -> 2.dp
                            else -> 1.dp
                        },
                    color = groupColor.copy(alpha = if (selected || dropTarget) 0.95f else 0.55f),
                    shape = shape,
                ).semantics {
                    contentDescription = Strings.a11y.group(group.title)
                    this.selected = selected
                    stateDescription =
                        when {
                            group.locked -> Strings.common.locked()
                            dropTarget -> Strings.common.dropTarget()
                            !mutationEnabled -> Strings.common.readOnly()
                            else -> Strings.common.unlocked()
                        }
                    role = Role.Button
                    onClick(label = Strings.a11y.selectGroup()) {
                        onAccessibilitySelect()
                        true
                    }
                }.onFocusChanged { state ->
                    if (state.isFocused) onKeyboardFocus()
                }.focusable(enabled = interactionEnabled)
                .pointerInput(group.id, viewport.zoom, interactionEnabled, mutationEnabled, group.version, selectionOnly) {
                    if (interactionEnabled) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val additiveSelection = currentEvent.keyboardModifiers.isShiftPressed
                            down.consume()
                            var accumulated = Vec2.Zero
                            var moved = false
                            val motion =
                                ObjectSelectionGesture(
                                    selectionOnly,
                                    if (down.type ==
                                        PointerType.Touch
                                    ) {
                                        viewConfiguration.touchSlop
                                    } else {
                                        0f
                                    },
                                )
                            val completed =
                                drag(down.id) { change ->
                                    val dragAmount = change.positionChange()
                                    val shouldDrag = motion.move(Vec2(dragAmount.x, dragAmount.y))
                                    if (shouldDrag && !group.locked && mutationEnabled) {
                                        moved = true
                                        change.consume()
                                        accumulated =
                                            objectLocalDragToWorld(motion.displacement, group.transform.rotationDegrees, viewport.zoom)
                                        currentPreview(accumulated)
                                    }
                                }
                            when {
                                !completed -> currentCancel()
                                moved -> currentCommit(accumulated)
                                motion.canTap -> currentSelect(Vec2(down.position.x, down.position.y), additiveSelection)
                            }
                        }
                    }
                },
    ) {
        if (titleVisible) {
            BasicText(
                text = group.title,
                modifier =
                    Modifier.padding(
                        horizontal = (16f * viewport.zoom).coerceIn(4f, 24f).dp,
                        vertical = (10f * viewport.zoom).coerceIn(2f, 15f).dp,
                    ),
                style =
                    TextStyle(
                        color = groupColor,
                        fontSize = (12f * titleScale).sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun RelationCanvas(
    relations: Collection<Relation>,
    nodes: Map<CanvasObjectId, CanvasObject>,
    viewport: Viewport,
    density: Float,
    dragPreviews: Map<CanvasObjectId, Vec2>,
    transformPreviews: Map<CanvasObjectId, CanvasTransform>,
    selectedRelationId: RelationId?,
) {
    val colors = BoarderLessTheme.colors
    Canvas(modifier = Modifier.fillMaxSize()) {
        relations.forEach { relation ->
            val segment =
                relationSegment(
                    relation,
                    nodes,
                    viewport,
                    dragPreviews,
                    transformPreviews,
                ) ?: return@forEach
            val points = segment.points
            val start = points.first()
            val end = points.last()
            val color =
                when (relation.intent) {
                    "conflicts" -> colors.danger
                    "supports" -> colors.selection
                    else -> colors.contentMuted
                }
            if (relation.id == selectedRelationId) {
                points.zipWithNext().forEach { (segmentStart, segmentEnd) ->
                    drawLine(
                        color = colors.contentText.copy(alpha = 0.28f),
                        start = Offset(segmentStart.x, segmentStart.y),
                        end = Offset(segmentEnd.x, segmentEnd.y),
                        strokeWidth = 8f * density,
                        cap = StrokeCap.Round,
                    )
                }
            }
            points.zipWithNext().forEach { (segmentStart, segmentEnd) ->
                drawLine(
                    color = color,
                    start = Offset(segmentStart.x, segmentStart.y),
                    end = Offset(segmentEnd.x, segmentEnd.y),
                    strokeWidth = 2f * density,
                    cap = StrokeCap.Round,
                )
            }
            if (relation.direction == RelationDirection.Forward || relation.direction == RelationDirection.Both) {
                drawArrowHead(start = points[points.lastIndex - 1], end = end, color = color, density = density)
            }
            if (relation.direction == RelationDirection.Backward || relation.direction == RelationDirection.Both) {
                drawArrowHead(start = points[1], end = start, color = color, density = density)
            }
        }
    }
}

@Composable
private fun ConnectionDragPreviewCanvas(
    preview: ConnectionDragPreview,
    density: Float,
) {
    val colors = BoarderLessTheme.colors
    Canvas(modifier = Modifier.fillMaxSize()) {
        val color = if (preview.targetId == null) colors.contentMuted else colors.selection
        drawLine(
            color = color,
            start = Offset(preview.startScreen.x, preview.startScreen.y),
            end = Offset(preview.endScreen.x, preview.endScreen.y),
            strokeWidth = 2f * density,
        )
        drawArrowHead(preview.startScreen, preview.endScreen, color, density)
        drawCircle(
            color = color.copy(alpha = 0.2f),
            radius = 12f * density,
            center = Offset(preview.endScreen.x, preview.endScreen.y),
        )
    }
}


internal fun calculateAlignmentSnap(
    movingTransform: CanvasTransform,
    otherTransforms: List<CanvasTransform>,
    rawDelta: Vec2,
    threshold: Float,
): AlignmentSnapResult {
    if (otherTransforms.isEmpty()) return AlignmentSnapResult(rawDelta)

    val movingLeft = movingTransform.position.x + rawDelta.x
    val movingTop = movingTransform.position.y + rawDelta.y
    val movingXAnchors =
        listOf(
            movingLeft,
            movingLeft + movingTransform.size.width / 2f,
            movingLeft + movingTransform.size.width,
        )
    val movingYAnchors =
        listOf(
            movingTop,
            movingTop + movingTransform.size.height / 2f,
            movingTop + movingTransform.size.height,
        )
    val targetXAnchors =
        otherTransforms.flatMap { transform ->
            listOf(
                transform.position.x,
                transform.position.x + transform.size.width / 2f,
                transform.position.x + transform.size.width,
            )
        }
    val targetYAnchors =
        otherTransforms.flatMap { transform ->
            listOf(
                transform.position.y,
                transform.position.y + transform.size.height / 2f,
                transform.position.y + transform.size.height,
            )
        }

    val xMatch = closestAlignment(movingXAnchors, targetXAnchors, threshold)
    val yMatch = closestAlignment(movingYAnchors, targetYAnchors, threshold)
    return AlignmentSnapResult(
        delta =
            Vec2(
                x = rawDelta.x + (xMatch?.first ?: 0f),
                y = rawDelta.y + (yMatch?.first ?: 0f),
            ),
        verticalWorldX = xMatch?.second,
        horizontalWorldY = yMatch?.second,
    )
}

internal fun descendantObjectIds(
    workspace: Workspace,
    rootIds: Set<CanvasObjectId>,
): Set<CanvasObjectId> {
    if (rootIds.isEmpty()) return emptySet()
    val descendants = mutableSetOf<CanvasObjectId>()
    var frontier = rootIds
    while (frontier.isNotEmpty()) {
        val children =
            workspace.objects.values
                .filter { it.parentId in frontier && it.id !in descendants && it.id !in rootIds }
                .mapTo(mutableSetOf()) { it.id }
        if (children.isEmpty()) break
        descendants += children
        frontier = children
    }
    return descendants
}

internal fun movableSelectionObjectIds(
    workspace: Workspace,
    selectedIds: Set<CanvasObjectId>,
): Set<CanvasObjectId> {
    val selectedGroups =
        selectedIds.mapNotNull { id ->
            (workspace.objectById(id) as? GroupFrame)?.let { group ->
                setOf(group.id) + descendantObjectIds(workspace, setOf(group.id))
            }
        }
    val blockedGroupTrees =
        selectedGroups
            .filter { tree -> tree.any { workspace.objectById(it)?.locked != false } }
            .flatten()
            .toSet()
    val movableGroupTrees =
        selectedGroups
            .filterNot { tree -> tree.any { workspace.objectById(it)?.locked != false } }
            .flatten()
            .toSet()
    val movableDirectObjects =
        selectedIds.filterTo(mutableSetOf()) { id ->
            val canvasObject = workspace.objectById(id)
            canvasObject != null && canvasObject !is GroupFrame && !canvasObject.locked
        }
    return (movableGroupTrees + movableDirectObjects) - blockedGroupTrees
}

internal fun isLibraryDropOnCanvas(
    screenPosition: Vec2,
    canvasSize: CanvasSize,
    density: Float,
): Boolean {
    val libraryEdge = 312f * density
    val toolbarEdge = 106f * density
    val statusEdge = 58f * density
    return screenPosition.x >= libraryEdge &&
        screenPosition.x <= canvasSize.width &&
        screenPosition.y >= toolbarEdge &&
        screenPosition.y <= canvasSize.height - statusEdge
}

private fun closestAlignment(
    movingAnchors: List<Float>,
    targetAnchors: List<Float>,
    threshold: Float,
): Pair<Float, Float>? {
    var best: Pair<Float, Float>? = null
    movingAnchors.forEach { moving ->
        targetAnchors.forEach { target ->
            val correction = target - moving
            if (abs(correction) <= threshold && (best == null || abs(correction) < abs(best!!.first))) {
                best = correction to target
            }
        }
    }
    return best
}

@Composable
private fun AlignmentGuideCanvas(
    guides: AlignmentGuides,
    viewport: Viewport,
    density: Float,
) {
    if (guides.verticalWorldX == null && guides.horizontalWorldY == null) return
    val colors = BoarderLessTheme.colors
    Canvas(modifier = Modifier.fillMaxSize()) {
        guides.verticalWorldX?.let { worldX ->
            val screenX = viewport.worldToScreen(Vec2(worldX, 0f)).x
            drawLine(
                color = colors.selection.copy(alpha = 0.78f),
                start = Offset(screenX, 0f),
                end = Offset(screenX, size.height),
                strokeWidth = 1.25f * density,
            )
        }
        guides.horizontalWorldY?.let { worldY ->
            val screenY = viewport.worldToScreen(Vec2(0f, worldY)).y
            drawLine(
                color = colors.selection.copy(alpha = 0.78f),
                start = Offset(0f, screenY),
                end = Offset(size.width, screenY),
                strokeWidth = 1.25f * density,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArrowHead(
    start: Vec2,
    end: Vec2,
    color: androidx.compose.ui.graphics.Color,
    density: Float,
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val length = sqrt(dx * dx + dy * dy)
    if (length < 1f) return
    val unitX = dx / length
    val unitY = dy / length
    val arrowLength = 12f * density
    val halfWidth = 5f * density
    val baseX = end.x - unitX * arrowLength
    val baseY = end.y - unitY * arrowLength
    val perpendicularX = -unitY
    val perpendicularY = unitX
    drawLine(
        color = color,
        start = Offset(end.x, end.y),
        end = Offset(baseX + perpendicularX * halfWidth, baseY + perpendicularY * halfWidth),
        strokeWidth = 2f * density,
    )
    drawLine(
        color = color,
        start = Offset(end.x, end.y),
        end = Offset(baseX - perpendicularX * halfWidth, baseY - perpendicularY * halfWidth),
        strokeWidth = 2f * density,
    )
}

@Composable
private fun GridCanvas(
    viewport: Viewport,
    density: Float,
    scrollZoomSensitivity: Float,
    canvasPanSensitivity: Float,
    showGrid: Boolean,
    gridColor: Color,
    gridPattern: String,
    marquee: Marquee?,
    areaSelectionMode: Boolean,
    onViewportChange: (Viewport) -> Unit,
    onTap: (Vec2) -> Unit,
    onDoubleTap: (Vec2) -> Unit,
    onMarqueeChange: (start: Vec2, end: Vec2) -> Unit,
    onMarqueeCancel: () -> Unit,
    onMarqueeCommit: (start: Vec2, end: Vec2, additive: Boolean) -> Unit,
    lineDragEnabled: Boolean = false,
    onLineBegin: (Vec2) -> String? = { null },
    onLineMove: (String, Vec2) -> Unit = { _, _ -> },
    onLineEnd: (String) -> Unit = {},
    onLineCancel: (String) -> Unit = {},
) {
    val colors = BoarderLessTheme.colors
    val currentViewport by rememberUpdatedState(viewport)
    val currentPan by rememberUpdatedState(onViewportChange)
    val currentTap by rememberUpdatedState(onTap)
    val currentDoubleTap by rememberUpdatedState(onDoubleTap)
    val currentMarqueeChange by rememberUpdatedState(onMarqueeChange)
    val currentMarqueeCancel by rememberUpdatedState(onMarqueeCancel)
    val currentMarqueeCommit by rememberUpdatedState(onMarqueeCommit)
    Canvas(
        modifier =
            Modifier
                .fillMaxSize()
                .relationLineDrag(lineDragEnabled, onLineBegin, onLineMove, onLineEnd, onLineCancel)
                .pointerInput(scrollZoomSensitivity) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val change = event.changes.firstOrNull() ?: continue
                                if (change.scrollDelta.y == 0f) continue
                                val zoomStep = 0.1f * scrollZoomSensitivity
                                val factor = if (change.scrollDelta.y > 0f) 1f - zoomStep else 1f + zoomStep
                                currentPan(
                                    currentViewport.zoomAt(
                                        screenPoint = Vec2(change.position.x, change.position.y),
                                        factor = factor,
                                    ),
                                )
                                change.consume()
                            }
                        }
                    }
                }.pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { currentTap(Vec2(it.x, it.y)) },
                        onDoubleTap = { currentDoubleTap(Vec2(it.x, it.y)) },
                    )
                }.pointerInput(areaSelectionMode) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val additive = currentEvent.keyboardModifiers.isShiftPressed
                        if (currentEvent.buttons.isSecondaryPressed) return@awaitEachGesture
                        if (!areaSelectionMode && !additive) return@awaitEachGesture
                        val start = Vec2(down.position.x, down.position.y)
                        var end = start
                        down.consume()
                        currentMarqueeChange(start, end)
                        val completed =
                            drag(down.id) { change ->
                                end = Vec2(change.position.x, change.position.y)
                                change.consume()
                                currentMarqueeChange(start, end)
                            }
                        if (completed) currentMarqueeCommit(start, end, additive) else currentMarqueeCancel()
                    }
                }.pointerInput(areaSelectionMode, canvasPanSensitivity) {
                    awaitEachGesture {
                        val event = awaitPointerEvent()
                        val down = event.changes.firstOrNull { it.pressed && !it.previousPressed } ?: return@awaitEachGesture
                        if (!event.buttons.isSecondaryPressed) return@awaitEachGesture
                        down.consume()
                        drag(down.id) { change ->
                            val delta = change.positionChange()
                            currentPan(currentViewport.panBy(Vec2(delta.x * canvasPanSensitivity, delta.y * canvasPanSensitivity)))
                            change.consume()
                        }
                    }
                }.pointerInput(areaSelectionMode, canvasPanSensitivity) {
                    if (!areaSelectionMode) detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        currentPan(
                            currentViewport
                                .zoomAt(
                                    screenPoint = Vec2(centroid.x, centroid.y),
                                    factor = gestureZoom,
                                ).panBy(Vec2(pan.x * canvasPanSensitivity, pan.y * canvasPanSensitivity)),
                        )
                    }
                },
    ) {
        val spacing = GridSize * density * viewport.zoom
        if (showGrid && gridPattern == "dots" && spacing >= 10f) {
            var x = viewport.pan.x % spacing
            while (x < size.width) {
                var y = viewport.pan.y % spacing
                while (y < size.height) {
                    drawCircle(gridColor, radius = 1f, center = Offset(x, y))
                    y += spacing
                }
                x += spacing
            }
        }
        if (showGrid && gridPattern == "lines" && spacing >= 10f) {
            var x = viewport.pan.x % spacing
            while (x < size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f,
                )
                x += spacing
            }

            var y = viewport.pan.y % spacing
            while (y < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                )
                y += spacing
            }
        }

        marquee?.let { selection ->
            val left = min(selection.start.x, selection.end.x)
            val top = min(selection.start.y, selection.end.y)
            val width = max(selection.start.x, selection.end.x) - left
            val height = max(selection.start.y, selection.end.y) - top
            drawRect(
                color = colors.selection.copy(alpha = 0.14f),
                topLeft = Offset(left, top),
                size = Size(width, height),
            )
            drawRect(
                color = colors.selection,
                topLeft = Offset(left, top),
                size = Size(width, height),
                style = Stroke(width = 1.5f * density),
            )
        }
    }
}

@Composable
private fun InspectorNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onEditingChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BoarderLessTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        BasicText(
            text = label,
            modifier = Modifier.padding(horizontal = 4.dp),
            style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
        )
        BasicTextField(
            value = value,
            onValueChange = { next ->
                if (next.length <= 16) onValueChange(next)
            },
            enabled = enabled,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(colors.canvas.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                    .border(1.dp, colors.contentBorder, RoundedCornerShape(8.dp))
                    .onFocusChanged { onEditingChange(it.isFocused) }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
            textStyle =
                TextStyle(
                    color = if (enabled) colors.contentText else colors.contentMuted,
                    fontSize = 11.sp,
                ),
            cursorBrush = SolidColor(colors.selection),
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            singleLine = true,
        )
    }
}

@Composable
private fun NodeTransformHandles(
    node: CanvasObject,
    objectLabel: String,
    connectionEnabled: Boolean = true,
    previewTransform: CanvasTransform,
    viewport: Viewport,
    largeTouchTargets: Boolean,
    onPreview: (CanvasTransform) -> Unit,
    onCancel: () -> Unit,
    onResizeCommit: (CanvasTransform) -> Unit,
    onRotateCommit: (CanvasTransform) -> Unit,
    onConnectionPreview: (start: Vec2, end: Vec2) -> Unit,
    onConnectionCancel: () -> Unit,
    onConnectionOpenPicker: () -> Unit,
    onConnectionCommit: (end: Vec2) -> Unit,
) {
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current.density
    val touchTargetSize = transformHandleTouchTargetDp(largeTouchTargets).dp
    val visualSize = transformHandleVisualSizeDp(largeTouchTargets).dp
    val handleRadius = transformHandleTouchTargetDp(largeTouchTargets) * density / 2f
    val screenTopLeft = viewport.worldToScreen(previewTransform.position)
    val screenWidth = previewTransform.size.width * viewport.zoom
    val screenHeight = previewTransform.size.height * viewport.zoom
    val center = Vec2(screenTopLeft.x + screenWidth / 2f, screenTopLeft.y + screenHeight / 2f)
    val topCenter =
        rotatePoint(
            point = Vec2(center.x, screenTopLeft.y),
            center = center,
            degrees = previewTransform.rotationDegrees,
        )
    val rotateCenter =
        rotatePoint(
            point = Vec2(center.x, screenTopLeft.y - (if (largeTouchTargets) 46f else 34f) * density),
            center = center,
            degrees = previewTransform.rotationDegrees,
        )
    val resizeCenter =
        rotatePoint(
            point = Vec2(screenTopLeft.x + screenWidth, screenTopLeft.y + screenHeight),
            center = center,
            degrees = previewTransform.rotationDegrees,
        )
    val connectionCenter =
        rotatePoint(
            point = Vec2(screenTopLeft.x + screenWidth, center.y),
            center = center,
            degrees = previewTransform.rotationDegrees,
        )
    val rotateHandleTopLeft = rotateCenter - Vec2(handleRadius, handleRadius)
    val connectionHandleTopLeft = connectionCenter - Vec2(handleRadius, handleRadius)
    val currentRotateHandleTopLeft by rememberUpdatedState(rotateHandleTopLeft)
    val currentConnectionHandleTopLeft by rememberUpdatedState(connectionHandleTopLeft)
    val currentConnectionCenter by rememberUpdatedState(connectionCenter)
    val currentCenter by rememberUpdatedState(center)

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawLine(
            color = colors.selection,
            start = Offset(topCenter.x, topCenter.y),
            end = Offset(rotateCenter.x, rotateCenter.y),
            strokeWidth = 1.5f * density,
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .offset {
                    IntOffset(
                        x = (resizeCenter.x - handleRadius).roundToInt(),
                        y = (resizeCenter.y - handleRadius).roundToInt(),
                    )
                }.width(touchTargetSize)
                .height(touchTargetSize)
                .semantics {
                    contentDescription = Strings.a11y.resizeHandleFor(objectLabel.take(80))
                    stateDescription = Strings.a11y.dragToResize()
                    role = Role.Button
                    onClick(label = Strings.a11y.increaseSize()) {
                        onResizeCommit(
                            accessibilityResizedTransform(
                                transform = node.transform,
                                step = 32f * density,
                            ),
                        )
                        true
                    }
                }.pointerInput(node.id, node.version, viewport.zoom, "resize-handle") {
                    var accumulated = Vec2.Zero
                    var latest = node.transform
                    detectDragGestures(
                        onDragStart = {
                            accumulated = Vec2.Zero
                            latest = node.transform
                        },
                        onDragCancel = onCancel,
                        onDragEnd = { onResizeCommit(latest) },
                    ) { change, dragAmount ->
                        change.consume()
                        accumulated += Vec2(dragAmount.x, dragAmount.y)
                        latest =
                            resizedTransform(
                                transform = node.transform,
                                screenDelta = accumulated,
                                zoom = viewport.zoom,
                                minimumSize = CanvasSize(120f * density, 72f * density),
                            )
                        onPreview(latest)
                    }
                },
    ) {
        Box(
            modifier =
                Modifier
                    .width(visualSize)
                    .height(visualSize)
                    .shadow(5.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.selection)
                    .border(2.dp, colors.contentText, RoundedCornerShape(6.dp)),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .offset {
                    IntOffset(
                        x = rotateHandleTopLeft.x.roundToInt(),
                        y = rotateHandleTopLeft.y.roundToInt(),
                    )
                }.width(touchTargetSize)
                .height(touchTargetSize)
                .semantics {
                    contentDescription = Strings.a11y.rotateHandleFor(objectLabel.take(80))
                    stateDescription = Strings.a11y.dragToRotate()
                    role = Role.Button
                    onClick(label = Strings.a11y.rotateClockwise15Degrees()) {
                        onRotateCommit(accessibilityRotatedTransform(node.transform))
                        true
                    }
                }.pointerInput(node.id, node.version, viewport.zoom, "rotate-handle") {
                    var latest = node.transform
                    detectDragGestures(
                        onDragStart = { latest = node.transform },
                        onDragCancel = onCancel,
                        onDragEnd = { onRotateCommit(latest) },
                    ) { change, _ ->
                        change.consume()
                        val handleTopLeft = currentRotateHandleTopLeft
                        val screenPoint = handleTopLeft + Vec2(change.position.x, change.position.y)
                        val nodeCenter = currentCenter
                        latest =
                            node.transform.copy(
                                rotationDegrees = rotationDegreesForPointer(nodeCenter, screenPoint),
                            )
                        onPreview(latest)
                    }
                },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .width(visualSize)
                    .height(visualSize)
                    .shadow(5.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(colors.selection)
                    .border(2.dp, colors.contentText, RoundedCornerShape(50)),
        ) {
            BasicText(
                text = "↻",
                style =
                    TextStyle(
                        color = colors.contentText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        }
    }

    if (connectionEnabled) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .offset {
                        IntOffset(
                            x = connectionHandleTopLeft.x.roundToInt(),
                            y = connectionHandleTopLeft.y.roundToInt(),
                        )
                    }.width(touchTargetSize)
                    .height(touchTargetSize)
                    .semantics {
                        contentDescription = Strings.a11y.connectorHandleFor(objectLabel.take(80))
                        stateDescription = Strings.a11y.dragOntoAnotherThoughtTo()
                        role = Role.Button
                        onClick(label = Strings.a11y.chooseConnectionTarget()) {
                            onConnectionOpenPicker()
                            true
                        }
                    }.pointerInput(node.id, "connector-picker") {
                        detectTapGestures(onTap = { onConnectionOpenPicker() })
                    }.pointerInput(node.id, node.version, viewport.zoom, "connector-handle") {
                        var latestEnd = currentConnectionCenter
                        detectDragGestures(
                            onDragStart = {
                                latestEnd = currentConnectionCenter
                                onConnectionPreview(currentConnectionCenter, latestEnd)
                            },
                            onDragCancel = onConnectionCancel,
                            onDragEnd = { onConnectionCommit(latestEnd) },
                        ) { change, _ ->
                            change.consume()
                            latestEnd = currentConnectionHandleTopLeft + Vec2(change.position.x, change.position.y)
                            onConnectionPreview(currentConnectionCenter, latestEnd)
                        }
                    },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .width(visualSize)
                        .height(visualSize)
                        .shadow(5.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(colors.accent)
                        .border(2.dp, colors.contentText, RoundedCornerShape(50)),
            ) {
                BasicText(
                    text = "→",
                    style =
                        TextStyle(
                            color = colors.contentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
            }
        }
    }
}

private fun rotatePoint(
    point: Vec2,
    center: Vec2,
    degrees: Float,
): Vec2 {
    val rotated = rotateVector(point - center, degrees)
    return center + rotated
}

internal fun rotateVector(
    vector: Vec2,
    degrees: Float,
): Vec2 {
    val radians = degrees / 180f * PI.toFloat()
    val cosine = cos(radians)
    val sine = sin(radians)
    return Vec2(
        x = vector.x * cosine - vector.y * sine,
        y = vector.x * sine + vector.y * cosine,
    )
}

internal fun normalizeDegrees(degrees: Float): Float = ((degrees % 360f) + 360f) % 360f

internal fun resizedTransform(
    transform: CanvasTransform,
    screenDelta: Vec2,
    zoom: Float,
    minimumSize: CanvasSize,
): CanvasTransform {
    val localDelta =
        rotateVector(
            vector = screenDelta / zoom,
            degrees = -transform.rotationDegrees,
        )
    return transform.copy(
        size =
            CanvasSize(
                width = max(transform.size.width + localDelta.x, minimumSize.width),
                height = max(transform.size.height + localDelta.y, minimumSize.height),
            ),
    )
}

internal fun rotationDegreesForPointer(
    center: Vec2,
    pointer: Vec2,
): Float {
    val angle =
        atan2(
            y = pointer.y - center.y,
            x = pointer.x - center.x,
        ) * 180f / PI.toFloat() + 90f
    return normalizeDegrees(angle)
}

@Composable
internal fun TextNodeCard(
    node: TextNode,
    viewport: Viewport,
    previewDelta: Vec2,
    previewTransform: CanvasTransform?,
    selected: Boolean,
    reduceMotion: Boolean,
    editing: Boolean,
    interactionEnabled: Boolean,
    mutationEnabled: Boolean,
    tapSelectedToEdit: Boolean,
    selectionOnly: Boolean,
    onKeyboardFocus: () -> Unit,
    onSelect: (additive: Boolean) -> Unit,
    onStartEditing: () -> Unit,
    onDragPreview: (Vec2, bypassSnapping: Boolean) -> Unit,
    onDragCancel: () -> Unit,
    onDragCommit: (Vec2, bypassSnapping: Boolean) -> Unit,
    onTextCommit: (String) -> Unit,
) {
    val currentSelect by rememberUpdatedState(onSelect)
    val currentPreview by rememberUpdatedState(onDragPreview)
    val currentCommit by rememberUpdatedState(onDragCommit)
    val currentCancel by rememberUpdatedState(onDragCancel)
    val currentStartEditing by rememberUpdatedState(onStartEditing)
    val currentlySelected by rememberUpdatedState(selected)
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current
    val renderedTransform = previewTransform ?: node.transform
    val screenPosition = viewport.worldToScreen(renderedTransform.position + previewDelta)
    val screenWidth = with(density) { (renderedTransform.size.width * viewport.zoom).toDp() }
    val screenHeight = with(density) { (renderedTransform.size.height * viewport.zoom).toDp() }
    val shape = node.shape.composeShape()
    val horizontalContentPadding = node.shape.horizontalContentPadding(screenWidth)
    val verticalContentPadding = node.shape.verticalContentPadding(screenHeight)
    val customPath = node.vectorPath
    val plainText = !node.shape.drawsFilledOutline || customPath != null
    val centeredContent = node.shape != NodeShape.RoundedRectangle && !plainText
    val textColors = nodeTextColors(node.colorToken, colors, node.shape)
    var draft by remember(node.id, node.text) { mutableStateOf(node.text) }
    val targetScale = if (selected) 1.012f else 1f
    val animatedScale by animateFloatAsState(targetValue = targetScale, label = "node-selection-scale")
    val targetElevation = if (selected) 12f else 5f
    val animatedElevation by animateFloatAsState(targetValue = targetElevation, label = "node-selection-shadow")
    val selectionScale = if (reduceMotion) targetScale else animatedScale
    val currentSelectionScale by rememberUpdatedState(selectionScale)
    val currentDragRotation by rememberUpdatedState(renderedTransform.rotationDegrees)
    val selectionElevation = if (reduceMotion) targetElevation else animatedElevation

    Box(
        modifier =
            Modifier
                .canvasObjectBounds(screenPosition, screenWidth, screenHeight)
                .graphicsLayer(
                    rotationZ = renderedTransform.rotationDegrees,
                    scaleX = selectionScale,
                    scaleY = selectionScale,
                ).shadow(elevation = if (plainText) 0.dp else selectionElevation.dp, shape = shape, clip = false)
                .background(if (plainText) Color.Transparent else nodeFillColor(node.colorToken, colors), shape)
                .border(
                    width =
                        if (selected) {
                            2.dp
                        } else if (plainText) {
                            0.dp
                        } else {
                            1.dp
                        },
                    color =
                        if (selected) {
                            colors.selection
                        } else if (plainText) {
                            Color.Transparent
                        } else {
                            colors.contentBorder
                        },
                    shape = shape,
                ).semantics {
                    contentDescription = Strings.a11y.thought(node.text.take(120))
                    this.selected = selected
                    stateDescription =
                        when {
                            editing -> Strings.common.editing()
                            node.locked -> Strings.common.locked()
                            !mutationEnabled -> Strings.common.readOnly()
                            else -> Strings.common.editable()
                        }
                    role = Role.Button
                    onClick(
                        label =
                            if (tapSelectedToEdit && selected && !node.locked && mutationEnabled) {
                                Strings.a11y.editThought()
                            } else {
                                Strings.a11y.selectThought()
                            },
                    ) {
                        if (tapSelectedToEdit && selected && !node.locked && mutationEnabled) {
                            onStartEditing()
                        } else {
                            onSelect(false)
                        }
                        true
                    }
                }.onFocusChanged { state ->
                    if (state.isFocused) onKeyboardFocus()
                }.focusable(enabled = interactionEnabled)
                .pointerInput(node.id, viewport.zoom, editing, interactionEnabled, mutationEnabled, node.version, selectionOnly) {
                    if (interactionEnabled && !editing) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val halfWidth = renderedTransform.size.width * viewport.zoom / 2f
                            val halfHeight = renderedTransform.size.height * viewport.zoom / 2f
                            val vectorHit =
                                customPath?.let { path ->
                                    val local =
                                        Vec2(
                                            down.position.x / (halfWidth * 2f) * path.viewBox.width,
                                            down.position.y / (halfHeight * 2f) * path.viewBox.height,
                                        )
                                    runCatching { path.containsFill(local) || path.containsStroke(local) }.getOrDefault(false)
                                }
                            if (!(
                                    vectorHit ?: node.shape.containsLocalPoint(
                                        point = Vec2(down.position.x - halfWidth, down.position.y - halfHeight),
                                        halfWidth = halfWidth,
                                        halfHeight = halfHeight,
                                    )
                                )
                            ) {
                                return@awaitEachGesture
                            }
                            val additiveSelection = currentEvent.keyboardModifiers.isShiftPressed
                            down.consume()
                            var accumulated = Vec2.Zero
                            var moved = false
                            var bypassSnapping = false
                            val motion =
                                ObjectSelectionGesture(
                                    selectionOnly,
                                    if (down.type ==
                                        PointerType.Touch
                                    ) {
                                        viewConfiguration.touchSlop
                                    } else {
                                        0f
                                    },
                                )
                            val completed =
                                drag(down.id) { change ->
                                    val dragAmount = change.positionChange()
                                    if (motion.move(Vec2(dragAmount.x, dragAmount.y))) {
                                        if (!node.locked && mutationEnabled) {
                                            moved = true
                                            bypassSnapping = currentEvent.keyboardModifiers.isAltPressed
                                            change.consume()
                                            accumulated =
                                                objectLocalDragToWorld(
                                                    motion.displacement,
                                                    currentDragRotation,
                                                    viewport.zoom,
                                                    currentSelectionScale,
                                                )
                                            currentPreview(accumulated, bypassSnapping)
                                        }
                                    }
                                }

                            when {
                                !completed -> {
                                    currentCancel()
                                }

                                moved -> {
                                    currentCommit(accumulated, bypassSnapping)
                                }

                                !motion.canTap -> {
                                    Unit
                                }

                                !selectionOnly && tapSelectedToEdit && currentlySelected && !additiveSelection && !node.locked &&
                                    mutationEnabled && node.shape.offersTextEditing -> {
                                    currentStartEditing()
                                }

                                else -> {
                                    currentSelect(additiveSelection)
                                }
                            }
                        }
                    }
                },
    ) {
        if (customPath != null) {
            Canvas(Modifier.fillMaxSize()) {
                withTransform({ scale(size.width / customPath.viewBox.width, size.height / customPath.viewBox.height, Offset.Zero) }) {
                    drawVectorPath(customPath) { token -> if (token == "ink") colors.contentText else nodeFillColor(token, colors) }
                }
            }
        }
        val shapeArt = if (customPath == null) node.shape.art() else null
        if (shapeArt != null) {
            Canvas(Modifier.fillMaxSize()) {
                val ink = if (shapeArt.strokeOnly) colors.contentText else if (selected) colors.selection else colors.contentBorder
                drawNodeShapeDecor(
                    shapeArt, ink, (if (shapeArt.strokeOnly) 2.dp else if (selected) 2.dp else 1.dp).toPx(),
                    densityScale = this.density * viewport.zoom,
                )
            }
        }
        if (customPath == null && node.shape == NodeShape.Database) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = if (selected) colors.selection else colors.contentBorder,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height * 0.3f),
                    style = Stroke(if (selected) 2.dp.toPx() else 1.dp.toPx()),
                )
            }
        }
        val placementAnchor = node.textPlacement?.anchor
        val textAlignment = when (placementAnchor) {
            TextAnchor.TopLeft, TextAnchor.CenterLeft, TextAnchor.BottomLeft -> TextAlign.Start
            TextAnchor.TopRight, TextAnchor.CenterRight, TextAnchor.BottomRight -> TextAlign.End
            null -> if (centeredContent) TextAlign.Center else TextAlign.Start
            else -> TextAlign.Center
        }
        NodeTextLayer(
            node.textPlacement,
            CanvasSize(renderedTransform.size.width * viewport.zoom, renderedTransform.size.height * viewport.zoom),
            viewport.zoom,
            if (centeredContent) TextAnchor.Center else TextAnchor.TopLeft,
            with(density) { 8.dp.toPx() } * viewport.zoom,
        ) {
            if (editing) {
                NodeTextEditor(
                    value = draft, textColor = textColors.text, onValueChange = { draft = it }, enabled = mutationEnabled,
                    onCommit = { onTextCommit(draft) }, horizontalPadding = 0.dp, verticalPadding = 0.dp,
                    fontScale = viewport.zoom, alignment = textAlignment,
                    appearanceStyle = labelTextStyle(node.textPlacement?.appearance, viewport.zoom, textColors.text, textAlignment),
                )
            } else {
                BasicText(
                    node.text, modifier = Modifier.fillMaxWidth(),
                    style = labelTextStyle(node.textPlacement?.appearance, viewport.zoom, textColors.text, textAlignment),
                )
            }
        }

    }
}

@Composable
private fun MediaNodeCard(
    node: MediaNode,
    asset: WorkspaceAsset?,
    session: WorkspaceSession?,
    mediaRuntime: MediaImportRuntime,
    reduceMotion: Boolean,
    canvasSize: IntSize,
    viewport: Viewport,
    previewDelta: Vec2,
    previewTransform: CanvasTransform?,
    selected: Boolean,
    interactionEnabled: Boolean,
    mutationEnabled: Boolean,
    selectionOnly: Boolean,
    onSelect: (additive: Boolean) -> Unit,
    onDragPreview: (Vec2) -> Unit,
    onDragCancel: () -> Unit,
    onDragCommit: (Vec2) -> Unit,
) {
    val currentSelect by rememberUpdatedState(onSelect)
    val currentPreview by rememberUpdatedState(onDragPreview)
    val currentCommit by rememberUpdatedState(onDragCommit)
    val currentCancel by rememberUpdatedState(onDragCancel)
    val colors = BoarderLessTheme.colors
    val density = LocalDensity.current
    val renderedTransform = previewTransform ?: node.transform
    val screenPosition = viewport.worldToScreen(renderedTransform.position + previewDelta)
    val screenWidth = with(density) { (renderedTransform.size.width * viewport.zoom).toDp() }
    val screenHeight = with(density) { (renderedTransform.size.height * viewport.zoom).toDp() }
    val previewAssetId = mediaNodePreviewAssetId(node, asset, session?.workspace?.id)
    val radius = kotlin.math.hypot(renderedTransform.size.width, renderedTransform.size.height) * viewport.zoom
    val visible =
        screenPosition.x + radius >= 0 && screenPosition.y + radius >= 0 &&
            screenPosition.x - radius <= canvasSize.width && screenPosition.y - radius <= canvasSize.height
    // Session-scoped state is discarded on account/workspace/reference changes; never persisted.
    var preview by remember(session?.userId, session?.workspace?.id, previewAssetId, asset) {
        mutableStateOf<ImageBitmap?>(null)
    }
    var previewLoading by remember(session?.userId, session?.workspace?.id, previewAssetId, asset) { mutableStateOf(false) }
    var previewFailed by remember(session?.userId, session?.workspace?.id, previewAssetId, asset) { mutableStateOf(false) }
    var previewAttempt by remember(session?.userId, session?.workspace?.id, previewAssetId, asset) { mutableStateOf(0) }
    var imageTiles by remember(session?.userId, session?.workspace?.id, node.assetId, asset) {
        mutableStateOf<List<cg.creamgod.boarderless.data.ImagePreviewTile>>(emptyList())
    }
    val activityFlow = remember(mediaRuntime) { mediaRuntime.playbackActivity ?: MutableStateFlow(MediaPlaybackActivity()) }
    val playbackActivity by activityFlow.collectAsState()
    var gifActivated by remember(session?.userId, session?.workspace?.id, node.assetId, playbackActivity.epoch) { mutableStateOf(false) }
    var gifPlaying by remember(session?.userId, session?.workspace?.id, node.assetId, playbackActivity.epoch) { mutableStateOf(false) }
    var gifFinished by remember(session?.userId, session?.workspace?.id, node.assetId, playbackActivity.epoch) { mutableStateOf(false) }
    val currentGifPlaying by rememberUpdatedState(gifPlaying)
    LaunchedEffect(
        session?.userId,
        session?.workspace?.id,
        node.assetId,
        node.mediaKind,
        previewAssetId,
        asset,
        visible,
        mediaRuntime,
        previewAttempt,
        gifActivated,
        reduceMotion,
        playbackActivity,
    ) {
        preview = null
        previewFailed = false
        previewLoading = false
        val loader = mediaRuntime.loadPreview
        if (visible && playbackActivity.available && asset?.status == AssetStatus.Ready && session != null && previewAssetId != null &&
            loader != null &&
            !(node.mediaKind == MediaKind.Image && mediaRuntime.loadImageTiles != null)
        ) {
            previewLoading = true
            var animation: GifAnimation? = null
            try {
                val gifLoader = mediaRuntime.loadGif
                if (node.mediaKind == MediaKind.Gif && gifActivated && !reduceMotion && gifLoader != null) {
                    val opened = gifLoader(session, node.assetId).also { animation = it }
                    gifFinished = false
                    playGifFrames(
                        opened.frameCount,
                        opened.repetitionCount,
                        opened::durationMs,
                        awaitPlaying = { snapshotFlow { currentGifPlaying }.first { it } },
                        showFrame = { index ->
                            val frame = opened.frame(index)
                            if (index != 0) snapshotFlow { currentGifPlaying }.first { it }
                            preview = frame
                            previewLoading = false
                        },
                    )
                    gifPlaying = false
                    gifFinished = true
                } else {
                    preview = loader(session, previewAssetId)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                previewFailed = true
                gifFinished = true
                gifPlaying = false
            } finally {
                previewLoading = false
                withContext(NonCancellable) { animation?.release() }
            }
        }
    }
    val imageRequest =
        if (node.mediaKind == MediaKind.Image && mediaRuntime.loadImageTiles != null) {
            viewportImageRequest(
                renderedTransform.copy(position = renderedTransform.position + previewDelta),
                viewport,
                canvasSize.width,
                canvasSize.height,
                asset?.width,
                asset?.height,
            )
        } else {
            null
        }
    LaunchedEffect(
        session?.userId,
        session?.workspace?.id,
        node.assetId,
        asset,
        imageRequest,
        previewAttempt,
        playbackActivity,
        mediaRuntime,
    ) {
        if (node.mediaKind != MediaKind.Image || mediaRuntime.loadImageTiles == null) return@LaunchedEffect
        if (imageRequest == null || !playbackActivity.available || session == null || asset?.status != AssetStatus.Ready) {
            imageTiles = emptyList()
            previewLoading = false
            return@LaunchedEffect
        }
        imageTiles = imageTiles.take(1) // Retain the coarse image while the new viewport is being prepared.
        val consumer = kotlinx.coroutines.currentCoroutineContext()
        previewLoading = true
        previewFailed = false
        try {
            kotlinx.coroutines.delay(120) // Avoid decoding every intermediate pan/zoom pointer event.
            var receivedBase = false
            mediaRuntime.loadImageTiles.invoke(session, node.assetId, imageRequest) { tile ->
                consumer.ensureActive()
                imageTiles = if (!receivedBase) listOf(tile) else imageTiles + tile
                receivedBase = true
                previewLoading = false
            }
        } catch (
            cancelled: CancellationException,
        ) {
            throw cancelled
        } catch (
            _: Exception,
        ) {
            consumer.ensureActive()
            imageTiles = emptyList()
            previewFailed = true
        } finally {
            if (consumer.isActive) previewLoading = false
        }
    }
    val kindLabel =
        when (node.mediaKind) {
            MediaKind.Image -> Strings.objects.image()
            MediaKind.Gif -> Strings.objects.gif()
            MediaKind.Video -> Strings.objects.video()
        }
    val statusLabel =
        when (asset?.status) {
            AssetStatus.Pending -> {
                Strings.media.pending()
            }

            AssetStatus.Ready -> {
                when {
                    previewFailed -> {
                        Strings.media.retryPreview()
                    }

                    preview != null || imageTiles.isNotEmpty() -> {
                        Strings.media.previewReady()
                    }

                    previewLoading -> {
                        Strings.media.loadingPreview()
                    }

                    else -> {
                        if (mediaRuntime.loadPreview == null) {
                            Strings.media.readyDownloadUnavailable()
                        } else {
                            Strings.media.previewUnavailable()
                        }
                    }
                }
            }

            AssetStatus.Rejected -> {
                Strings.media.rejected()
            }

            AssetStatus.Missing -> {
                Strings.media.missing()
            }

            null -> {
                Strings.media.metadataUnavailable()
            }
        }
    val accessibleName = node.altText.ifBlank { kindLabel }

    Box(
        modifier =
            Modifier.mediaPaintBounds(screenPosition, screenWidth, screenHeight, renderedTransform.rotationDegrees, selected, colors).semantics {
                    contentDescription = "$kindLabel • $accessibleName"
                    this.selected = selected
                    stateDescription =
                        when {
                            node.locked -> "${Strings.common.locked()} • $statusLabel"
                            !mutationEnabled -> "${Strings.common.readOnly()} • $statusLabel"
                            else -> statusLabel
                        }
                    role = Role.Button
                    onClick(label = Strings.a11y.selectThought()) {
                        if (previewFailed) previewAttempt++
                        onSelect(false)
                        true
                    }
                }.focusable(enabled = interactionEnabled)
                .pointerInput(node.id, viewport.zoom, interactionEnabled, mutationEnabled, node.version, selectionOnly) {
                    if (interactionEnabled) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = true)
                            val additiveSelection = currentEvent.keyboardModifiers.isShiftPressed
                            down.consume()
                            var accumulated = Vec2.Zero
                            var moved = false
                            val motion =
                                ObjectSelectionGesture(
                                    selectionOnly,
                                    if (down.type ==
                                        PointerType.Touch
                                    ) {
                                        viewConfiguration.touchSlop
                                    } else {
                                        0f
                                    },
                                )
                            val completed =
                                drag(down.id) { change ->
                                    val dragAmount = change.positionChange()
                                    if (motion.move(Vec2(dragAmount.x, dragAmount.y)) && !node.locked && mutationEnabled) {
                                        moved = true
                                        change.consume()
                                        accumulated =
                                            objectLocalDragToWorld(motion.displacement, renderedTransform.rotationDegrees, viewport.zoom)
                                        currentPreview(accumulated)
                                    }
                                }
                            when {
                                !completed -> {
                                    currentCancel()
                                }

                                moved -> {
                                    currentCommit(accumulated)
                                }

                                motion.canTap -> {
                                    if (previewFailed) previewAttempt++
                                    currentSelect(additiveSelection)
                                }
                            }
                        }
                    }
                },
    ) {
        val displayedPreview = preview
        if (imageTiles.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                imageTiles.forEach { tile ->
                    val fit = min(size.width / tile.sourceWidth, size.height / tile.sourceHeight)
                    val fittedW = tile.sourceWidth * fit
                    val fittedH = tile.sourceHeight * fit
                    val x = (size.width - fittedW) / 2 + tile.left * fittedW
                    val y = (size.height - fittedH) / 2 + tile.top * fittedH
                    drawImage(
                        tile.bitmap,
                        dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                        dstSize =
                            IntSize(
                                ((size.width - fittedW) / 2 + tile.right * fittedW).roundToInt().minus(x.roundToInt()).coerceAtLeast(1),
                                ((size.height - fittedH) / 2 + tile.bottom * fittedH).roundToInt().minus(y.roundToInt()).coerceAtLeast(1),
                            ),
                    )
                }
            }
        } else if (displayedPreview != null) {
            Image(
                bitmap = displayedPreview,
                contentDescription = null, // The outer object owns its accessible name and selection.
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    text =
                        when (node.mediaKind) {
                            MediaKind.Image -> "▧"
                            MediaKind.Gif -> "GIF"
                            MediaKind.Video -> "▶"
                        },
                    style =
                        TextStyle(
                            color = if (selected) colors.selection else colors.accent,
                            fontSize = (if (node.mediaKind == MediaKind.Gif) 18f else 28f).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
                BasicText(
                    text = accessibleName,
                    modifier = Modifier.padding(top = 8.dp),
                    style =
                        TextStyle(
                            color = colors.contentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                BasicText(
                    text = statusLabel,
                    modifier = Modifier.padding(top = 4.dp),
                    style =
                        TextStyle(
                            color = colors.contentMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (asset == null) {
                    BasicText(
                        text = Strings.media.assetReference(node.assetId.take(12)),
                        modifier = Modifier.padding(top = 4.dp),
                        style = TextStyle(color = colors.contentMuted, fontSize = 9.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (node.mediaKind == MediaKind.Video && mediaRuntime.loadVideo != null && mediaRuntime.videoSurface != null) {
            MediaVideoContent(node, asset, session, mediaRuntime, visible, selected, interactionEnabled, reduceMotion)
        }
        if (selected && node.mediaKind == MediaKind.Gif && mediaRuntime.loadGif != null) {
            ShellButton(
                label = if (gifPlaying && !reduceMotion) Strings.media.pauseAnimation() else Strings.media.playAnimation(),
                icon = if (gifPlaying && !reduceMotion) ShellIcon.Pause else ShellIcon.Play,
                showLabel = false,
                compact = true,
                enabled = interactionEnabled && playbackActivity.available && asset?.status == AssetStatus.Ready && !reduceMotion,
                accent = true,
                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                onClick = {
                    if (gifFinished) previewAttempt++
                    gifActivated = true
                    gifPlaying = !gifPlaying
                },
            )
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.MediaVideoContent(
    node: MediaNode,
    asset: WorkspaceAsset?,
    session: WorkspaceSession?,
    runtime: MediaImportRuntime,
    visible: Boolean,
    selected: Boolean,
    interactionEnabled: Boolean,
    reduceMotion: Boolean,
) {
    // Only explicit playback creates a player. All state/handles remain local to this composition.
    val activityFlow = remember(runtime) { runtime.playbackActivity ?: MutableStateFlow(MediaPlaybackActivity()) }
    val playbackActivity by activityFlow.collectAsState()
    val key = listOf(session?.userId, session?.workspace?.id, node.assetId, asset, runtime, playbackActivity.epoch)
    var activated by remember(key) { mutableStateOf(false) }
    var attempt by remember(key) { mutableStateOf(0) }
    var loading by remember(key) { mutableStateOf(false) }
    var failed by remember(key) { mutableStateOf(false) }
    var lease by remember(key) { mutableStateOf<VideoPlaybackLease?>(null) }
    val playback = lease?.player
    val scope = rememberCoroutineScope()
    val emptyState = remember { MutableStateFlow(VideoPlaybackState()) }
    val state by (playback?.state ?: emptyState).collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(key, lifecycle) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) activated = false
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(key, activated, attempt, visible, reduceMotion, playbackActivity.available) {
        failed = false
        if (activated && visible && playbackActivity.available && !reduceMotion && session != null && asset?.status == AssetStatus.Ready) {
            loading = true
            var opened: VideoPlaybackLease? = null
            try {
                val owned = VideoPlaybackLease(checkNotNull(runtime.loadVideo)(session, node.assetId)).also { opened = it }
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                lease = owned
                loading = false
                owned.execute { setPlaying(true) }
                kotlinx.coroutines.flow
                    .combine(owned.player.state, owned.failed) { native, commandFailed ->
                        native.failed || native.released || commandFailed
                    }.first { it }
                failed = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            } finally {
                loading = false
                lease = null
                try {
                    withContext(NonCancellable) { opened?.release() }
                } catch (_: Exception) {
                    failed = true
                }
            }
        }
    }

    fun command(block: suspend VideoPlayback.() -> Unit) {
        val owned = lease ?: return
        scope.launch {
            try {
                owned.execute(block)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            }
        }
    }
    playback?.takeIf { !state.released && !state.failed }?.let { player ->
        runtime.videoSurface?.invoke(player, Modifier.fillMaxSize())
    }
    if (selected) {
        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BoarderLessTheme.colors.contentSurface.copy(alpha = .9f))
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ShellButton(
                compact = true,
                showLabel = false,
                icon =
                    when {
                        failed || state.failed || state.released -> ShellIcon.Retry
                        state.playing -> ShellIcon.Pause
                        else -> ShellIcon.Play
                    },
                label =
                    when {
                        loading -> Strings.media.videoLoading()
                        failed || state.failed || state.released -> Strings.media.videoFailed()
                        state.audioFocusBlocked -> Strings.media.audioFocusBlocked()
                        state.playing -> Strings.media.pauseVideo()
                        else -> Strings.media.playVideo()
                    },
                enabled =
                    interactionEnabled && playbackActivity.available && asset?.status == AssetStatus.Ready && !loading && !reduceMotion,
                accent = true,
                onClick = {
                    val player = playback
                    if (player == null || state.failed || state.released) {
                        attempt++
                        activated = true
                    } else {
                        command { setPlaying(!state.playing) }
                    }
                },
            )
            if (playback != null && !state.failed && !state.released) {
                ShellButton(
                    label = Strings.media.videoBack(),
                    enabled = interactionEnabled,
                    icon = ShellIcon.SeekBack,
                    showLabel = false,
                    compact = true,
                    onClick = { command { seekTo(state.positionMs - 10_000) } },
                )
                ShellButton(
                    label = Strings.media.videoForward(),
                    enabled = interactionEnabled,
                    icon = ShellIcon.SeekForward,
                    showLabel = false,
                    compact = true,
                    onClick = { command { seekTo(state.positionMs + 10_000) } },
                )
                ShellButton(
                    label = if (state.muted) Strings.media.unmuteVideo() else Strings.media.muteVideo(),
                    enabled = interactionEnabled,
                    icon = if (state.muted) ShellIcon.Muted else ShellIcon.Volume,
                    showLabel = false,
                    compact = true,
                    onClick = { command { setMuted(!state.muted) } },
                )
            }
        }
    }
}

@Composable
private fun NodeTextEditor(
    value: String,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
    enabled: Boolean = true,
    horizontalPadding: androidx.compose.ui.unit.Dp = 18.dp,
    verticalPadding: androidx.compose.ui.unit.Dp = 18.dp,
    centered: Boolean = false,
    fontScale: Float = 1f,
    alignment: TextAlign? = null,
    appearanceStyle: TextStyle? = null,
    textColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val colors = BoarderLessTheme.colors
    val focusRequester = remember { FocusRequester() }
    var receivedFocus by remember { mutableStateOf(false) }
    var commitRequested by remember { mutableStateOf(false) }

    fun commitOnce() {
        if (enabled && !commitRequested) {
            commitRequested = true
            onCommit()
        }
    }

    BasicTextField(
        value = value,
        onValueChange = { commitRequested = false; onValueChange(it) },
        enabled = enabled,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { commitOnce() }),
        modifier =
            modifier
                .padding(horizontal = horizontalPadding, vertical = verticalPadding)
                .onPreviewKeyEvent { event ->
                    if (
                        event.type == KeyEventType.KeyDown &&
                        (event.key == Key.Tab || event.key == Key.Escape)
                    ) {
                        commitOnce()
                        true
                    } else {
                        false
                    }
                }.focusRequester(focusRequester)
                .onFocusChanged { state ->
                    if (state.isFocused) {
                        receivedFocus = true
                        commitRequested = false
                    } else if (receivedFocus) {
                        commitOnce()
                    }
                },
        textStyle = appearanceStyle ?:
            TextStyle(
                color = textColor ?: colors.contentText,
                fontSize = (16f * fontScale).sp,
                fontWeight = FontWeight.Medium,
                textAlign = alignment ?: if (centered) TextAlign.Center else TextAlign.Start,
            ),
        cursorBrush = SolidColor(colors.accent),
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}
