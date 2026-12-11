package com.ggtech.ggpadem

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File

class MainActivity : AppCompatActivity() {

    private val pickBios = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val dir = File(filesDir, "system/fbneo").apply { mkdirs() }
            copy(it, File(dir, "neogeo.zip"))
            Toast.makeText(this, "BIOS imported", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickRom = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val name = it.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "game.zip"
            val dest = File(filesDir, "roms").apply { mkdirs() }.resolve(name)
            copy(it, dest)
            startActivity(Intent(this, GameActivity::class.java).putExtra("rom", dest.path))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            addView(TextView(context).apply { text = "GGPADEMU"; textSize = 30f })
            addView(TextView(context).apply {
                text = "Apni ROM aur BIOS import karo. App me koi ROM bundled nahi hai."
            })
            addView(Button(context).apply {
                text = "Import Neo Geo BIOS (neogeo.zip)"
                setOnClickListener { pickBios.launch(arrayOf("*/*")) }
            })
            addView(Button(context).apply {
                text = "Select ROM and Play"
                setOnClickListener { pickRom.launch(arrayOf("*/*")) }
            })
        })
    }

    private fun copy(uri: Uri, to: File) {
        contentResolver.openInputStream(uri)?.use { i -> to.outputStream().use { o -> i.copyTo(o) } }
    }
}
