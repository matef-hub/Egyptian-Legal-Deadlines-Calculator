package com.ateflaw.legaldeadlines.data.preferences

import android.content.Context

/**
 * Remembers which release version the user has already dismissed, so the
 * "newer version available" prompt is not shown again for that same version.
 */
class UpdatePromptStore(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun dismissedVersion(): String? = preferences.getString(KEY_DISMISSED_VERSION, null)

    fun setDismissedVersion(version: String) {
        preferences.edit().putString(KEY_DISMISSED_VERSION, version).apply()
    }

    private companion object {
        const val FILE_NAME = "meead_update_prompt"
        const val KEY_DISMISSED_VERSION = "dismissed_version"
    }
}
