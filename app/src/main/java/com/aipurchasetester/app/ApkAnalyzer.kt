
package com.aipurchasetester.app

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import java.io.File

data class ApkAnalysisResult(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val permissions: List<String>,
    val applicationName: String
)

class ApkAnalyzer(private val context: Context) {

    fun analyze(uri: Uri): ApkAnalysisResult? {
        var temporaryFile: File? = null

        return try {
            val input = context.contentResolver
                .openInputStream(uri) ?: return null

            temporaryFile = File.createTempFile(
                "apk_analysis_",
                ".apk",
                context.cacheDir
            )

            input.use { source ->
                temporaryFile.outputStream().use { destination ->
                    source.copyTo(destination)
                }
            }

            val packageInfo = context.packageManager
                .getPackageArchiveInfo(
                    temporaryFile.absolutePath,
                    PackageManager.GET_PERMISSIONS
                ) ?: return null

            val appInfo = packageInfo.applicationInfo

            appInfo?.sourceDir = temporaryFile.absolutePath
            appInfo?.publicSourceDir = temporaryFile.absolutePath

            val appName = if (appInfo != null) {
                context.packageManager
                    .getApplicationLabel(appInfo)
                    .toString()
            } else {
                packageInfo.packageName
            }

            ApkAnalysisResult(
                packageName = packageInfo.packageName,
                versionName = packageInfo.versionName ?: "Desconocida",
                versionCode = packageInfo.longVersionCode,
                permissions = packageInfo.requestedPermissions
                    ?.toList() ?: emptyList(),
                applicationName = appName
            )

        } catch (exception: Exception) {
            null
        } finally {
            temporaryFile?.delete()
        }
    }
}
