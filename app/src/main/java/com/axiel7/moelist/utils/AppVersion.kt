package com.axiel7.moelist.utils

/** "v3.6.0" or "3.6.0-DEBUG" as [3, 6, 0]; null when it isn't a version number. */
private fun versionParts(version: String): List<Int>? =
    version.trim().removePrefix("v").substringBefore('-')
        .split('.')
        .map { it.toIntOrNull() ?: return null }

/** Compares by number, so 3.10.0 is newer than 3.9.0. False when either can't be read. */
fun isNewerVersion(candidate: String, installed: String): Boolean {
    val new = versionParts(candidate) ?: return false
    val old = versionParts(installed) ?: return false
    for (i in 0 until maxOf(new.size, old.size)) {
        val difference = (new.getOrNull(i) ?: 0) - (old.getOrNull(i) ?: 0)
        if (difference != 0) return difference > 0
    }
    return false
}
