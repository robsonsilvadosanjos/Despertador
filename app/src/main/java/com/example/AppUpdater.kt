package com.example

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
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
        val downloadUrl: String?,
        val releaseUrl: String
    ) : UpdateCheckResult

    data class Downloading(
        val latestTag: String,
        val progress: Float, // 0.0 to 1.0, or -1f if indeterminate
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateCheckResult

    data class ReadyToInstall(
        val latestTag: String,
        val apkFile: File
    ) : UpdateCheckResult

    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdater {

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanRepo = ReminderPreferences.normalizeGithubRepo(repoSlug)
        val segments = cleanRepo.split("/")
        if (segments.size != 2 || segments.any { it.isBlank() || it.contains("..") }) {
            return@withContext UpdateCheckResult.Error(
                "Informe um repositório válido no formato usuário/repositório."
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$cleanRepo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Despertador7h-Android/${BuildConfig.VERSION_NAME}")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.Error(
                    "Nenhuma release encontrada em \"$cleanRepo\"."
                )
            }
            if (code == 403 || code == 429) {
                return@withContext UpdateCheckResult.Error(
                    "Limite temporário de consultas ao GitHub atingido. Tente novamente mais tarde."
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
                    downloadUrl = apkDownloadUrl,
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

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        assetName: String?,
        latestTag: String,
        onProgress: (Float, Long, Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        var destinationFile: File? = null
        try {
            if (!downloadUrl.startsWith("https://", ignoreCase = true)) {
                return@withContext Result.failure(Exception("Link de download inválido (requer HTTPS)."))
            }

            val rawName = assetName?.takeIf { it.endsWith(".apk", ignoreCase = true) }?.let { File(it).name }
                ?: "despertador-7h-${latestTag.replace("[^a-zA-Z0-9._-]".toRegex(), "_")}.apk"
            val fileName = rawName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
                .ifBlank { "despertador-7h-update.apk" }

            val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: File(context.cacheDir, "updates")
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            val destFile = File(targetDir, fileName)
            destinationFile = destFile

            var currentUrl = downloadUrl
            var redirects = 0
            while (redirects < 5) {
                val urlObj = URL(currentUrl)
                if (!urlObj.protocol.equals("https", ignoreCase = true)) {
                    return@withContext Result.failure(Exception("Redirecionamento inseguro bloqueado."))
                }
                val conn = (urlObj.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "Despertador7h-Android/${BuildConfig.VERSION_NAME}")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (!location.isNullOrBlank()) {
                        currentUrl = URL(urlObj, location).toString()
                        redirects++
                        continue
                    } else {
                        return@withContext Result.failure(Exception("Redirecionamento inválido do servidor."))
                    }
                }
                connection = conn
                break
            }

            val conn = connection ?: return@withContext Result.failure(Exception("Muitos redirecionamentos ao baixar APK."))
            val responseCode = conn.responseCode
            if (responseCode !in 200..299) {
                return@withContext Result.failure(Exception("Servidor retornou erro $responseCode ao baixar APK."))
            }

            val contentType = conn.contentType.orEmpty()
            if (contentType.contains("text/html", ignoreCase = true)) {
                return@withContext Result.failure(Exception("O link não retornou um arquivo APK válido."))
            }

            val totalBytes = conn.contentLengthLong
            var downloadedBytes = 0L
            var lastReportTime = 0L

            conn.inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead
                        val now = System.currentTimeMillis()
                        if (now - lastReportTime >= 100L || (totalBytes > 0 && downloadedBytes >= totalBytes)) {
                            lastReportTime = now
                            val progress = if (totalBytes > 0) {
                                (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
                            } else {
                                -1f
                            }
                            withContext(Dispatchers.Main) {
                                onProgress(progress, downloadedBytes, totalBytes)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (destFile.length() == 0L) {
                destFile.delete()
                return@withContext Result.failure(Exception("O arquivo APK baixado está vazio."))
            }

            Result.success(destFile)
        } catch (e: Exception) {
            destinationFile?.takeIf { it.exists() }?.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun installApk(context: Context, apkFile: File): Result<Unit> {
        return try {
            if (!apkFile.exists() || apkFile.length() == 0L) {
                return Result.failure(Exception("Arquivo APK não encontrado ou corrompido."))
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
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
        val trimmed = version.trim()
        val versionSegment =
            Regex("(?i)(?:^|[^0-9a-z])v(\\d+(?:\\.\\d+)*)").find(trimmed)?.groupValues?.getOrNull(1)
                ?: Regex("(\\d+(?:\\.\\d+)+)").find(trimmed)?.groupValues?.getOrNull(1)
                ?: Regex("(\\d+)").find(trimmed)?.groupValues?.getOrNull(1)
                ?: return emptyList()
        return versionSegment.split(".")
            .mapNotNull { it.toIntOrNull() }
    }
}
