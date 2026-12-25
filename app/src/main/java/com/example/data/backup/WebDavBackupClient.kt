package com.example.data.backup

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class WebDavConfig(
    val serverUrl: String,
    val username: String,
    val password: String
) {
    fun normalizedBackupUrl(): String? {
        val trimmed = serverUrl.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        if (!trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return null
        }
        return if (trimmed.endsWith(".json", ignoreCase = true)) {
            trimmed
        } else {
            "$trimmed/FACToR_backup.json"
        }
    }

    fun normalizedDirectoryUrl(): String? {
        val trimmed = serverUrl.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        if (!trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return null
        }
        return if (trimmed.endsWith(".json", ignoreCase = true)) {
            trimmed.substringBeforeLast('/')
        } else {
            trimmed
        }
    }
}

/**
 * Lightweight real WebDAV client built on the app's existing OkHttp dependency.
 * Supports PROPFIND/HEAD connectivity checks, PUT upload, and GET download with Basic Auth.
 */
class WebDavBackupClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private fun authHeader(config: WebDavConfig): String? {
        return if (config.username.isNotBlank() || config.password.isNotBlank()) {
            Credentials.basic(config.username.trim(), config.password)
        } else null
    }

    suspend fun testConnection(config: WebDavConfig): Result<String> = withContext(Dispatchers.IO) {
        val target = config.normalizedDirectoryUrl()
            ?: return@withContext Result.failure(IllegalArgumentException("آدرس سرور WebDAV باید با https:// یا http:// شروع شود"))

        runCatching {
            val reqBuilder = Request.Builder()
                .url(target)
                .method("PROPFIND", null)
                .header("Depth", "0")
            authHeader(config)?.let { reqBuilder.header("Authorization", it) }

            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code in listOf(200, 204, 207)) {
                    "اتصال WebDAV برقرار است (کد ${resp.code})"
                } else if (resp.code == 401 || resp.code == 403) {
                    error("نام کاربری یا رمز عبور WebDAV نادرست است (کد ${resp.code})")
                } else if (resp.code == 405) {
                    // Fallback HEAD check if server disallows PROPFIND
                    val headReq = Request.Builder().url(target).head().apply {
                        authHeader(config)?.let { header("Authorization", it) }
                    }.build()
                    client.newCall(headReq).execute().use { headResp ->
                        if (headResp.isSuccessful || headResp.code == 404) {
                            "سرور پاسخ داد (کد ${headResp.code})"
                        } else {
                            error("خطای سرور WebDAV (کد ${headResp.code})")
                        }
                    }
                } else {
                    error("پاسخ غیرمنتظره از سرور (کد ${resp.code})")
                }
            }
        }
    }

    suspend fun uploadBackup(config: WebDavConfig, json: String): Result<String> = withContext(Dispatchers.IO) {
        val target = config.normalizedBackupUrl()
            ?: return@withContext Result.failure(IllegalArgumentException("آدرس سرور WebDAV معتبر نیست"))

        runCatching {
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val reqBuilder = Request.Builder()
                .url(target)
                .put(body)
            authHeader(config)?.let { reqBuilder.header("Authorization", it) }

            client.newCall(reqBuilder.build()).execute().use { resp ->
                when {
                    resp.isSuccessful || resp.code == 201 || resp.code == 204 ->
                        "بکاپ با موفقیت روی WebDAV ذخیره شد"
                    resp.code == 401 || resp.code == 403 ->
                        error("دسترسی مجاز نیست؛ نام کاربری/رمز را بررسی کنید")
                    resp.code == 404 || resp.code == 409 ->
                        error("مسیر پوشه روی سرور WebDAV پیدا نشد (کد ${resp.code})")
                    else ->
                        error("آپلود ناموفق بود (کد ${resp.code})")
                }
            }
        }
    }

    suspend fun downloadBackup(config: WebDavConfig): Result<String> = withContext(Dispatchers.IO) {
        val target = config.normalizedBackupUrl()
            ?: return@withContext Result.failure(IllegalArgumentException("آدرس سرور WebDAV معتبر نیست"))

        runCatching {
            val reqBuilder = Request.Builder()
                .url(target)
                .get()
            authHeader(config)?.let { reqBuilder.header("Authorization", it) }

            client.newCall(reqBuilder.build()).execute().use { resp ->
                when {
                    resp.isSuccessful -> {
                        val content = resp.body?.string().orEmpty()
                        if (content.isBlank()) error("فایل بکاپ دریافتی خالی است")
                        content
                    }
                    resp.code == 401 || resp.code == 403 ->
                        error("دسترسی مجاز نیست؛ نام کاربری/رمز را بررسی کنید")
                    resp.code == 404 ->
                        error("فایل FACToR_backup.json در مسیر WebDAV پیدا نشد")
                    else ->
                        error("دانلود بکاپ ناموفق بود (کد ${resp.code})")
                }
            }
        }
    }
}
