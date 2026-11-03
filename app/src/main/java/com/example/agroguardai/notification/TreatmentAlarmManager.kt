package com.example.agroguardai.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.agroguardai.data.database.entity.TreatmentStep

class TreatmentAlarmManager(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleReminder(historyId: Int, diseaseName: String, step: TreatmentStep) {
        if (step.scheduledDateTime == null || !step.notificationEnabled) return

        // Check for exact alarm permission on Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                context.startActivity(intent)
                return
            }
        }

        val intent = Intent(context, TreatmentReminderReceiver::class.java).apply {
            action = "com.example.agroguardai.ACTION_TREATMENT_REMINDER"
            putExtra("historyId", historyId)
            putExtra("stepId", step.id)
            putExtra("diseaseName", diseaseName)
            putExtra("stepTitle", step.title)
            putExtra("stepDescription", step.description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            step.id.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            step.scheduledDateTime,
            pendingIntent
        )
    }

    fun cancelReminder(stepId: Long) {
        val intent = Intent(context, TreatmentReminderReceiver::class.java).apply {
            action = "com.example.agroguardai.ACTION_TREATMENT_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            stepId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
