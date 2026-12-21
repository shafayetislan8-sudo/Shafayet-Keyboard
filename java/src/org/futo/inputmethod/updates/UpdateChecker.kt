package org.futo.inputmethod.updates

import org.futo.inputmethod.latin.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdate(
    val versionCode: Int,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val isUpdateAvailable: Boolean
)

/**
 * Update source is deliberately pinned to the Shafayet Keyboard repository.
 * Only APK assets attached to releases from this exact repository are eligible.
 */
object UpdateChecker {
    const val GITHUB_API_URL =
        "https://api.github.com/repos/shafayetislan8-sudo/Shafayet-Keyboard/releases?per_page=15"
    const val RELEASES_PAGE_URL =
        "https://github.com/shafayetislan8-sudo/Shafayet-Keyboard/releases"

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val _latestUpdate = MutableStateFlow<AppUpdate?>(null)
    val latestUpdate: StateFlow<AppUpdate?> = _latestUpdate.asStateFlow()

    suspend fun checkForUpdate(currentVersion: String = BuildConfig.VERSION_NAME): Result<AppUpdate> =
        withContext(Dispatchers.IO) {
            _isChecking.value = true
            try {
                val update = fetchFromShafayetReleases(currentVersion)
                    ?: return@withContext Result.failure(
                        IllegalStateException("No published Shafayet Keyboard release with a matching APK was found.")
                    )
                _latestUpdate.value = update
                Result.success(update)
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                _isChecking.value = false
            }
        }

    private fun fetchFromShafayetReleases(currentVersion: String): AppUpdate? {
        val connection = (URL(GITHUB_API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("User-Agent", "Shafayet-Keyboard/$currentVersion")
            setRequestProperty("Accept", "application/vnd.github+json")
        }

        return try {
            if (connection.responseCode !in 200..299) return null
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            if (response.isBlank() || !response.trimStart().startsWith("[")) return null

            val releases = JSONArray(response)
            var selected: JSONObject? = null
            var selectedApkUrl = ""

            for (index in 0 until releases.length()) {
                val release = releases.optJSONObject(index) ?: continue
                if (release.optBoolean("draft", false) || release.optBoolean("prerelease", false)) continue

                val assets = release.optJSONArray("assets") ?: continue
                var apkUrl = ""
                for (assetIndex in 0 until assets.length()) {
                    val asset = assets.optJSONObject(assetIndex) ?: continue
                    val assetName = asset.optString("name", "")
                    val candidateUrl = asset.optString("browser_download_url", "")
                    if (
                        assetName.equals("Shafayet-Keyboard-universal.apk", ignoreCase = true) &&
                        candidateUrl.startsWith("https://github.com/shafayetislan8-sudo/Shafayet-Keyboard/releases/download/")
                    ) {
                        apkUrl = candidateUrl
                        break
                    }
                }

                if (apkUrl.isNotBlank()) {
                    selected = release
                    selectedApkUrl = apkUrl
                    break
                }
            }

            val release = selected ?: return null
            val tag = release.optString("tag_name", "").trim()
            val title = release.optString("name", tag).ifBlank { tag }
            val version = extractVersion(tag).ifBlank { extractVersion(title) }
            if (version.isBlank()) return null

            val versionCode = Regex("""(?im)^Version-Code:\\s*(\\d+)\\s*$""")
                .find(release.optString("body", ""))
                ?.groupValues?.getOrNull(1)?.toIntOrNull()
                ?: return null

            AppUpdate(
                versionCode = versionCode,
                versionName = version,
                releaseTitle = title.ifBlank { "Shafayet Keyboard $version" },
                releaseNotes = cleanReleaseNotes(
                    release.optString("body", "Bug fixes and performance improvements.")
                ),
                downloadUrl = selectedApkUrl,
                isUpdateAvailable = isNewerVersion(version, currentVersion)
            )
        } finally {
            connection.disconnect()
        }
    }

    fun cleanReleaseNotes(raw: String): String =
        raw.replace(Regex("""^#+\s*""", RegexOption.MULTILINE), "")
            .replace("**", "")
            .replace("__", "")
            .trim()

    private val VERSION_REGEX = Regex("""(\d+(?:\.\d+)+)""")

    fun extractVersion(raw: String): String =
        VERSION_REGEX.find(raw)?.value ?: raw.filter { it.isDigit() || it == '.' }.trim('.')

    fun isNewerVersion(remote: String, current: String): Boolean {
        val remoteParts = extractVersion(remote).split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = extractVersion(current).split(".").mapNotNull { it.toIntOrNull() }
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        for (index in 0 until maxOf(remoteParts.size, currentParts.size)) {
            val remotePart = remoteParts.getOrElse(index) { 0 }
            val currentPart = currentParts.getOrElse(index) { 0 }
            if (remotePart != currentPart) return remotePart > currentPart
        }
        return false
    }
}
