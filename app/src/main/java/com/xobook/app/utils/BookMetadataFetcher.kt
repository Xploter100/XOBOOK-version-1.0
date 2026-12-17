package com.xobook.app.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

object BookMetadataFetcher {
    private val client = OkHttpClient()

    suspend fun fetchDescription(bookTitle: String): String? = withContext(Dispatchers.IO) {
        try {
            val clean = bookTitle.replace(".pdf", "", ignoreCase = true)
                .replace("_", " ")
                .trim()
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "https://www.googleapis.com/books/v1/volumes?q=$encoded&maxResults=1"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                val items = json.optJSONArray("items") ?: return@withContext null
                if (items.length() == 0) return@withContext null
                val volumeInfo = items.getJSONObject(0).optJSONObject("volumeInfo")
                    ?: return@withContext null
                volumeInfo.optString("description").takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }
}
