package com.raulcatalinas.cakeday.widgets.actions

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.raulcatalinas.cakeday.widgets.BirthdaysWidget

class RetryBirthdaysWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        BirthdaysWidget()
            .update(context, glanceId)
    }
}