package com.smartdoctor.pro.system

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.smartdoctor.pro.data.ScanItem
import com.smartdoctor.pro.data.ScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Safe storage inspection through Android's Storage Access Framework.
 * This class deliberately does not delete or modify user files.
 */
class FileCleaner(private val context: Context) {
    suspend fun scan(treeUri: Uri): ScanResult = withContext(Dispatchers.IO) {
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: return@withContext ScanResult(0, 0, 0, emptyList(), listOf("Не удалось открыть выбранную папку"))

        var files = 0
        var dirs = 0
        var total = 0L
        val large = mutableListOf<ScanItem>()
        val errors = mutableListOf<String>()
        val stack = ArrayDeque<DocumentFile>()
        stack.add(root)

        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            try {
                if (current.isDirectory) {
                    dirs++
                    current.listFiles().forEach { child ->
                        if (child.isDirectory) stack.add(child)
                        else {
                            files++
                            val size = child.length().coerceAtLeast(0L)
                            total += size
                            if (size >= LARGE_FILE_BYTES) {
                                large += ScanItem(
                                    name = child.name ?: "Без имени",
                                    uri = child.uri.toString(),
                                    sizeBytes = size,
                                    mimeType = child.type,
                                    isDirectory = false
                                )
                            }
                        }
                    }
                } else {
                    files++
                    val size = current.length().coerceAtLeast(0L)
                    total += size
                    if (size >= LARGE_FILE_BYTES) {
                        large += ScanItem(current.name ?: "Без имени", current.uri.toString(), size, current.type, false)
                    }
                }
            } catch (e: SecurityException) {
                errors += "Нет доступа: ${current.name ?: current.uri}"
            } catch (e: Exception) {
                errors += "Не удалось прочитать: ${current.name ?: current.uri}"
            }
        }

        ScanResult(files, dirs, total, large.sortedByDescending { it.sizeBytes }.take(50), errors)
    }

    companion object { private const val LARGE_FILE_BYTES = 100L * 1024L * 1024L }
}
