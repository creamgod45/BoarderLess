package cg.creamgod.boarderless

import cg.creamgod.boarderless.data.persistence.desktopCanvasExportDestination
import cg.creamgod.boarderless.domain.export.MaxCanvasExportDimension
import cg.creamgod.boarderless.domain.export.MaxCanvasExportPixels
import cg.creamgod.boarderless.feature.canvas.CanvasExportRuntime
import kotlinx.coroutines.suspendCancellableCoroutine
import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Window
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.util.UUID
import javax.swing.JOptionPane
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal fun desktopCanvasExportRuntime(window: Window) = CanvasExportRuntime(maxDimension = MaxCanvasExportDimension, maxPixels = MaxCanvasExportPixels) { name, format, canWrite ->
    require(name.length in 1..180 && name.none { it == '/' || it == '\\' || it.code < 32 })
    val initialName = "${name.removeSuffix(".${format.extension}")}-${UUID.randomUUID().toString().take(8)}.${format.extension}"
    var selectedPath: String? = null
    while (canWrite()) {
        val selected = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
            WindowsNativeSaveDialog.show(window, "Export PNG / PDF", initialName, format.extension)
        } else {
            suspendCancellableCoroutine { continuation ->
                var dialog: FileDialog? = null
                continuation.invokeOnCancellation { EventQueue.invokeLater { dialog?.dispose() } }
                EventQueue.invokeLater {
                    if (!continuation.isActive) return@invokeLater
                    try {
                        val picker = FileDialog(window as? Frame, "Export PNG / PDF", FileDialog.SAVE)
                        dialog = picker
                        picker.file = initialName
                        picker.setFilenameFilter { _, file -> file.substringAfterLast('.', "").equals(format.extension, true) }
                        picker.setLocationRelativeTo(window)
                        picker.isVisible = true
                        val path = picker.file?.let { File(picker.directory, it).absolutePath }
                        picker.dispose()
                        if (continuation.isActive) continuation.resume(path)
                    } catch (failure: Exception) {
                        dialog?.dispose()
                        if (continuation.isActive) continuation.resumeWithException(failure)
                    }
                }
            }
        } ?: break
        if (!canWrite()) break
        val path = File(selected).toPath().toAbsolutePath()
        val target = if (path.fileName.toString().endsWith(".${format.extension}", true)) path
            else path.resolveSibling(path.fileName.toString() + ".${format.extension}")
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            val chinese = java.util.Locale.getDefault().language == "zh"
            JOptionPane.showMessageDialog(
                window,
                if (chinese) "檔案已存在，請選擇另一個檔名。" else "This file already exists. Choose another filename.",
                if (chinese) "匯出 PNG／PDF" else "Export PNG / PDF",
                JOptionPane.INFORMATION_MESSAGE,
            )
            continue
        }
        selectedPath = target.toString()
        break
    }
    selectedPath?.let { desktopCanvasExportDestination(it, canWrite) }
}
