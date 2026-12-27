
package com.aipurchasetester.app

data class BillingDetectionResult(
    val detected: Boolean,
    val systems: List<String>,
    val details: String
)

class BillingDetector {

    fun analyze(permissions: List<String>): BillingDetectionResult {

        val systems = mutableListOf<String>()

        val hasGoogleBilling = permissions.any {
            it == "com.android.vending.BILLING"
        }

        if (hasGoogleBilling) {
            systems.add("Google Play Billing")
        }

        val details = if (hasGoogleBilling) {
            "El APK declara el permiso de facturación de Google Play. " +
            "Esto indica una posible integración, pero no confirma " +
            "que el sistema esté activo ni cómo valida las compras."
        } else {
            "No se encontró el permiso de Google Play Billing. " +
            "El APK podría utilizar otro sistema de compras o no " +
            "tener compras integradas."
        }

        return BillingDetectionResult(
            detected = systems.isNotEmpty(),
            systems = systems,
            details = details
        )
    }
}
