package cg.creamgod.boarderless

import com.sun.jna.Function
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.platform.win32.Guid.GUID
import com.sun.jna.platform.win32.Ole32
import com.sun.jna.platform.win32.WTypes
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executors
import java.awt.Window
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Windows 10/11 Common Item Dialog (IFileSaveDialog), not AWT's legacy WFileDialogPeer. */
internal object WindowsNativeSaveDialog {
    private val sta = Executors.newSingleThreadExecutor { task -> Thread(task, "BoarderLess native save dialog").apply { isDaemon = true } }

    suspend fun show(parent: Window, title: String, fileName: String, extension: String): String? = suspendCancellableCoroutine { continuation ->
        sta.execute {
            var initialized = false
            try {
                val init = Ole32.INSTANCE.CoInitializeEx(null, Ole32.COINIT_APARTMENTTHREADED).toInt()
                check(init >= 0 || init == RPC_E_CHANGED_MODE) { "COM initialization failed: 0x%08x".format(init) }
                initialized = init >= 0
                val selected = showOnSta(parent, title, fileName, extension)
                if (continuation.isActive) continuation.resume(selected)
            } catch (failure: Throwable) {
                if (continuation.isActive) continuation.resumeWithException(failure)
            } finally {
                if (initialized) Ole32.INSTANCE.CoUninitialize()
            }
        }
    }

    private fun showOnSta(parent: Window, title: String, fileName: String, extension: String): String? {
        val result = PointerByReference()
        val hr = Ole32.INSTANCE.CoCreateInstance(
            CLSID_FileSaveDialog, null, WTypes.CLSCTX_INPROC_SERVER, IID_IFileSaveDialog, result,
        ).toInt()
        check(hr >= 0) { "Creating IFileSaveDialog failed: 0x%08x".format(hr) }
        val dialog = ComObject(result.value)
        try {
            dialog.setTitle(title)
            dialog.setFileName(fileName)
            dialog.setSingleExtensionFilter(extension)
            dialog.enableModernSaveOptions()
            val ownerHwnd = runCatching { Pointer(Native.getComponentID(parent)) }.getOrNull()
            val shown = dialog.show(ownerHwnd)
            if (shown == ERROR_CANCELLED) return null
            check(shown >= 0) { "IFileSaveDialog.Show failed: 0x%08x".format(shown) }
            val shellItem = dialog.result()
            try {
                val name = shellItem.fileSystemPath()
                return name.takeIf { it.isNotBlank() }
            } finally { shellItem.close() }
        } finally { dialog.close() }
    }

    private class ComObject(private val pointer: Pointer) : AutoCloseable {
        private fun method(index: Int): Function {
            val vtable = pointer.getPointer(0)
            return Function.getFunction(vtable.getPointer(index.toLong() * Native.POINTER_SIZE), Function.ALT_CONVENTION)
        }
        fun call(index: Int, vararg args: Any?): Int = method(index).invokeInt(arrayOf(pointer, *args))
        fun check(index: Int, vararg args: Any?) {
            val hr = call(index, *args)
            check(hr >= 0) { "IFileDialog method $index failed: 0x%08x".format(hr) }
        }
        fun setTitle(value: String) = check(17, WString(value))
        fun setFileName(value: String) = check(15, WString(value))
        fun setSingleExtensionFilter(extension: String) {
            val spec = Memory((Native.POINTER_SIZE * 2).toLong())
            val description = Memory((extension.length + 8L) * 2).apply { setWideString(0, "${extension.uppercase()} files") }
            val pattern = Memory((extension.length + 4L) * 2).apply { setWideString(0, "*.$extension") }
            spec.setPointer(0, description)
            spec.setPointer(Native.POINTER_SIZE.toLong(), pattern)
            check(4, 1, spec)
            check(5, 1)
        }
        fun enableModernSaveOptions() {
            val options = IntByReference()
            check(10, options)
            check(9, options.value or FOS_FORCEFILESYSTEM or FOS_PATHMUSTEXIST or FOS_NOCHANGEDIR or FOS_NOREADONLYRETURN)
        }
        fun show(ownerHwnd: Pointer?): Int = call(3, ownerHwnd)
        fun result(): ComObject {
            val item = PointerByReference()
            check(20, item)
            return ComObject(item.value)
        }
        fun fileSystemPath(): String {
            val value = PointerByReference()
            check(5, SIGDN_FILESYSPATH, value)
            val path = value.value.getWideString(0)
            Ole32.INSTANCE.CoTaskMemFree(value.value)
            return path
        }
        override fun close() { runCatching { method(2).invokeInt(arrayOf(pointer)) } }
    }

    private const val ERROR_CANCELLED = 0x800704C7.toInt()
    private const val RPC_E_CHANGED_MODE = 0x80010106.toInt()
    private const val SIGDN_FILESYSPATH = 0x80058000.toInt()
    private const val FOS_NOCHANGEDIR = 0x00000008
    private const val FOS_NOREADONLYRETURN = 0x00008000
    private const val FOS_PATHMUSTEXIST = 0x00000800
    private const val FOS_FORCEFILESYSTEM = 0x00000040
    private val CLSID_FileSaveDialog = GUID("{c0b4e2f3-ba21-4773-8dba-335ec946eb8b}")
    private val IID_IFileSaveDialog = GUID("{84bccd23-5fde-4cdb-aea4-af64b83d78ab}")
    private val IID_IShellItem = GUID("{43826d1e-e718-42ee-bc55-a1e261c37bfe}")
}
