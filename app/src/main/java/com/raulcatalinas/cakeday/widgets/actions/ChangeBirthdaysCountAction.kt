package com.raulcatalinas.cakeday.widgets.actions

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.raulcatalinas.cakeday.widgets.BirthdaysWidget
import com.raulcatalinas.cakeday.widgets.WidgetEntryPoint
import com.raulcatalinas.cakeday.widgets.constants.DeltaKey
import com.raulcatalinas.cakeday.widgets.constants.MAX_BIRTHDAYS
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class ChangeBirthdaysCountAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val delta = parameters[DeltaKey] ?: return

        val settingsRepository =
            EntryPointAccessors
                .fromApplication(
                    context.applicationContext,
                    WidgetEntryPoint::class.java
                )
                .settingsRepository()

        val current =
            settingsRepository
                .getSettings()
                .first()
                .widgetBirthdaysCount
        val new = (current + delta).coerceIn(1, MAX_BIRTHDAYS)

        if (new == current) return

        settingsRepository.setWidgetBirthdaysCount(new)

        BirthdaysWidget()
            .updateAll(context)
    }
}