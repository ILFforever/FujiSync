package com.ilfforever.fujisync.data.update

import android.net.Uri

/*
 * Shared by both store flavors. The class that talks to GitHub lives in src/github; Play builds
 * get a stub of the same name from src/play, so no download-and-install code ships to Google Play.
 */

data class AppUpdateRelease(
    val versionName: String,
    val tagName: String,
    val releaseName: String,
    val body: String,
    val assetName: String,
    val downloadUrl: String,
)

data class DownloadedUpdate(
    val release: AppUpdateRelease,
    val uri: Uri,
)

fun isRemoteVersionNewer(current: String, remote: String): Boolean {
    val currentParts = current.versionParts()
    val remoteParts = remote.versionParts()
    val max = maxOf(currentParts.size, remoteParts.size)
    for (i in 0 until max) {
        val c = currentParts.getOrElse(i) { 0 }
        val r = remoteParts.getOrElse(i) { 0 }
        if (r != c) return r > c
    }
    return false
}

private fun String.versionParts(): List<Int> =
    trim()
        .substringBefore('-')
        .removePrefix("v")
        .removePrefix("V")
        .split('.')
        .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
