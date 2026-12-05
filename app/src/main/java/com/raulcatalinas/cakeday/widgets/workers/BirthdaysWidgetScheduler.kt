package com.raulcatalinas.cakeday.widgets.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object BirthdaysWidgetScheduler {
    private const val WORK_NAME = "birthdays_widget_update"

    fun schedule(context: Context) {
        val workRequest =
            PeriodicWorkRequestBuilder<BirthdaysWidgetWorker>(
                1,
                TimeUnit.DAYS
            )
                .build()

        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
    }

    fun cancel(context: Context) {
        WorkManager
            .getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }
}