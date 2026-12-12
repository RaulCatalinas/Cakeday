package com.raulcatalinas.cakeday.widgets.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.size
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.raulcatalinas.cakeday.widgets.actions.ChangeBirthdaysCountAction
import com.raulcatalinas.cakeday.widgets.constants.DeltaKey

@Composable
fun CountButton(
    context: Context,
    label: String,
    delta: Int,
    enabled: Boolean
) {
    val textColor = GlanceTheme.colors.onSurfaceVariant

    Text(
        text = label,
        modifier =
            GlanceModifier
                .size(40.dp)
                .then(
                    if (enabled)
                        GlanceModifier.clickable(
                            actionRunCallback<ChangeBirthdaysCountAction>(
                                actionParametersOf(
                                    DeltaKey to delta
                                )
                            )
                        )
                    else
                        GlanceModifier
                ),
        style = TextStyle(
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            color =
                if (enabled) textColor
                else ColorProvider(
                    textColor
                        .getColor(context)
                        .copy(alpha = 0.5f)
                )
        )
    )
}