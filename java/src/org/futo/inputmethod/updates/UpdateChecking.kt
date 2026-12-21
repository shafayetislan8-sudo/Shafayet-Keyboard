package org.futo.inputmethod.updates

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.datastore.preferences.core.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.futo.inputmethod.latin.uix.dataStore
import org.futo.inputmethod.latin.uix.getSetting

/**
 * All update checks are handled by UpdateChecker, which is pinned to the
 * Shafayet Keyboard GitHub Releases API. No upstream/FUTO update endpoint is used.
 */
suspend fun checkForUpdate(): UpdateResult? {
    val result = UpdateChecker.checkForUpdate()
    val update = result.getOrNull() ?: run {
        Log.w("UpdateChecking", "Could not read a release from the configured Shafayet Keyboard repository", result.exceptionOrNull())
        return null
    }

    return UpdateResult(
        nextVersion = update.versionCode,
        apkUrl = update.downloadUrl,
        nextVersionString = update.versionName
    )
}

suspend fun checkForUpdateAndSaveToPreferences(context: Context): Boolean {
    val updateResult = checkForUpdate()
    if (updateResult != null) {
        context.dataStore.edit {
            it[LAST_UPDATE_CHECK_RESULT] = Json.encodeToString(updateResult)
            it[LAST_UPDATE_CHECK_FAILED] = false
        }
        return true
    }

    context.dataStore.edit {
        // Remove any stale result cached by a previous build or upstream updater.
        it[LAST_UPDATE_CHECK_RESULT] = ""
        it[LAST_UPDATE_CHECK_FAILED] = true
    }
    return false
}

suspend fun retrieveSavedLastUpdateCheckResult(context: Context): UpdateResult? =
    UpdateResult.fromString(context.getSetting(LAST_UPDATE_CHECK_RESULT, ""))

const val JOB_ID: Int = 15782788

fun scheduleUpdateCheckingJob(context: Context) {
    val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Remove every previously scheduled job targeting this updater service. Older
    // builds may have registered a different job ID and can otherwise keep firing.
    jobScheduler.allPendingJobs
        .filter { it.service?.className == UpdateCheckingService::class.java.name }
        .forEach { jobScheduler.cancel(it.id) }

    // Clear notifications left by older update channels, not just the current ID.
    notificationManager.cancel(LEGACY_NOTIFICATION_ID)
    notificationManager.cancel(NOTIFICATION_ID)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        notificationManager.activeNotifications
            .filter { it.notification.channelId?.contains("update", ignoreCase = true) == true }
            .forEach { notificationManager.cancel(it.id) }
    }

    val builder = JobInfo.Builder(
        JOB_ID,
        ComponentName(context, UpdateCheckingService::class.java)
    )
        .setPeriodic(1000L * 60L * 60L * 12L)
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
        .setPersisted(true)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        builder.setPriority(JobInfo.PRIORITY_MIN)
    }

    val result = jobScheduler.schedule(builder.build())
    Log.i("UpdateChecking", "Scheduled own-repository update check: $result")
}
