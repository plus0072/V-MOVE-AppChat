package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ChatRecord

object ChatNotificationHelper {
    const val CHANNEL_ID = "vmove_new_chat_channel"
    const val EXTRA_CUSTOMER_ID = "extra_customer_id"
    private const val CHANNEL_NAME = "แจ้งเตือนข้อมูลแชตใหม่"
    private const val CHANNEL_DESC = "แจ้งเตือนเมื่อมีรายการจองหรือข้อมูลแชตใหม่เข้ามาใน Google Sheets"
    private const val NOTIFICATION_ID_NEW_CHAT = 1001
    private const val NOTIFICATION_ID_TEST = 1002

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNewChatsNotification(
        context: Context,
        newRecords: List<ChatRecord>,
        autoSentCount: Int = 0
    ) {
        if (newRecords.isEmpty() || !hasNotificationPermission(context)) return
        ensureChannel(context)

        val first = newRecords.first()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CUSTOMER_ID, first.userId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            first.sheetRow,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cat)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val sentSuffix = if (autoSentCount > 0) " (ส่ง LINE OA อัตโนมัติแล้ว $autoSentCount)" else ""

        if (newRecords.size == 1) {
            builder
                .setContentTitle("มีข้อมูลแชตใหม่: ${first.displayName}$sentSuffix")
                .setContentText("${first.inputName} • ${first.activity} (${first.travelTime})")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "ผู้จอง: ${first.inputName}\nกิจกรรม: ${first.activity} (${first.item})\nเวลาออกรถ: ${first.travelTime}$sentSuffix"
                    )
                )
        } else {
            val summaryLines = newRecords.take(5).joinToString("\n") { rec ->
                "• ${rec.displayName} (${rec.activity})"
            }
            val extra = if (newRecords.size > 5) "\nและอีก ${newRecords.size - 5} รายการ..." else ""
            builder
                .setContentTitle("มีข้อมูลแชตใหม่ ${newRecords.size} รายการ$sentSuffix")
                .setContentText("ล่าสุด: ${first.displayName} • ${first.activity}")
                .setStyle(NotificationCompat.BigTextStyle().bigText(summaryLines + extra))
        }

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_NEW_CHAT, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    fun showTestNotification(context: Context, sampleRecord: ChatRecord?) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (sampleRecord != null) {
                putExtra(EXTRA_CUSTOMER_ID, sampleRecord.userId)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (sampleRecord != null) {
            "ทดสอบแจ้งเตือน: ${sampleRecord.displayName}"
        } else {
            "ทดสอบแจ้งเตือน: V-MOVE แชต"
        }
        val body = if (sampleRecord != null) {
            "${sampleRecord.inputName} • ${sampleRecord.activity} (${sampleRecord.travelTime})"
        } else {
            "ระบบแจ้งเตือนข้อมูลแชตใหม่พร้อมทำงานแล้ว"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cat)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TEST, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }
}
