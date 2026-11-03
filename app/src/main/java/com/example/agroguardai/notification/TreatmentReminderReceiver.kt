package com.example.agroguardai.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.agroguardai.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TreatmentReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.example.agroguardai.ACTION_TREATMENT_REMINDER") {
            val historyId = intent.getIntExtra("historyId", -1)
            val stepId = intent.getLongExtra("stepId", -1L)
            val diseaseName = intent.getStringExtra("diseaseName") ?: "Plant"
            val stepTitle = intent.getStringExtra("stepTitle") ?: "Treatment Step"
            val stepDescription = intent.getStringExtra("stepDescription") ?: ""

            if (historyId != -1 && stepId != -1L) {
                val notificationHelper = NotificationHelper(context)
                notificationHelper.showTreatmentReminder(
                    historyId,
                    diseaseName,
                    stepTitle,
                    stepDescription,
                    stepId.toInt()
                )
            }
        }
    }
}
