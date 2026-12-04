package com.raulcatalinas.cakeday.widgets

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class BirthdaysWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = BirthdaysWidget()
}