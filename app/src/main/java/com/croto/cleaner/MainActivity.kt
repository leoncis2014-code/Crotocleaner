
package com.croto.cleaner

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private val navy = Color.rgb(6, 27, 69)
    private val blue = Color.rgb(0, 92, 210)
    private val electric = Color.rgb(0, 170, 245)
    private val pale = Color.rgb(224, 246, 255)
    private val white = Color.WHITE

    private var stage = 0
    private val selectedFiles = mutableListOf<Uri>()
    private val checks = mutableMapOf<String, CheckBox>()

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun base(title: String): LinearLayout {
        val outer = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
            setPadding(dp(20), dp(24), dp(20), dp(18))
        }

        val heading = TextView(this@MainActivity).apply {
            text = title
            textSize = 25f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(18))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        outer.addView(heading)

        val scroll = ScrollView(this@MainActivity)

        content = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(12))
        }

        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(outer)
        return outer
    }

    private fun showHome() {
        base("CROTO CLEANER")

        addText(
            "Tu ayudante para cuidar y ordenar el dispositivo.",
            16, pale, center = true
        )

        addButton("🧹  Limpieza general") {
            stage = 0
            showStage()
        }

        addButton("🔋  Batería") {
            showBattery()
        }

        addButton("🚀  Liberar memoria RAM (más fluido)") {
            showRam()
        }

        addButton("🚪  Salir") {
            finish()
        }

        addText(
            "Versión inicial · Las acciones importantes siempre requieren tu confirmación.",
            12, pale, center = true
        )
    }

    private fun showStage() {
        when (stage) {
            0 -> stageWelcome()
            1 -> stageApps()
            2 -> stageFiles()
            3 -> stageCache()
            4 -> stageBattery()
            5 -> stageRam()
            else -> stageFinish()
        }
    }

    private fun stageWelcome() {
        base("Limpieza general · 1 de 7")

        addText(
            "Hola, bienvenido al asistente de limpieza general del dispositivo.",
            20, white, center = true
        )

        addText(
            "Vamos a revisar distintas opciones. Vos decidís qué hacer; Croto Cleaner no borrará ni cambiará nada sin tu confirmación.",
            16, pale
        )

        addButton("Siguiente") {
            stage = 1
            showStage()
        }

        addButton("Volver al inicio") {
            showHome()
        }
    }

    private fun stageApps() {
        base("Aplicaciones · 2 de 7")

        addText(
            "Podés revisar aplicaciones instaladas y abrir sus ajustes. Android no permite que una app normal deshabilite por sí sola otras aplicaciones del sistema.",
            14, pale
        )

        appChoice(
            "Google TV",
            "Sirve para descubrir películas, series y contenido para ver. Si no lo usás, podés revisar su ficha en Ajustes."
        )

        appChoice(
            "YouTube",
            "Permite mirar videos. Deshabilitarla puede quitar el acceso directo y algunas funciones."
        )

        appChoice(
            "Google Play Música (si aparece)",
            "Aplicación antigua para reproducir música. Puede que ya no esté disponible en tu teléfono."
        )

        addButton("Abrir ajustes de aplicaciones") {
            try {
                startActivity(
                    Intent(android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                )
            } catch (_: Exception) {
                toast("No se pudieron abrir los ajustes.")
            }
        }

        addButton("Siguiente") {
            stage = 2
            showStage()
        }

        addButton("Atrás") {
            stage = 0
            showStage()
        }
    }

    private fun appChoice(name: String, description: String) {
        val row = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(blue)
        }

        val cb = CheckBox(this@MainActivity).apply {
            text = name
            setTextColor(white)
            textSize = 16f
            buttonTintList =
                android.content.res.ColorStateList.valueOf(electric)
        }

        row.addView(cb)

        val detail = TextView(this@MainActivity).apply {
            text = description
            setTextColor(pale)
            textSize = 13f
            visibility = View.GONE
            setPadding(dp(28), 0, 0, dp(4))
        }

        row.addView(detail)

        val explain = TextView(this@MainActivity).apply {
            text = "⌄ ¿Qué hace esta aplicación?"
            setTextColor(white)
            textSize = 14f
            setPadding(dp(28), dp(4), 0, dp(4))
        }

        explain.setOnClickListener {
            detail.visibility =
                if (detail.visibility == View.VISIBLE) View.GONE
                else View.VISIBLE
        }

        row.addView(explain)
        content.addView(row, marginParams())
        checks[name] = cb
    }

    private fun stageFiles() {
        base("Archivos · 3 de 7")

        addText(
            "Elegí archivos que quieras revisar. El selector de Android te permite elegirlos; Croto Cleaner no puede explorar ni borrar tus carpetas privadas automáticamente.",
            14, pale
        )

        addButton("Seleccionar archivos para revisar") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }

            try {
                startActivityForResult(intent, 41)
            } catch (_: Exception) {
                toast("No se pudo abrir el selector.")
            }
        }

        addText(
            if (selectedFiles.isEmpty())
                "Todavía no seleccionaste archivos."
            else
                "Archivos seleccionados: ${selectedFiles.size}. Todavía no se borró nada.",
            14, white
        )

        addText(
            "Consejo: revisá el nombre y la ubicación antes de eliminar cualquier archivo. No selecciones fotos personales si querés conservarlas.",
            13, pale
        )

        addButton("Siguiente") {
            stage = 3
            showStage()
        }

        addButton("Atrás") {
            stage = 1
            showStage()
        }
    }

    @Deprecated("Deprecated in Android but kept for broad compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 41 &&
            resultCode == Activity.RESULT_OK &&
            data != null
        ) {
            selectedFiles.clear()

            data.clipData?.let { clip ->
                for (i in 0 until clip.itemCount) {
                    selectedFiles.add(clip.getItemAt(i).uri)
                }
            }

            if (data.clipData == null) {
                data.data?.let { selectedFiles.add(it) }
            }

            toast("Seleccionaste ${selectedFiles.size} archivo(s). No se borró nada.")

            if (stage == 2) {
                showStage()
            }
        }
    }

    private fun stageCache() {
        base("Caché · 4 de 7")

        addText(
            "La caché guarda datos temporales para que algunas aplicaciones abran más rápido. Si la borrás desde los ajustes de una app, puede tardar más en cargar la próxima vez.",
            15, pale
        )

        addCheck("Quiero revisar el almacenamiento de las aplicaciones")

        addText(
            "Android no permite que Croto Cleaner borre la caché privada de todas las aplicaciones directamente. Te llevaremos a los ajustes oficiales.",
            13, white
        )

        addButton("Abrir ajustes de almacenamiento") {
            try {
                startActivity(
                    Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                )
            } catch (_: Exception) {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS)
                )
            }
        }

        addButton("Siguiente") {
            stage = 4
            showStage()
        }

        addButton("Atrás") {
            stage = 2
            showStage()
        }
    }

    private fun stageBattery() {
        base("Batería · 5 de 7")
        showBatteryInfo()

        addButton("Siguiente") {
            stage = 5
            showStage()
        }

        addButton("Atrás") {
            stage = 3
            showStage()
        }
    }

    private fun showBattery() {
        base("Batería")
        showBatteryInfo()

        addButton("Volver al inicio") {
            showHome()
        }
    }

    private fun showBatteryInfo() {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager

        val pct = bm.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )

        val statusIntent = registerReceiver(
            null,
            android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val status = statusIntent?.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        ) ?: -1

        val charging =
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        addText(
            "Nivel de batería: ${if (pct in 0..100) "$pct%" else "No disponible"}",
            21, white, center = true
        )

        addText(
            if (charging)
                "Estado: cargando o completamente cargada."
            else
                "Estado: no está cargando.",
            15, pale
        )

        addText(
            "Consejo: bajá el brillo, activá el ahorro de batería cuando lo necesites y revisá qué aplicaciones consumen más energía en Ajustes.",
            14, pale
        )

        addButton("Ver uso de batería en Ajustes") {
            try {
                startActivity(
                    Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)
                )
            } catch (_: Exception) {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS)
                )
            }
        }
    }

    private fun stageRam() {
        base("Memoria RAM · 6 de 7")
        showRamInfo()

        addButton("Siguiente") {
            stage = 6
            showStage()
        }

        addButton("Atrás") {
            stage = 4
            showStage()
        }
    }

    private fun showRam() {
        base("Memoria RAM")
        showRamInfo()

        addButton("Volver al inicio") {
            showHome()
        }
    }

    private fun showRamInfo() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)

        val total = info.totalMem / (1024 * 1024)
        val avail = info.availMem / (1024 * 1024)
        val used = (info.totalMem - info.availMem) / (1024 * 1024)

        addText("RAM total aproximada: ${total} MB", 17, white)
        addText("En uso aproximado: ${used} MB", 17, white)
        addText("Disponible aproximada: ${avail} MB", 17, white)

        addText(
            "Android administra la RAM automáticamente. Forzar el cierre de otras aplicaciones puede hacer que se vuelvan a abrir y no siempre mejora la velocidad.",
            14, pale
        )

        addButton("Ver aplicaciones en Ajustes") {
            try {
                startActivity(
                    Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS)
                )
            } catch (_: Exception) {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS)
                )
            }
        }
    }

    private fun stageFinish() {
        base("Optimizar ahora · 7 de 7")

        addText("¡Revisión terminada!", 24, white, center = true)

        addText(
            "Ya revisaste batería, memoria y opciones de limpieza. En esta versión inicial no se ejecutan borrados automáticos ni se deshabilitan aplicaciones: cada cambio se hace desde las pantallas oficiales de Android.",
            15, pale
        )

        addButton("Continuar hacia batería") {
            showBattery()
        }

        addButton("Volver al inicio") {
            showHome()
        }

        addText(
            "Para reiniciar, usá el menú de encendido del teléfono. Una aplicación normal no puede reiniciar el dispositivo silenciosamente.",
            13, pale
        )
    }

    private fun addText(
        value: String,
        size: Int,
        color: Int,
        center: Boolean = false
    ) {
        val t = TextView(this@MainActivity).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)

            if (center) {
                gravity = Gravity.CENTER
            }

            setPadding(dp(8), dp(10), dp(8), dp(10))
        }

        content.addView(t, marginParams())
    }

    private fun addButton(label: String, action: () -> Unit) {
        val b = Button(this@MainActivity).apply {
            text = label
            textSize = 15f
            isAllCaps = false
            setTextColor(white)

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(electric)

            setOnClickListener {
                action()
            }
        }

        content.addView(b, marginParams())
    }

    private fun addCheck(label: String) {
        val c = CheckBox(this@MainActivity).apply {
            text = label
            setTextColor(white)

            buttonTintList =
                android.content.res.ColorStateList.valueOf(electric)
        }

        content.addView(c, marginParams())
    }

    private fun marginParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(10)
        }
    }

    private fun dp(v: Int): Int {
        return (v * this@MainActivity.resources.displayMetrics.density).toInt()
    }

    private fun toast(s: String) {
        Toast.makeText(
            this@MainActivity,
            s,
            Toast.LENGTH_SHORT
        ).show()
    }
}
