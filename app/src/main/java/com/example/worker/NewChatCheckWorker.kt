package com.example.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.CrmRepository
import com.example.data.SendLineResult
import com.example.util.ChatNotificationHelper
import com.example.util.LineSendMode
import com.example.util.LineSendPrefs
import com.example.util.NotificationPrefs
import java.util.concurrent.TimeUnit

class NewChatCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val notifEnabled = NotificationPrefs.isNotificationsEnabled(applicationContext)
        val autoSendEnabled = LineSendPrefs.isAutoSendNewEnabled(applicationContext) &&
            LineSendPrefs.isConfiguredForAutoSend(applicationContext)

        if (!notifEnabled && !autoSendEnabled) {
            return Result.success()
        }

        return try {
            val repository = CrmRepository()
            val crmResult = repository.fetchCrmChats()
            val allRecords = crmResult.customers.flatMap { it.allRecords }
            val currentMaxRow = allRecords.maxOfOrNull { it.sheetRow } ?: 0
            val lastSeenMaxRow = NotificationPrefs.getLastSeenMaxRow(applicationContext)

            NotificationPrefs.setLastCheckedTimeMs(applicationContext, System.currentTimeMillis())

            if (lastSeenMaxRow == 0) {
                if (currentMaxRow > 0) {
                    NotificationPrefs.setLastSeenMaxRow(applicationContext, currentMaxRow)
                }
            } else if (currentMaxRow > lastSeenMaxRow) {
                val newPendingRecords = allRecords
                    .filter { it.sheetRow > lastSeenMaxRow && !it.isSentStatus && !it.isCancelledStatus }
                    .sortedByDescending { it.sheetRow }

                NotificationPrefs.setLastSeenMaxRow(applicationContext, currentMaxRow)

                if (newPendingRecords.isNotEmpty()) {
                    var autoSentCount = 0
                    if (autoSendEnabled) {
                        val mode = LineSendPrefs.getSendMode(applicationContext)
                        val token = LineSendPrefs.getChannelAccessToken(applicationContext)
                        for (record in newPendingRecords) {
                            val sendRes = when (mode) {
                                LineSendMode.DIRECT_API -> repository.sendLineMessageDirect(token, record)
                                LineSendMode.APPS_SCRIPT -> repository.sendLineMessageViaAppsScript(record)
                            }
                            if (sendRes is SendLineResult.Success) {
                                autoSentCount++
                            }
                        }
                    }

                    if (notifEnabled && ChatNotificationHelper.hasNotificationPermission(applicationContext)) {
                        ChatNotificationHelper.showNewChatsNotification(
                            context = applicationContext,
                            newRecords = newPendingRecords,
                            autoSentCount = autoSentCount
                        )
                    }
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object ChatSyncScheduler {
    private const val UNIQUE_WORK_NAME = "vmove_periodic_chat_check"

    fun schedulePeriodicCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<NewChatCheckWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelPeriodicCheck(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}
