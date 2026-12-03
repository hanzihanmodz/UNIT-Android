package com.hanzihan.unit

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var command: Spinner
    private lateinit var args: EditText
    private lateinit var output: TextView
    private lateinit var run: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 16)
        window.navigationBarColor = Color.rgb(12, 12, 16)
        window.decorView.systemUiVisibility = 0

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
            textSize = 26f
            setTextColor(Color.rgb(235, 55, 55))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        content.addView(TextView(this).apply {
            text = "Ultimate Ninja Impact Toolbox • Android Edition"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(4), 0, dp(22))
        })

        label(content, "PILIH TOOL")
        command = Spinner(this)
        val commands = listOf("detect", "unpack", "pack", "exp", "imp", "locate", "md5")
        command.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, commands)
        content.addView(command, matchWrap())

        label(content, "ARGUMEN UNIT")
        args = EditText(this).apply {
            hint = "Contoh: --help atau file.BIN output_folder"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 3
            gravity = Gravity.TOP
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(30, 30, 30))
        }
        content.addView(args, matchWrap())

        run = Button(this).apply {
            text = "JALANKAN UNIT"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 35, 42))
            setOnClickListener { executeUnit() }
        }
        content.addView(run, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18) })

        label(content, "OUTPUT / LOG")
        output = TextView(this).apply {
            text = "UNIT Android siap.\nPilih tool, masukkan argumen, lalu jalankan."
            textSize = 12f
            setTextColor(Color.rgb(210, 210, 210))
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(25, 25, 30))
            typeface = android.graphics.Typeface.MONOSPACE
        }
        content.addView(output, matchWrap())
        setContentView(root)
    }

    private fun executeUnit() {
        val raw = args.text.toString().trim()
        val selected = command.selectedItem.toString()
        val tokens = tokenize(raw)
        val argv = if (tokens.firstOrNull() == selected) tokens else listOf(selected) + tokens
        run.isEnabled = false
        output.text = "Menjalankan $selected ..."
        Thread {
            val result = try { NativeBridge.runUnit(argv.toTypedArray()) }
            catch (e: Throwable) { "Gagal menjalankan engine: ${e.message}" }
            runOnUiThread {
                output.text = result
                run.isEnabled = true
            }
        }.start()
    }

    private fun tokenize(text: String): List<String> {
        val out = mutableListOf<String>()
        val regex = Regex("\"([^\"]*)\"|'([^']*)'|(\\S+)")
        regex.findAll(text).forEach { m -> out.add(m.groups[1]?.value ?: m.groups[2]?.value ?: m.groups[3]?.value ?: "") }
        return out
    }

    private fun label(parent: LinearLayout, value: String) {
        parent.addView(TextView(this).apply {
            text = value
            textSize = 12f
            setTextColor(Color.rgb(235, 75, 75))
            setPadding(0, dp(18), 0, dp(8))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
