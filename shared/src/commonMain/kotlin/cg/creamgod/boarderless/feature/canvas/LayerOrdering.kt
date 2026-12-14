package cg.creamgod.boarderless.feature.canvas

import cg.creamgod.boarderless.domain.history.GroupFrameAttributes
import cg.creamgod.boarderless.domain.history.GroupFrameAttributesChange
import cg.creamgod.boarderless.domain.history.MediaNodeAttributes
import cg.creamgod.boarderless.domain.history.MediaNodeAttributesChange
import cg.creamgod.boarderless.domain.history.TextNodeAttributes
import cg.creamgod.boarderless.domain.history.TextNodeAttributesChange
import cg.creamgod.boarderless.domain.history.TransactionOperation
import cg.creamgod.boarderless.domain.history.UpdateGroupFrameAttributesOperation
import cg.creamgod.boarderless.domain.history.UpdateMediaNodeAttributesOperation
import cg.creamgod.boarderless.domain.history.UpdateTextNodeAttributesOperation
import cg.creamgod.boarderless.domain.history.WorkspaceOperation
import cg.creamgod.boarderless.domain.model.CanvasObject
import cg.creamgod.boarderless.domain.model.CanvasObjectId
import cg.creamgod.boarderless.domain.model.GroupFrame
import cg.creamgod.boarderless.domain.model.TextNode
import cg.creamgod.boarderless.domain.model.Workspace

internal enum class LayerMove {
    Forward,
    Backward,
    Front,
    Back,
}

/**
 * Returns only the z-index changes needed to perform [move]. Objects with equal
 * z-indices are ordered by their stable IDs before the move is applied.
 */
internal fun layerZIndexUpdates(
    objects: Collection<CanvasObject>,
    selectedIds: Set<CanvasObjectId>,
    move: LayerMove,
): Map<CanvasObjectId, Long> {
    val ordered =
        objects
            .sortedWith(compareBy<CanvasObject>({ it.zIndex }, { it.id.value }))
            .map { it.id }
    val selected = selectedIds.intersect(ordered.toSet())
    if (selected.isEmpty()) return emptyMap()

    val reordered = ordered.toMutableList()
    when (move) {
        LayerMove.Forward -> {
            for (index in reordered.lastIndex - 1 downTo 0) {
                if (reordered[index] in selected && reordered[index + 1] !in selected) {
                    val displaced = reordered[index + 1]
                    reordered[index + 1] = reordered[index]
                    reordered[index] = displaced
                }
            }
        }

        LayerMove.Backward -> {
            for (index in 1..reordered.lastIndex) {
                if (reordered[index] in selected && reordered[index - 1] !in selected) {
                    val displaced = reordered[index - 1]
                    reordered[index - 1] = reordered[index]
                    reordered[index] = displaced
                }
            }
        }

        LayerMove.Front -> {
            reordered.clear()
            reordered += ordered.filterNot(selected::contains)
            reordered += ordered.filter(selected::contains)
        }

        LayerMove.Back -> {
            reordered.clear()
            reordered += ordered.filter(selected::contains)
            reordered += ordered.filterNot(selected::contains)
        }
    }

    if (reordered == ordered) return emptyMap()

    val currentById = objects.associateBy(CanvasObject::id)
    return reordered
        .mapIndexedNotNull { index, id ->
            val nextZIndex = index.toLong()
            if (currentById.getValue(id).zIndex == nextZIndex) null else id to nextZIndex
        }.toMap()
}

/**
 * Z-index changes for moving [selectedIds] one layer step (or to the front/back) within their
 * draw pass. Text, image and GIPHY nodes share one draw pass, so they order against each other
 * whatever their type; group frames always draw beneath every node and order only among
 * themselves. Each pass is renumbered as a whole after the move.
 */
internal fun layerMoveUpdates(
    objects: Collection<CanvasObject>,
    selectedIds: Set<CanvasObjectId>,
    move: LayerMove,
): Map<CanvasObjectId, Long> {
    val (groups, nodes) = objects.partition { it is GroupFrame }
    return layerZIndexUpdates(nodes, selectedIds, move) + layerZIndexUpdates(groups, selectedIds, move)
}

/**
 * The operation that performs [layerMoveUpdates] on [workspace], or null when nothing moves.
 * A move that renumbers several node types (text, image, GIPHY) is one transaction, so it is
 * still a single undo step.
 */
internal fun layerMoveOperation(
    workspace: Workspace,
    ids: Set<CanvasObjectId>,
    move: LayerMove,
    operationName: String,
): WorkspaceOperation? {
    val objects = workspace.objects.values
    val updates = layerMoveUpdates(objects, ids, move)
    if (updates.isEmpty()) return null
    val moved = objects.filter { it.id in updates }
    val operationId = "$operationName-${move.name.lowercase()}-${workspace.version}"
    val textChanges =
        moved.filterIsInstance<TextNode>().map { node ->
            TextNodeAttributesChange(
                objectId = node.id,
                expectedVersion = node.version,
                before = TextNodeAttributes(node.zIndex, node.locked, node.colorToken, node.shape, node.vectorPath, node.textPlacement),
                after = TextNodeAttributes(updates.getValue(node.id), node.locked, node.colorToken, node.shape, node.vectorPath, node.textPlacement),
            )
        }
    val groupChanges =
        moved.filterIsInstance<GroupFrame>().map { group ->
            GroupFrameAttributesChange(
                objectId = group.id,
                expectedVersion = group.version,
                before = GroupFrameAttributes(group.zIndex, group.locked, group.colorToken, group.title),
                after = GroupFrameAttributes(updates.getValue(group.id), group.locked, group.colorToken, group.title),
            )
        }
    val mediaChanges =
        moved.filter { it.isMediaObject }.map { node ->
            MediaNodeAttributesChange(
                objectId = node.id,
                expectedVersion = node.version,
                before = MediaNodeAttributes(node.zIndex, node.locked, node.mediaAltText),
                after = MediaNodeAttributes(updates.getValue(node.id), node.locked, node.mediaAltText),
            )
        }
    val operations =
        listOfNotNull(
            textChanges.takeIf { it.isNotEmpty() }?.let { UpdateTextNodeAttributesOperation("$operationId-text", it) },
            groupChanges.takeIf { it.isNotEmpty() }?.let { UpdateGroupFrameAttributesOperation("$operationId-group", it) },
            mediaChanges.takeIf { it.isNotEmpty() }?.let { UpdateMediaNodeAttributesOperation("$operationId-media", it) },
        )
    return when (operations.size) {
        0 -> null
        1 -> operations.single()
        else -> TransactionOperation(operationId, operations)
    }
}
