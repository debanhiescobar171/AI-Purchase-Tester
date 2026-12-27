
package com.aipurchasetester.app

import android.content.Context
import android.content.pm.PackageManager

data class InstalledApp(
    val name: String,
    val packageName: String
)

class AppScanner(private val context: Context) {

    fun getInstalledApps(): List<InstalledApp> {
        val packageManager = context.packageManager

        return packageManager
            .getInstalledApplications(PackageManager.GET_META_DATA)
            .map { application ->
                InstalledApp(
                    name = packageManager
                        .getApplicationLabel(application)
                        .toString(),
                    packageName = application.packageName
                )
            }
            .sortedBy { it.name.lowercase() }
    }
}
