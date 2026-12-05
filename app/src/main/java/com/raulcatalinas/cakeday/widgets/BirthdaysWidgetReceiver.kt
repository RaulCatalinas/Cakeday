package com.raulcatalinas.cakeday.widgets

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.raulcatalinas.cakeday.widgets.workers.BirthdaysWidgetScheduler

class BirthdaysWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = BirthdaysWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)

        BirthdaysWidgetScheduler.schedule(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)

        BirthdaysWidgetScheduler.cancel(context)
    }
}