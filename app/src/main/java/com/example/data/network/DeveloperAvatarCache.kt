package com.example.data.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * Downloads the developer avatar ONCE and stores it permanently inside app internal filesDir.
 * Every subsequent launch or scroll loads strictly offline from disk with zero repeat network calls.
 */
object DeveloperAvatarCache {
    private const val AVATAR_URL = "https://github.com/raoofco.png?size=200"
    private const val FILE_NAME = "developer_avatar_raoofco_v1.jpg"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private fun avatarFile(context: Context): File =
        File(context.applicationContext.filesDir, FILE_NAME)

    @Volatile
    private var cachedBitmap: Bitmap? = null

    suspend fun loadOnce(context: Context): Bitmap? {
        cachedBitmap?.let { return it }
        return withContext(Dispatchers.IO) {
            val file = avatarFile(context)
            if (file.exists() && file.length() > 128L) {
                BitmapFactory.decodeFile(file.absolutePath)?.also { bmp ->
                    cachedBitmap = bmp
                    return@withContext bmp
                }
            }
            // Fetch exactly once and persist atomically
            val fetched = runCatching {
                val request = Request.Builder()
                    .url(AVATAR_URL)
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val bytes = response.body?.bytes() ?: return@use null
                    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@use null
                    val tmp = File(file.parentFile, "$FILE_NAME.tmp")
                    FileOutputStream(tmp).use { out ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    if (tmp.exists() && tmp.length() > 128L) {
                        tmp.renameTo(file)
                    }
                    decoded
                }
            }.getOrNull()
            if (fetched != null) {
                cachedBitmap = fetched
            }
            fetched
        }
    }
}
