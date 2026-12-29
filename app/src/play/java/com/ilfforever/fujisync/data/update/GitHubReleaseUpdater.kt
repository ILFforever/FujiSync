package com.ilfforever.fujisync.data.update

import android.content.Context

/**
 * Play build stand-in for the sideload updater in src/github. Google Play delivers updates, and
 * its Device and Network Abuse policy bars an app from downloading APKs itself, so this build
 * carries no network or install code. It keeps the same name and signature so the shared
 * ViewModel and DI wiring compile unchanged; the UI never calls it because
 * BuildConfig.UPDATER_ENABLED is false in this flavor.
 */
@Suppress("UNUSED_PARAMETER")
class GitHubReleaseUpdater(context: Context, repo: String) {
    fun fetchLatestRelease(): Result<AppUpdateRelease> = Result.failure(notInPlayBuild())

    fun download(release: AppUpdateRelease): Result<DownloadedUpdate> = Result.failure(notInPlayBuild())

    private fun notInPlayBuild() =
        UnsupportedOperationException("Updates come from Google Play in this build.")
}
