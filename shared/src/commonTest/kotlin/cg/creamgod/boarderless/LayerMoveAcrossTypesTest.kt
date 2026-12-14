package cg.creamgod.boarderless

import cg.creamgod.boarderless.domain.model.CanvasObject
import cg.creamgod.boarderless.domain.model.CanvasObjectId
import cg.creamgod.boarderless.domain.model.CanvasSize
import cg.creamgod.boarderless.domain.model.CanvasTransform
import cg.creamgod.boarderless.domain.model.GroupFrame
import cg.creamgod.boarderless.domain.model.MediaKind
import cg.creamgod.boarderless.domain.model.MediaNode
import cg.creamgod.boarderless.domain.model.TextNode
import cg.creamgod.boarderless.domain.model.Vec2
import cg.creamgod.boarderless.feature.canvas.LayerMove
import cg.creamgod.boarderless.feature.canvas.layerMoveUpdates
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LayerMoveAcrossTypesTest {
    private val transform = CanvasTransform(Vec2.Zero, CanvasSize(100f, 80f))

    private fun text(id: String, z: Long) = TextNode(CanvasObjectId(id), zIndex = z, transform = transform, text = id)

    private fun image(id: String, z: Long) =
        MediaNode(CanvasObjectId(id), zIndex = z, transform = transform, assetId = "asset-$id", mediaKind = MediaKind.entries.first())

    private fun group(id: String, z: Long) = GroupFrame(CanvasObjectId(id), zIndex = z, transform = transform)

    /** Bottom-to-top order of the non-group nodes after applying [updates]. */
    private fun nodeOrder(objects: List<CanvasObject>, updates: Map<CanvasObjectId, Long>): List<String> =
        objects
            .filterNot { it is GroupFrame }
            .sortedWith(compareBy({ updates[it.id] ?: it.zIndex }, { it.id.value }))
            .map { it.id.value }

    @Test
    fun forwardStepsOnePlacePastAnImageInsteadOfSwappingWithTheNextTextNode() {
        // Layers panel, top to bottom: b, image, a.
        val objects = listOf(text("a", 0), image("image", 1), text("b", 2))

        val updates = layerMoveUpdates(objects, setOf(CanvasObjectId("a")), LayerMove.Forward)

        assertEquals(listOf("image", "a", "b"), nodeOrder(objects, updates))
    }

    @Test
    fun imageMovesBackwardPastTextAndEveryNodeIsRenumbered() {
        val objects = listOf(text("a", 3), text("b", 7), image("image", 9))

        val updates = layerMoveUpdates(objects, setOf(CanvasObjectId("image")), LayerMove.Backward)

        assertEquals(listOf("a", "image", "b"), nodeOrder(objects, updates))
        assertEquals(mapOf("a" to 0L, "image" to 1L, "b" to 2L), objects.associate { it.id.value to (updates[it.id] ?: it.zIndex) })
    }

    @Test
    fun frontAndBackSpanAllNodeTypes() {
        val objects = listOf(image("low", 0), text("mid", 1), image("high", 2))

        assertEquals(listOf("mid", "high", "low"), nodeOrder(objects, layerMoveUpdates(objects, setOf(CanvasObjectId("low")), LayerMove.Front)))
        assertEquals(listOf("high", "low", "mid"), nodeOrder(objects, layerMoveUpdates(objects, setOf(CanvasObjectId("high")), LayerMove.Back)))
    }

    @Test
    fun groupFramesOnlyOrderAmongGroupsAndNeverBlockANodeMove() {
        val objects = listOf(text("a", 0), group("frame", 1), image("image", 2))

        val nodeMove = layerMoveUpdates(objects, setOf(CanvasObjectId("a")), LayerMove.Forward)
        assertEquals(listOf("image", "a"), nodeOrder(objects, nodeMove))
        assertTrue(CanvasObjectId("frame") !in nodeMove)

        // The only group has nowhere to move, whatever nodes sit above it.
        assertTrue(layerMoveUpdates(objects, setOf(CanvasObjectId("frame")), LayerMove.Forward).isEmpty())
    }
}

class LayerMoveOperationTest {
    private val transform = CanvasTransform(Vec2.Zero, CanvasSize(100f, 80f))

    @Test
    fun mixedTypeMoveAppliesAsOneTransactionAndUndoesInOneStep() {
        val a = TextNode(CanvasObjectId("a"), zIndex = 0, transform = transform, text = "a")
        val image = MediaNode(CanvasObjectId("image"), zIndex = 5, transform = transform, assetId = "asset", mediaKind = MediaKind.entries.first())
        val b = TextNode(CanvasObjectId("b"), zIndex = 9, transform = transform, text = "b")
        val before =
            cg.creamgod.boarderless.domain.model.Workspace(
                cg.creamgod.boarderless.domain.model.WorkspaceId("w"),
                "Board",
                version = 3,
                objects = listOf(a, image, b).associateBy { it.id },
            )

        val operation =
            cg.creamgod.boarderless.feature.canvas.layerMoveOperation(before, setOf(a.id), LayerMove.Forward, "layer")
        assertTrue(operation is cg.creamgod.boarderless.domain.history.TransactionOperation)

        val after =
            (operation.applyTo(before) as cg.creamgod.boarderless.domain.history.OperationResult.Applied).workspace
        assertEquals(4, after.version)
        assertEquals(
            listOf("image", "a", "b"),
            after.objects.values.sortedBy { it.zIndex }.map { it.id.value },
        )

        val undone =
            (operation.inverse().applyTo(after) as cg.creamgod.boarderless.domain.history.OperationResult.Applied).workspace
        assertEquals(before.objects.mapValues { it.value.zIndex }, undone.objects.mapValues { it.value.zIndex })
    }
}
