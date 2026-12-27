
package com.aipurchasetester.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(13, 13, 20)
    private val purpleColor = Color.rgb(145, 85, 255)
    private val secondaryColor = Color.rgb(27, 25, 39)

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
            showMessage("Importación de APK: próximamente.")
        }

        addButton(content, "Iniciar análisis de seguridad") {
            showMessage("Primero selecciona una aplicación para analizar.")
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
        val space = android.view.View(this)

        parent.addView(
            space,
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
