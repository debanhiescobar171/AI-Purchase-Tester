
package com.aipurchasetester.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns

data class ApkFileInfo(
    val name: String,
    val size: Long,
    val uri: Uri
)

class ApkImporter(private val context: Context) {

    fun createPickerIntent(): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf("application/vnd.android.package-archive")
            )
        }
    }

    fun readApkInfo(uri: Uri): ApkFileInfo? {
        return try {
            var fileName = "archivo.apk"
            var fileSize = 0L

            context.contentResolver.query(
                uri,
                arrayOf(
                    OpenableColumns.DISPLAY_NAME,
                    OpenableColumns.SIZE
                ),
                null,
                null,
                null
            )?.use { cursor ->

                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                    )

                    val sizeIndex = cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                    if (nameIndex >= 0) {
                        fileName = cursor.getString(nameIndex)
                            ?: fileName
                    }

                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        fileSize = cursor.getLong(sizeIndex)
                    }
                }
            }

            if (!fileName.endsWith(".apk", ignoreCase = true)) {
                return null
            }

            ApkFileInfo(
                name = fileName,
                size = fileSize,
                uri = uri
            )

        } catch (exception: Exception) {
            null
        }
    }
}
