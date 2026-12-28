package com.example.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data object Idle : UpdateCheckResult()
    data object Checking : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseUrl: String,
        val releaseNotes: String,
        val apkDownloadUrl: String? = null
    ) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Checks GitHub Releases API for newer versions of the app and opens the release page
 * in the user's browser (zero extra Android permissions, Play-Policy compliant).
 */
class GithubUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {

    fun extractOwnerRepo(repoUrlOrSlug: String): Pair<String, String>? {
        val cleaned = repoUrlOrSlug.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        return if (parts.size >= 2) parts[0] to parts[1] else null
    }

    suspend fun checkLatestRelease(
        repoUrlOrSlug: String,
        currentVersionName: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val ownerRepo = extractOwnerRepo(repoUrlOrSlug)
            ?: return@withContext UpdateCheckResult.Error("آدرس مخزن گیت‌هاب معتبر نیست (مثال: raoofco/FACToR)")

        val apiUrl = "https://api.github.com/repos/${ownerRepo.first}/${ownerRepo.second}/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "FACToR-Android-App")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                when (response.code) {
                    404 -> return@withContext UpdateCheckResult.Error(
                        "هنوز نسخه منتشرشده‌ای (Release) در این مخزن گیت‌هاب یافت نشد"
                    )
                    403 -> return@withContext UpdateCheckResult.Error(
                        "محدودیت موقت API گیت‌هاب؛ کمی بعد دوباره تلاش کنید"
                    )
                    !in 200..299 -> return@withContext UpdateCheckResult.Error(
                        "پاسخ نامعتبر از گیت‌هاب (کد ${response.code})"
                    )
                }

                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tagName = json.optString("tag_name").trim()
                val htmlUrl = json.optString("html_url").ifBlank {
                    "https://github.com/${ownerRepo.first}/${ownerRepo.second}/releases"
                }
                val notes = json.optString("body").trim().take(280)
                val apkUrl = json.optJSONArray("assets")?.let { assets ->
                    var match: String? = null
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name").lowercase()
                        val dl = asset.optString("browser_download_url").trim()
                        if (name.endsWith(".apk") && dl.startsWith("https://")) {
                            match = dl
                            break
                        }
                    }
                    match
                }

                if (tagName.isBlank()) {
                    return@withContext UpdateCheckResult.Error("برچسب نسخه در پاسخ گیت‌هاب پیدا نشد")
                }

                if (isNewerVersion(latest = tagName, current = currentVersionName)) {
                    UpdateCheckResult.UpdateAvailable(
                        currentVersion = currentVersionName,
                        latestVersion = tagName,
                        releaseUrl = htmlUrl,
                        releaseNotes = notes,
                        apkDownloadUrl = apkUrl
                    )
                } else {
                    UpdateCheckResult.UpToDate(currentVersionName)
                }
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error("خطا در اتصال به گیت‌هاب؛ وضعیت اینترنت را بررسی کنید")
        }
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val l = parseVersionParts(latest)
        val c = parseVersionParts(current)
        val maxLen = maxOf(l.size, c.size)
        for (i in 0 until maxLen) {
            val lv = l.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (lv != cv) return lv > cv
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        return version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .split('.')
            .map { part -> part.filter { it.isDigit() }.toIntOrNull() ?: 0 }
    }
}
