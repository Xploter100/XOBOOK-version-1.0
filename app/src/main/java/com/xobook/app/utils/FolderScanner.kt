package com.xobook.app.utils

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FolderScanner(
    private val context: Context,
    private val onPdfsUpdated: (List<DocumentFile>) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var folderUri: Uri? = null
    private val knownUris = mutableSetOf<String>()
    private var isRunning = false

    private val scanRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            scanNow(silent = true)
            handler.postDelayed(this, 5000L) // Actualiza silenciosamente cada 5 segundos
        }
    }

    fun start(uri: Uri) {
        folderUri = uri
        if (!isRunning) {
            isRunning = true
            handler.post(scanRunnable)
        }
    }

    fun stop() {
        isRunning = false
        handler.removeCallbacks(scanRunnable)
    }

    fun scanNow(silent: Boolean = false) {
        val uri = folderUri ?: return
        CoroutineScope(Dispatchers.IO).launch {
            val dir = DocumentFile.fromTreeUri(context, uri) ?: return@launch
            val pdfs = dir.listFiles().filter {
                it.isFile && (it.name?.endsWith(".pdf", ignoreCase = true) == true)
            }
            val hasNew = pdfs.any { knownUris.add(it.uri.toString()) }
            if (hasNew || !silent) {
                handler.post { onPdfsUpdated(pdfs) }
            }
        }
    }
}
