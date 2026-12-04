package com.hanzihan.unit

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.widget.*
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var importButton: Button
    private lateinit var exportButton: Button
    private var selectedGameAsset: File? = null
    private var selectedGlb: File? = null
    private var pendingOutput: File? = null
    private var mode = "import"
    private var importStep = 0

    companion object {
        private const val PICK_GAME = 1001
        private const val PICK_GLB = 1002
        private const val SAVE_IMPORT = 1003
        private const val PICK_EXPORT_ASSET = 1004
        private const val SAVE_EXPORT = 1005
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 16)
        window.navigationBarColor = Color.rgb(12, 12, 16)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(Color.rgb(12, 12, 16))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(TextView(this).apply {
            text = "UNIT ANDROID"
            textSize = 28f
            setTextColor(Color.rgb(235, 55, 55))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        content.addView(TextView(this).apply {
            text = "NARUTO ULTIMATE NINJA IMPACT • ASSET TOOLBOX"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, dp(24))
        })

        val cards = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        importButton = makeButton("IMPORT", true) { showImportInfo() }
        exportButton = makeButton("EXPORT", false) { startExportPicker() }
        cards.addView(importButton, LinearLayout.LayoutParams(0, dp(54), 1f).apply { rightMargin = dp(6) })
        cards.addView(exportButton, LinearLayout.LayoutParams(0, dp(54), 1f).apply { leftMargin = dp(6) })
        content.addView(cards)

        label(content, "IMPORT • 3D MODEL")
        content.addView(TextView(this).apply {
            text = "Masukkan model 3D berformat GLB ke aset game. Untuk karakter/effect, pilih juga file aset game asli sebagai base."
            textSize = 13f
            setTextColor(Color.LTGRAY)
        })
        content.addView(makeButton("PILIH FILE MODEL 3D (.GLB)", true) { pick(PICK_GLB, arrayOf("model/gltf-binary", "application/octet-stream")) },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12) })
        content.addView(makeButton("PILIH ASET GAME ASLI (BASE)", false) { pick(PICK_GAME, arrayOf("*/*")) },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
        content.addView(makeButton("IMPORT MODEL KE ASET GAME", true) { createImportOutput() },
            LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(16) })

        label(content, "EXPORT • GAME ASSET")
        content.addView(TextView(this).apply {
            text = "Ekspor file aset game yang didukung UNIT menjadi model GLB untuk dibuka atau diedit dengan aplikasi 3D yang kompatibel."
            textSize = 13f
            setTextColor(Color.LTGRAY)
        })
        content.addView(makeButton("PILIH ASET GAME UNTUK EXPORT", false) { startExportPicker() },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12) })
        content.addView(makeButton("EXPORT KE FILE GLB", true) { createExportOutput() },
            LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(8) })

        label(content, "STATUS")
        output = TextView(this).apply {
            text = "UNIT Android siap.\nPilih Import atau Export untuk memulai."
            textSize = 13f
            setTextColor(Color.rgb(220, 220, 220))
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(25, 25, 30))
            typeface = android.graphics.Typeface.MONOSPACE
        }
        content.addView(output, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        setContentView(root)
    }

    private fun showImportInfo() {
        mode = "import"
        output.text = "IMPORT MODEL 3D\n1. Pilih model .glb.\n2. Pilih aset game asli sebagai base (disarankan untuk karakter/effect).\n3. Tekan IMPORT MODEL KE ASET GAME."
        importButton.setBackgroundColor(Color.rgb(190, 35, 42))
        exportButton.setBackgroundColor(Color.rgb(55, 55, 60))
    }

    private fun startExportPicker() {
        mode = "export"
        importButton.setBackgroundColor(Color.rgb(55, 55, 60))
        exportButton.setBackgroundColor(Color.rgb(190, 35, 42))
        pick(PICK_EXPORT_ASSET, arrayOf("*/*"))
    }

    private fun pick(request: Int, types: Array<String>) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (types.size == 1) types[0] else "*/*"
            if (types.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, types)
        }
        startActivityForResult(intent, request)
    }

    @Deprecated("Legacy activity result API is used for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            when (requestCode) {
                PICK_GLB -> {
                    selectedGlb = copyToCache(uri, "import_model.glb")
                    output.text = "Model 3D dipilih: ${displayName(uri)}"
                }
                PICK_GAME -> {
                    selectedGameAsset = copyToCache(uri, "base_game_asset.bin")
                    output.text = "Aset game base dipilih: ${displayName(uri)}"
                }
                PICK_EXPORT_ASSET -> {
                    selectedGameAsset = copyToCache(uri, "game_asset_to_export.bin")
                    output.text = "Aset game untuk export dipilih: ${displayName(uri)}"
                }
                SAVE_IMPORT -> runImport(uri)
                SAVE_EXPORT -> runExport(uri)
            }
        } catch (e: Exception) {
            output.text = "Tidak dapat membuka file: ${e.message}"
        }
    }

    private fun createImportOutput() {
        val model = selectedGlb
        if (model == null) {
            output.text = "Pilih file model GLB terlebih dahulu."
            return
        }
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, "imported_model.bin")
        }
        startActivityForResult(intent, SAVE_IMPORT)
    }

    private fun createExportOutput() {
        if (selectedGameAsset == null) {
            output.text = "Pilih aset game yang ingin diekspor terlebih dahulu."
            return
        }
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "model/gltf-binary"
            putExtra(Intent.EXTRA_TITLE, "exported_model.glb")
        }
        startActivityForResult(intent, SAVE_EXPORT)
    }

    private fun runImport(destination: Uri) {
        val model = selectedGlb ?: return
        val base = selectedGameAsset
        val out = File(cacheDir, "import_result.bin")
        pendingOutput = out
        val argv = mutableListOf("imp", "mdl", "-i", model.absolutePath, "-o", out.absolutePath)
        if (base != null) {
            argv.add("-b")
            argv.add(base.absolutePath)
        }
        execute(argv.toTypedArray(), "Mengimpor model 3D...") {
            if (out.exists() && out.length() > 0) {
                contentResolver.openOutputStream(destination, "w")!!.use { sink -> FileInputStream(out).use { it.copyTo(sink) } }
                "IMPORT SELESAI\nFile hasil disimpan ke lokasi yang kamu pilih."
            } else it + "\nBelum ada file hasil. Periksa format model dan base asset."
        }
    }

    private fun runExport(destination: Uri) {
        val input = selectedGameAsset ?: return
        val out = File(cacheDir, "export_result.glb")
        pendingOutput = out
        execute(arrayOf("exp", "-i", input.absolutePath, "-o", out.absolutePath), "Mengekspor aset game...") {
            if (out.exists() && out.length() > 0) {
                contentResolver.openOutputStream(destination, "w")!!.use { sink -> FileInputStream(out).use { it.copyTo(sink) } }
                "EXPORT SELESAI\nFile GLB disimpan ke lokasi yang kamu pilih."
            } else it + "\nBelum ada file GLB. File mungkin tidak didukung oleh engine."
        }
    }

    private fun execute(argv: Array<String>, loading: String, finish: (String) -> String) {
        output.text = loading
        setBusy(true)
        Thread {
            val result = try { NativeBridge.runUnit(argv) }
            catch (e: Throwable) { "Gagal menjalankan engine: ${e.message}" }
            val finalText = try { finish(result) } catch (e: Exception) { "$result\nGagal menyimpan hasil: ${e.message}" }
            runOnUiThread {
                output.text = finalText
                setBusy(false)
            }
        }.start()
    }

    private fun setBusy(busy: Boolean) {
        importButton.isEnabled = !busy
        exportButton.isEnabled = !busy
    }

    private fun copyToCache(uri: Uri, name: String): File {
        val target = File(cacheDir, name)
        contentResolver.openInputStream(uri)!!.use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        }
        return target
    }

    private fun displayName(uri: Uri): String = uri.lastPathSegment ?: "file dipilih"

    private fun makeButton(title: String, primary: Boolean, action: () -> Unit) =
        Button(this).apply {
            text = title
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(if (primary) Color.rgb(190, 35, 42) else Color.rgb(55, 55, 60))
            setOnClickListener { action() }
        }

    private fun label(parent: LinearLayout, value: String) {
        parent.addView(TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(Color.rgb(235, 75, 75))
            setPadding(0, dp(22), 0, dp(8))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
