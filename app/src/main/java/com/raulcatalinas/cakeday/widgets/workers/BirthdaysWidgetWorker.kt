package com.raulcatalinas.cakeday.widgets.workers

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.raulcatalinas.cakeday.widgets.BirthdaysWidget
import com.raulcatalinas.cakeday.widgets.tags.BIRTHDAYS_WIDGET_WORKER_TAG
import java.util.concurrent.CancellationException

class BirthdaysWidgetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            BirthdaysWidget()
                .updateAll(applicationContext)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                BIRTHDAYS_WIDGET_WORKER_TAG,
                "Error updating widget: ${e.message}",
                e
            )

            Result.retry()
        }
    }
}