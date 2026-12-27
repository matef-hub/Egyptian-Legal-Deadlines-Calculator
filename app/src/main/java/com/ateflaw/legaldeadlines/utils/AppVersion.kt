package com.ateflaw.legaldeadlines.utils

/**
 * Version comparison for the update check.
 *
 * Versions are compared as numbers, part by part, so 1.1.10 is newer than 1.1.9.
 * A leading "v" and any pre-release or build suffix are ignored when comparing.
 */
object AppVersion {

    /** "v1.1.6-beta+3" becomes "1.1.6". */
    fun normalize(raw: String): String {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        val main = trimmed.substringBefore('-').substringBefore('+')
        return main.ifBlank { trimmed }
    }

    /**
     * Compares two version names numerically: negative when [a] is older,
     * positive when [a] is newer, zero when they are the same version.
     */
    fun compare(a: String, b: String): Int {
        val left = normalize(a).split('.')
        val right = normalize(b).split('.')
        for (index in 0 until maxOf(left.size, right.size)) {
            val leftPart = left.getOrNull(index)?.takeWhile(Char::isDigit)?.toIntOrNull() ?: 0
            val rightPart = right.getOrNull(index)?.takeWhile(Char::isDigit)?.toIntOrNull() ?: 0
            if (leftPart != rightPart) return if (leftPart > rightPart) 1 else -1
        }
        return 0
    }

    /** True when [candidate] is a later version than [current]. */
    fun isNewer(candidate: String, current: String): Boolean = compare(candidate, current) > 0
}
