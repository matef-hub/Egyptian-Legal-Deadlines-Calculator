package com.ateflaw.legaldeadlines.data.service

import com.ateflaw.legaldeadlines.domain.model.AppRelease
import com.ateflaw.legaldeadlines.utils.AppVersion
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * Reads the latest published release of this repository from the public GitHub
 * releases API. It only reads the tag and the release page: the app never
 * downloads or installs anything.
 *
 * Every failure (offline, slow network, rate limit, unexpected JSON) returns
 * null so the caller can stay silent.
 */
class ReleaseUpdateService(
    private val client: OkHttpClient = defaultClient(),
    private val apiUrl: String = LATEST_RELEASE_URL
) {

    suspend fun latestRelease(): AppRelease? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                parseRelease(response.body.string())
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/matef-hub/Egyptian-Legal-Deadlines-Calculator/releases/latest"
        private const val USER_AGENT = "Meead-Android"

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(6, TimeUnit.SECONDS)
            .build()

        /**
         * Reads tag_name and html_url from a GitHub release payload. Drafts and
         * pre-releases are ignored, and the page must be an https GitHub link.
         */
        internal fun parseRelease(json: String): AppRelease? {
            return try {
                val payload = JSONObject(json)
                if (payload.optBoolean("draft", false) || payload.optBoolean("prerelease", false)) {
                    return null
                }
                val tag = payload.optString("tag_name").trim()
                val pageUrl = payload.optString("html_url").trim()
                if (tag.isBlank() || !pageUrl.startsWith("https://github.com/")) return null
                val version = AppVersion.normalize(tag)
                if (version.isBlank()) null else AppRelease(versionName = version, pageUrl = pageUrl)
            } catch (_: Exception) {
                null
            }
        }
    }
}
