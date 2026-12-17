package com.xobook.app

import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.xobook.app.ui.AnnotationCanvasView
import com.xobook.app.ui.AntiMotionSicknessView
import com.xobook.app.ui.EInkGrainView
import com.xobook.app.utils.BionicTextFormatter
import com.xobook.app.utils.ColorBlindFilterHelper
import com.xobook.app.utils.ColorBlindMode
import com.xobook.app.utils.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReaderActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager
    private lateinit var tvContent: TextView
    private lateinit var canvas: AnnotationCanvasView
    private var pages: List<String> = emptyList()
    private var currentPage = 0
    private var bookName = "Libro.pdf"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        PDFBoxResourceLoader.init(applicationContext)
        prefs = PreferencesManager(this)
        tvContent = findViewById(R.id.tvPageContent)
        canvas = findViewById(R.id.annotationCanvas)

        val uriStr = intent.getStringExtra("book_uri") ?: return
        bookName = intent.getStringExtra("book_name") ?: "Libro.pdf"

        val btnPrev = findViewById<Button>(R.id.btnPrevPage)
        val btnNext = findViewById<Button>(R.id.btnNextPage)
        val btnDraw = findViewById<Button>(R.id.btnDraw)
        val btnHighlight = findViewById<Button>(R.id.btnHighlight)
        val btnEraser = findViewById<Button>(R.id.btnEraser)

        btnPrev.setOnClickListener {
            if (currentPage > 0) {
                currentPage--
                displayPage()
            }
        }
        btnNext.setOnClickListener {
            if (currentPage < pages.size - 1) {
                currentPage++
                displayPage()
            }
        }

        btnDraw.setOnClickListener {
            canvas.isDrawingEnabled = true
            canvas.isHighlightMode = false
            canvas.isEraserMode = false
            Toast.makeText(this, "Modo lápiz activo", Toast.LENGTH_SHORT).show()
        }
        btnHighlight.setOnClickListener {
            canvas.isDrawingEnabled = false
            canvas.isHighlightMode = true
            canvas.isEraserMode = false
            Toast.makeText(this, "Modo subrayado activo", Toast.LENGTH_SHORT).show()
        }
        btnEraser.setOnClickListener {
            canvas.isDrawingEnabled = false
            canvas.isHighlightMode = false
            canvas.isEraserMode = true
            Toast.makeText(this, "Modo borrador activo", Toast.LENGTH_SHORT).show()
        }

        canvas.onAnnotationChanged = {
            // Autoguardado silencioso al terminar cada trazo
        }

        // Efectos visuales y accesibilidad
        findViewById<EInkGrainView>(R.id.readerGrainOverlay)
            .configure(prefs.isGrainEnabled, prefs.isBlackAndWhite)
        findViewById<AntiMotionSicknessView>(R.id.antiMotionView)
            .setEnabledMode(prefs.antiMotionEnabled)

        val root = findViewById<android.view.View>(R.id.rootReader)
        val mode = try {
            ColorBlindMode.valueOf(prefs.colorBlindMode)
        } catch (_: Exception) {
            ColorBlindMode.NONE
        }
        ColorBlindFilterHelper.applyFilter(root, mode, prefs.colorBlindIntensity)

        loadPdfText(Uri.parse(uriStr))
    }

    private fun loadPdfText(uri: Uri) {
        CoroutineScope(Dispatchers.Main).launch {
            pages = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val doc = PDDocument.load(input)
                        val stripper = PDFTextStripper()
                        val list = mutableListOf<String>()
                        for (i in 1..doc.numberOfPages) {
                            stripper.startPage = i
                            stripper.endPage = i
                            list.add(stripper.getText(doc))
                        }
                        doc.close()
                        list
                    } ?: listOf("No se pudo abrir el archivo.")
                } catch (e: Exception) {
                    listOf("Error al leer PDF: ${e.message}")
                }
            }
            displayPage()
        }
    }

    private fun displayPage() {
        if (pages.isEmpty()) return
        val rawText = pages[currentPage]

        // Animación suave de cambio de página
        tvContent.alpha = 0f
        when (prefs.selectedFont) {
            "times" -> {
                tvContent.typeface = Typeface.SERIF
                tvContent.text = rawText
            }
            "arial" -> {
                tvContent.typeface = Typeface.SANS_SERIF
                tvContent.text = rawText
            }
            else -> {
                // Fast Sans (lectura biónica)
                tvContent.typeface = Typeface.SANS_SERIF
                tvContent.text = BionicTextFormatter.format(rawText, prefs.fastSansBoldCount)
            }
        }
        tvContent.animate().alpha(1f).setDuration(180).start()

        val pct = (((currentPage + 1).toFloat() / pages.size) * 100).toInt()
        prefs.setBookProgress(bookName, pct)
    }
}
