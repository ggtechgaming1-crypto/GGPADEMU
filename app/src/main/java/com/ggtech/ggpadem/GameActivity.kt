package com.ggtech.ggpadem

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.swordfish.libretrodroid.GLRetroView
import com.swordfish.libretrodroid.GLRetroViewData
import java.io.File

/** Virtual button. x/y are fractions of the screen so layouts survive rotation/resize. */
private data class Btn(val id: String, val label: String, val key: Int, val dx: Float, val dy: Float)

class GameActivity : AppCompatActivity() {

    // Neo Geo A,B,C,D map to RetroPad B,A,Y,X in FBNeo
    private val buttons = listOf(
        Btn("up", "^", KeyEvent.KEYCODE_DPAD_UP, .12f, .50f),
        Btn("down", "v", KeyEvent.KEYCODE_DPAD_DOWN, .12f, .86f),
        Btn("left", "<", KeyEvent.KEYCODE_DPAD_LEFT, .04f, .68f),
        Btn("right", ">", KeyEvent.KEYCODE_DPAD_RIGHT, .20f, .68f),
        Btn("a", "A", KeyEvent.KEYCODE_BUTTON_B, .70f, .78f),
        Btn("b", "B", KeyEvent.KEYCODE_BUTTON_A, .79f, .64f),
        Btn("c", "C", KeyEvent.KEYCODE_BUTTON_Y, .88f, .50f),
        Btn("d", "D", KeyEvent.KEYCODE_BUTTON_X, .79f, .86f),
        Btn("coin", "COIN", KeyEvent.KEYCODE_BUTTON_SELECT, .42f, .90f),
        Btn("start", "START", KeyEvent.KEYCODE_BUTTON_START, .54f, .90f),
    )

    private lateinit var retro: GLRetroView
    private lateinit var root: FrameLayout
    private val views = mutableMapOf<String, TextView>()
    private val prefs by lazy { getSharedPreferences("pad", MODE_PRIVATE) }
    private var editMode = false
    private lateinit var editPanel: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = GLRetroViewData(this).apply {
            coreFilePath = "libfbneo_libretro_android.so" // from app/src/main/jniLibs/arm64-v8a
            gameFilePath = intent.getStringExtra("rom")!!
            systemDirectory = File(filesDir, "system").apply { mkdirs() }.path
            savesDirectory = File(filesDir, "saves").apply { mkdirs() }.path
        }
        retro = GLRetroView(this, data)
        lifecycle.addObserver(retro)

        root = FrameLayout(this)
        root.addView(retro, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        buttons.forEach { b -> TextView(this).also { views[b.id] = it; root.addView(it); setup(it, b) } }
        addMenu()
        root.post { layoutButtons() }
        setContentView(root)
    }

    private fun size() = prefs.getInt("size", 64) // dp
    private fun alpha() = prefs.getInt("alpha", 55) // percent
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun layoutButtons() {
        views.forEach { (id, v) ->
            val b = buttons.first { it.id == id }
            val wide = id == "coin" || id == "start"
            val w = if (wide) dp(size()) * 3 / 2 else dp(size())
            v.layoutParams = FrameLayout.LayoutParams(w, dp(size()))
            v.x = prefs.getFloat("${id}_x", b.dx) * root.width
            v.y = prefs.getFloat("${id}_y", b.dy) * root.height - dp(size()) / 2
            v.alpha = alpha() / 100f
            v.textSize = if (wide) 11f else 16f
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setup(v: TextView, b: Btn) {
        v.text = b.label; v.gravity = Gravity.CENTER; v.setTextColor(Color.WHITE)
        v.background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.DKGRAY); setStroke(3, Color.WHITE) }
        var ox = 0f; var oy = 0f
        v.setOnTouchListener { _, e ->
            if (editMode) {
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { ox = e.rawX - v.x; oy = e.rawY - v.y }
                    MotionEvent.ACTION_MOVE -> { v.x = e.rawX - ox; v.y = e.rawY - oy }
                    MotionEvent.ACTION_UP -> prefs.edit()
                        .putFloat("${b.id}_x", v.x / root.width)
                        .putFloat("${b.id}_y", (v.y + dp(size()) / 2) / root.height).apply()
                }
            } else when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { v.alpha = 1f; retro.sendKeyEvent(KeyEvent.ACTION_DOWN, b.key) }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { v.alpha = alpha() / 100f; retro.sendKeyEvent(KeyEvent.ACTION_UP, b.key) }
            }
            true
        }
    }

    private fun addMenu() {
        val gear = TextView(this).apply { text = "MENU"; setTextColor(Color.WHITE); setPadding(dp(12), dp(8), dp(12), dp(8)); alpha = .5f }
        root.addView(gear, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END))
        editPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; visibility = View.GONE
            setBackgroundColor(0xCC000000.toInt()); setPadding(dp(16), dp(8), dp(16), dp(8))
            addView(label("Edit mode: buttons ko drag karo. Size / opacity niche."))
            addView(label("Size")); addView(seek(32, 120, size()) { prefs.edit().putInt("size", it).apply(); layoutButtons() })
            addView(label("Opacity")); addView(seek(10, 100, alpha()) { prefs.edit().putInt("alpha", it).apply(); layoutButtons() })
            addView(label("Reset layout").apply { setOnClickListener { prefs.edit().clear().apply(); layoutButtons() } })
        }
        root.addView(editPanel, FrameLayout.LayoutParams(dp(320), -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        gear.setOnClickListener {
            editMode = !editMode
            editPanel.visibility = if (editMode) View.VISIBLE else View.GONE
            gear.text = if (editMode) "DONE" else "MENU"
        }
    }

    private fun label(t: String) = TextView(this).apply { text = t; setTextColor(Color.WHITE) }

    private fun seek(min: Int, max: Int, cur: Int, onChange: (Int) -> Unit) = SeekBar(this).apply {
        this.max = max - min; progress = cur - min
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { if (u) onChange(p + min) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
    }
}
