package cg.creamgod.boarderless

import cg.creamgod.boarderless.domain.model.CanvasObjectId
import cg.creamgod.boarderless.domain.model.CanvasSize
import cg.creamgod.boarderless.domain.model.CanvasTransform
import cg.creamgod.boarderless.domain.model.MediaKind
import cg.creamgod.boarderless.domain.model.MediaNode
import cg.creamgod.boarderless.domain.model.TextNode
import cg.creamgod.boarderless.domain.model.Vec2
import cg.creamgod.boarderless.feature.canvas.canvasNodeDrawOrder
import kotlin.test.Test
import kotlin.test.assertEquals

class CanvasNodeDrawOrderTest {
    private val transform = CanvasTransform(Vec2.Zero, CanvasSize(240f, 120f))

    private fun text(id: String, z: Long) = TextNode(CanvasObjectId(id), zIndex = z, transform = transform, text = id)

    private fun media(id: String, z: Long) =
        MediaNode(CanvasObjectId(id), zIndex = z, transform = transform, assetId = "asset-$id", mediaKind = MediaKind.entries.first())

    @Test
    fun textAboveMediaInLayerOrderDrawsAfterTheImage() {
        val image = media("image", z = 1)
        val label = text("label", z = 2)

        assertEquals(listOf(image, label), canvasNodeDrawOrder(listOf(label, image)))
    }

    @Test
    fun mixedTypesFollowZIndexAndTiesKeepTextBeforeMedia() {
        val bottomImage = media("bottom", z = 0)
        val middleText = text("middle", z = 3)
        val tiedImage = media("tied-image", z = 5)
        val tiedText = text("tied-text", z = 5)
        val topImage = media("top", z = 9)

        assertEquals(
            listOf(bottomImage, middleText, tiedText, tiedImage, topImage),
            canvasNodeDrawOrder(listOf(topImage, tiedImage, middleText, tiedText, bottomImage)),
        )
    }
}
