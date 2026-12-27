
package com.aipurchasetester.app

import android.content.Context
import android.net.Uri
import java.util.zip.ZipInputStream

data class PurchaseSystemScanResult(
    val detectedSystems: List<String>,
    val evidence: List<String>,
    val details: String
)

class ApkPurchaseSystemScanner(
    private val context: Context
) {

    private val signatures = mapOf(
        "Google Play Billing" to listOf(
            "com/android/billingclient",
            "com.android.billingclient"
        ),
        "Unity IAP" to listOf(
            "com/unity/purchasing",
            "com.unity.purchasing"
        ),
        "RevenueCat" to listOf(
            "com/revenuecat/purchases",
            "com.revenuecat.purchases"
        ),
        "Qonversion" to listOf(
            "com/qonversion",
            "com.qonversion"
        ),
        "Adapty" to listOf(
            "com/adapty",
            "com.adapty"
        ),
        "Amazon In-App Purchasing" to listOf(
            "com/amazon/device/iap",
            "com.amazon.device.iap"
        )
    )

    fun scan(uri: Uri): PurchaseSystemScanResult {
        val detected = linkedSetOf<String>()
        val evidence = linkedSetOf<String>()

        try {
            val input = context.contentResolver
                .openInputStream(uri)
                ?: return emptyResult("No se pudo abrir el APK.")

            input.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entry = zip.nextEntry

                    while (entry != null) {
                        if (
                            !entry.isDirectory &&
                            entry.name.endsWith(".dex", true)
                        ) {
                            val bytes = zip.readBytes()

                            val content = String(
                                bytes,
                                Charsets.ISO_8859_1
                            )

                            signatures.forEach { (system, markers) ->
                                if (markers.any { marker ->
                                        content.contains(
                                            marker,
                                            ignoreCase = true
                                        )
                                    }
                                ) {
                                    detected.add(system)
                                    evidence.add(
                                        "Referencia encontrada en ${entry.name}: $system"
                                    )
                                }
                            }
                        }

                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }

            val details = if (detected.isNotEmpty()) {
                "Se encontraron referencias a posibles sistemas " +
                "de compras. Es necesario confirmar su uso real " +
                "mediante un análisis adicional."
            } else {
                "No se encontraron las referencias conocidas. " +
                "Esto no demuestra que el APK carezca de compras integradas."
            }

            return PurchaseSystemScanResult(
                detectedSystems = detected.toList(),
                evidence = evidence.toList(),
                details = details
            )

        } catch (exception: Exception) {
            return emptyResult(
                "No se pudo completar el análisis: " +
                (exception.message ?: "error desconocido")
            )
        }
    }

    private fun emptyResult(
        message: String
    ): PurchaseSystemScanResult {
        return PurchaseSystemScanResult(
            detectedSystems = emptyList(),
            evidence = emptyList(),
            details = message
        )
    }
}
