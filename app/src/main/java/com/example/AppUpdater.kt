package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(
        val latestTag: String,
        val releaseUrl: String
    ) : UpdateCheckResult

    data class UpdateAvailable(
        val latestTag: String,
        val releaseNotes: String,
        val assetName: String?,
        val assetSizeBytes: Long,
        val downloadUrl: String,
        val releaseUrl: String
    ) : UpdateCheckResult

    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdater {

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanRepo = ReminderPreferences.normalizeGithubRepo(repoSlug)
        if (!cleanRepo.contains("/") || cleanRepo.split("/").size != 2) {
            return@withContext UpdateCheckResult.Error(
                "Informe um repositório válido no formato usuario/repositorio."
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$cleanRepo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Despertador7h-Android/${BuildConfig.VERSION_NAME}")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.Error(
                    "Nenhuma release encontrada em \"$cleanRepo\"."
                )
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    "Não foi possível consultar o GitHub (código $code)."
                )
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").ifBlank { json.optString("name") }
            val releaseUrl = json.optString("html_url", "https://github.com/$cleanRepo/releases")
            val releaseNotes = json.optString("body", "").trim()

            var apkDownloadUrl: String? = null
            var apkAssetName: String? = null
            var apkSizeBytes = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkDownloadUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                        apkAssetName = name
                        apkSizeBytes = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            val comparison = compareVersionStrings(tagName, currentVersionName)
            if (comparison > 0) {
                UpdateCheckResult.UpdateAvailable(
                    latestTag = tagName.ifBlank { "Nova versão" },
                    releaseNotes = releaseNotes,
                    assetName = apkAssetName,
                    assetSizeBytes = apkSizeBytes,
                    downloadUrl = apkDownloadUrl ?: releaseUrl,
                    releaseUrl = releaseUrl
                )
            } else {
                UpdateCheckResult.UpToDate(
                    latestTag = tagName.ifBlank { currentVersionName },
                    releaseUrl = releaseUrl
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error(
                "Sem conexão com a internet ou erro ao verificar atualizações."
            )
        } finally {
            connection?.disconnect()
        }
    }

    internal fun compareVersionStrings(remoteTag: String, localVersion: String): Int {
        val remoteParts = extractNumericParts(remoteTag)
        val localParts = extractNumericParts(localVersion)
        if (remoteParts.isEmpty() || localParts.isEmpty()) {
            val cleanRemote = remoteTag.trim().removePrefix("v").removePrefix("V")
            val cleanLocal = localVersion.trim().removePrefix("v").removePrefix("V")
            return if (cleanRemote.isNotEmpty() && cleanRemote != cleanLocal) 1 else 0
        }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    private fun extractNumericParts(version: String): List<Int> {
        return Regex("\\d+")
            .findAll(version)
            .mapNotNull { it.value.toIntOrNull() }
            .toList()
    }
}
