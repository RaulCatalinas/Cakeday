package com.raulcatalinas.cakeday.widgets.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.raulcatalinas.cakeday.R

@Composable
fun GlanceCircleAvatar(
    nameInitialChar: Char?,
    modifier: GlanceModifier = GlanceModifier,
    size: Dp = 96.dp,
) {
    Box(
        modifier =
            modifier
                .size(size)
                .background(
                    GlanceTheme
                        .colors
                        .primaryContainer
                )
                .cornerRadius(size / 2),
        contentAlignment = Alignment.Center
    ) {
        if (nameInitialChar == null) {
            Image(
                provider = ImageProvider(R.drawable.ic_person),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    GlanceTheme
                        .colors
                        .onPrimaryContainer
                ),
                modifier = GlanceModifier.size(size * 0.5f)
            )

            return@Box
        }

        Text(
            text = nameInitialChar.toString(),
            style = TextStyle(
                color = GlanceTheme.colors.onPrimaryContainer,
                fontSize = (size.value * 0.4f).sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}