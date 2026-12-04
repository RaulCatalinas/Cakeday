package com.raulcatalinas.cakeday.widgets.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

// The widget version. Glance has no border, so it is only the soft background.
@Composable
fun GlanceStatusPill(
    text: String,
    color: Color,
    modifier: GlanceModifier = GlanceModifier,
) {
    Text(
        text = text,
        style = TextStyle(
            color = ColorProvider(color),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        ),
        modifier = modifier
            .background(ColorProvider(color.copy(alpha = 0.15f)))
            .cornerRadius(12.dp)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
