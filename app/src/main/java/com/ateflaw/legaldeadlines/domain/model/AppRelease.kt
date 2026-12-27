package com.ateflaw.legaldeadlines.domain.model

/**
 * A published release of the app, as the update check sees it.
 *
 * [versionName] is the release tag without its "v" prefix (for example "1.1.6"),
 * and [pageUrl] is the public release page the user opens in a browser. Nothing
 * here downloads or installs anything.
 */
data class AppRelease(
    val versionName: String,
    val pageUrl: String
)
