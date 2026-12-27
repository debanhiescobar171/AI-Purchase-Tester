
package com.aipurchasetester.app

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(13, 13, 20)
    private val purpleColor = Color.rgb(145, 85, 255)
    private val secondaryColor = Color.rgb(27, 25, 39)

    private val apkRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            setPadding(22, 28, 22, 20)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "AI PURCHASE TESTER"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Auditoría de seguridad de compras"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        content.addView(title)
        content.addView(subtitle)

        addSpace(content, 30)

        addSection(
            content,
            "ANÁLISIS DE APLICACIONES",
            "Explora aplicaciones instaladas y analiza APK propios."
        )

        addButton(content, "Aplicaciones instaladas") {
            showInstalledApps()
        }

        addButton(content, "Importar archivo APK") {
            openApkPicker()
        }

        addButton(content, "Iniciar análisis de seguridad") {
            showMessage("Importa un APK para comenzar el análisis.")
        }

        addSpace(content, 25)

        addSection(
            content,
            "LABORATORIO DE COMPRAS",
            "Pruebas controladas para aplicaciones propias compatibles."
        )

        addButton(content, "Abrir laboratorio de pruebas") {
            showMessage("Laboratorio de pruebas: próximamente.")
        }

        addButton(content, "Consultar resultados") {
            showMessage("Todavía no hay resultados.")
        }

        addSpace(content, 25)

        addSection(
            content,
            "INFORMES",
            "Consulta los diagnósticos y resultados de auditoría."
        )

        addButton(content, "Ver informes") {
            showMessage("Los informes estarán disponibles próximamente.")
        }

        addSpace(content, 30)

        val footer = TextView(this).apply {
            text = "AI Purchase Tester • Versión 1.0"
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        content.addView(footer)
        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
    }

    private fun openApkPicker() {
        try {
            val intent = ApkImporter(this).createPickerIntent()
            startActivityForResult(intent, apkRequestCode)
        } catch (exception: Exception) {
            showMessage("No se pudo abrir el selector de archivos.")
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (
            requestCode == apkRequestCode &&
            resultCode == RESULT_OK
        ) {
            val uri = data?.data ?: return
            analyzeSelectedApk(uri)
        }
    }

    private fun analyzeSelectedApk(uri: android.net.Uri) {

        val progress = ProgressDialog(this).apply {
            setMessage("Analizando APK...")
            setCancelable(false)
            show()
        }

        Thread {
            try {
                val apkResult = ApkAnalyzer(this).analyze(uri)

                val purchaseResult =
                    ApkPurchaseSystemScanner(this).scan(uri)

                runOnUiThread {
                    if (isFinishing || isDestroyed) {
                        progress.dismiss()
                        return@runOnUiThread
                    }

                    progress.dismiss()

                    if (apkResult == null) {
                        showMessage(
                            "No se pudo analizar el archivo. " +
                            "Comprueba que sea un APK válido."
                        )
                        return@runOnUiThread
                    }

                    showAnalysisResult(
                        apkResult,
                        purchaseResult
                    )
                }

            } catch (exception: Exception) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        progress.dismiss()
                        showMessage(
                            "Ocurrió un error durante el análisis."
                        )
                    }
                }
            }
        }.start()
    }

    private fun showAnalysisResult(
        result: ApkAnalysisResult,
        purchaseScan: PurchaseSystemScanResult
    ) {

        val billing = BillingDetector().analyze(
            result.permissions
        )

        val allSystems = (
            billing.systems + purchaseScan.detectedSystems
        ).distinct()

        val billingSystems = if (allSystems.isEmpty()) {
            "No se identificaron sistemas conocidos."
        } else {
            allSystems.joinToString("\n") {
                "• $it"
            }
        }

        val evidence = if (purchaseScan.evidence.isEmpty()) {
            "No se encontraron referencias de bibliotecas conocidas."
        } else {
            purchaseScan.evidence.joinToString("\n") {
                "• $it"
            }
        }

        val permissions = if (result.permissions.isEmpty()) {
            "No declara permisos."
        } else {
            result.permissions.joinToString("\n") {
                "• $it"
            }
        }

        val message = """
            APLICACIÓN

            Nombre: ${result.applicationName}

            Identificador:
            ${result.packageName}

            Versión: ${result.versionName}
            Código: ${result.versionCode}


            SISTEMAS DE COMPRAS DETECTADOS

            $billingSystems


            EVIDENCIAS DEL ANÁLISIS

            $evidence


            DIAGNÓSTICO

            ${billing.details}

            ${purchaseScan.details}


            PERMISOS DECLARADOS

            $permissions
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Informe del APK")
            .setMessage(message)
            .setPositiveButton("Aceptar", null)
            .show()
    }

    private fun showInstalledApps() {
        try {
            val apps = AppScanner(this).getInstalledApps()

            if (apps.isEmpty()) {
                showMessage("No se encontraron aplicaciones.")
                return
            }

            val appNames = apps.map {
                "${it.name}\n${it.packageName}"
            }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Aplicaciones instaladas (${apps.size})")
                .setItems(appNames) { _, position ->
                    val selected = apps[position]

                    AlertDialog.Builder(this)
                        .setTitle(selected.name)
                        .setMessage(
                            "Identificador:\n${selected.packageName}"
                        )
                        .setPositiveButton("Aceptar", null)
                        .show()
                }
                .setNegativeButton("Cerrar", null)
                .show()

        } catch (exception: Exception) {
            showMessage("No se pudieron consultar las aplicaciones.")
        }
    }

    private fun addSection(
        parent: LinearLayout,
        heading: String,
        description: String
    ) {
        val title = TextView(this).apply {
            text = heading
            textSize = 17f
            setTextColor(purpleColor)
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 7, 0, 10)
        }

        parent.addView(title)
        parent.addView(detail)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(secondaryColor)
            setPadding(14, 17, 14, 17)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                action()
            }
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 5, 0, 9)
        parent.addView(button, params)
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun showMessage(message: String) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}
