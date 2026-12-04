package com.raulcatalinas.cakeday.widgets.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding

@Composable
fun GlanceContactCard(
    modifier: GlanceModifier = GlanceModifier,
    backgroundColor: Color,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .cornerRadius(16.dp)
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.Start,
        content = content
    )
}