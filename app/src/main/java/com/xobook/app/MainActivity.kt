package com.xobook.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile
import com.xobook.app.ui.EInkGrainView
import com.xobook.app.utils.BookMetadataFetcher
import com.xobook.app.utils.ColorBlindFilterHelper
import com.xobook.app.utils.ColorBlindMode
import com.xobook.app.utils.FolderScanner
import com.xobook.app.utils.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager
    private lateinit var scanner: FolderScanner
    private lateinit var shelfContainer: LinearLayout
    private lateinit var tvCoins: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = PreferencesManager(this)
        shelfContainer = findViewById(R.id.shelfContainer)
        tvCoins = findViewById(R.id.tvCoins)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnManualImport = findViewById<Button>(R.id.btnManualImport)

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        scanner = FolderScanner(this) { pdfs ->
            renderShelf(pdfs)
        }

        btnManualImport.setOnClickListener {
            scanner.scanNow(silent = false)
        }

        applyVisualEffects()
    }

    override fun onResume() {
        super.onResume()
        tvCoins.text = "Monedas: ${prefs.coins}"
        applyVisualEffects()
        prefs.folderUri?.let {
            scanner.start(Uri.parse(it))
        }
    }

    override fun onPause() {
        super.onPause()
        scanner.stop()
    }

    private fun applyVisualEffects() {
        val grain = findViewById<EInkGrainView>(R.id.grainOverlay)
        grain.configure(prefs.isGrainEnabled, prefs.isBlackAndWhite)

        val root = findViewById<LinearLayout>(R.id.rootShelf)
        val mode = try {
            ColorBlindMode.valueOf(prefs.colorBlindMode)
        } catch (_: Exception) {
            ColorBlindMode.NONE
        }
        ColorBlindFilterHelper.applyFilter(root, mode, prefs.colorBlindIntensity)
    }

    private fun renderShelf(pdfs: List<DocumentFile>) {
        shelfContainer.removeAllViews()
        if (pdfs.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Aún no hay libros PDF. Ve a Ajustes > Importación para elegir tu carpeta."
                setPadding(32, 48, 32, 48)
            }
            shelfContainer.addView(empty)
            return
        }

        for (file in pdfs) {
            val name = file.name ?: "Libro.pdf"
            val progress = prefs.getBookProgress(name)

            val bookBtn = Button(this).apply {
                text = "$name  [$progress%]"
                setOnClickListener {
                    // Animación tipo "agarrar libro de la estantería"
                    animate().scaleX(1.06f).scaleY(1.06f).setDuration(140).withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                        showBookDetailDialog(file)
                    }.start()
                }
            }
            shelfContainer.addView(bookBtn)
        }
    }

    private fun showBookDetailDialog(file: DocumentFile) {
        val name = file.name ?: "Libro.pdf"
        val progress = prefs.getBookProgress(name)
        val savedInfo = prefs.getCustomInfo(name)

        val dialog = AlertDialog.Builder(this)
            .setTitle(name.removeSuffix(".pdf"))
            .setMessage(savedInfo ?: "Buscando información del libro... (Progreso: $progress%)")
            .setPositiveButton("Abrir libro") { _, _ ->
                val intent = Intent(this, ReaderActivity::class.java).apply {
                    putExtra("book_uri", file.uri.toString())
                    putExtra("book_name", name)
                }
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .setNegativeButton("Cerrar", null)
            .create()
        dialog.show()

        if (savedInfo == null) {
            CoroutineScope(Dispatchers.Main).launch {
                val info = BookMetadataFetcher.fetchDescription(name)
                if (info != null) {
                    prefs.setCustomInfo(name, info)
                    dialog.setMessage("$info

Progreso: $progress%")
                } else {
                    dialog.setMessage("Sin sinopsis encontrada. Progreso actual: $progress%")
                }
            }
        }
    }
}
