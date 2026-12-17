package com.xobook.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.xobook.app.utils.PreferencesManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            prefs.folderUri = uri.toString()
            Toast.makeText(this, "Carpeta vinculada correctamente", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = PreferencesManager(this)

        val btnPickFolder = findViewById<Button>(R.id.btnPickFolder)
        val btnFontArial = findViewById<Button>(R.id.btnFontArial)
        val btnFontTimes = findViewById<Button>(R.id.btnFontTimes)
        val btnFontFast = findViewById<Button>(R.id.btnFontFast)
        val tvPreview = findViewById<TextView>(R.id.tvFontPreview)
        val cbBw = findViewById<CheckBox>(R.id.cbBlackAndWhite)
        val cbGrain = findViewById<CheckBox>(R.id.cbGrain)
        val cbAntiMotion = findViewById<CheckBox>(R.id.cbAntiMotion)
        val sbColorBlind = findViewById<SeekBar>(R.id.sbColorBlindIntensity)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        cbBw.isChecked = prefs.isBlackAndWhite
        cbGrain.isChecked = prefs.isGrainEnabled
        cbAntiMotion.isChecked = prefs.antiMotionEnabled
        sbColorBlind.progress = prefs.colorBlindIntensity

        btnPickFolder.setOnClickListener {
            folderPicker.launch(null)
        }

        btnFontArial.setOnClickListener {
            prefs.selectedFont = "arial"
            tvPreview.text = "Vista previa: Arial"
        }
        btnFontTimes.setOnClickListener {
            prefs.selectedFont = "times"
            tvPreview.text = "Vista previa: Times New Roman"
        }
        btnFontFast.setOnClickListener {
            prefs.selectedFont = "fast_sans"
            tvPreview.text = "Vista previa: Fast Sans (lectura rápida)"
        }

        cbBw.setOnCheckedChangeListener { _, checked -> prefs.isBlackAndWhite = checked }
        cbGrain.setOnCheckedChangeListener { _, checked -> prefs.isGrainEnabled = checked }
        cbAntiMotion.setOnCheckedChangeListener { _, checked -> prefs.antiMotionEnabled = checked }

        sbColorBlind.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                prefs.colorBlindIntensity = progress.coerceAtLeast(1)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnLogout.setOnClickListener {
            prefs.logout()
            val intent = Intent(this, OnboardingActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
