package com.raulcatalinas.cakeday.widgets

import android.content.Context
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.appwidget.CircularProgressIndicator
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.raulcatalinas.cakeday.R
import com.raulcatalinas.cakeday.backend.mappers.toDomain
import com.raulcatalinas.cakeday.core.birthdays.repositories.BirthdayRepository
import com.raulcatalinas.cakeday.screens.settings.enums.ThemeOptions
import com.raulcatalinas.cakeday.screens.settings.repositories.SettingsRepository
import com.raulcatalinas.cakeday.shared.extensions.normalizedInitial
import com.raulcatalinas.cakeday.shared.utils.timeUntilBirthday
import com.raulcatalinas.cakeday.widgets.components.CountButton
import com.raulcatalinas.cakeday.widgets.components.GlanceCircleAvatar
import com.raulcatalinas.cakeday.widgets.components.GlanceContactCard
import com.raulcatalinas.cakeday.widgets.components.GlanceStatusPill
import com.raulcatalinas.cakeday.widgets.constants.MAX_BIRTHDAYS
import com.raulcatalinas.cakeday.widgets.models.BirthdaysWidgetState
import com.raulcatalinas.cakeday.widgets.tags.BIRTHDAYS_WIDGET_TAG
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.CancellationException

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun birthdayRepository(): BirthdayRepository
    fun settingsRepository(): SettingsRepository
}

class BirthdaysWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )

        val birthdayRepository = entryPoint.birthdayRepository()
        val settingsRepository = entryPoint.settingsRepository()

        val currentDate = LocalDate.now()
        val initialSettings =
            settingsRepository
                .getSettings()
                .first()

        val backgroundColor = when (initialSettings.theme) {
            ThemeOptions.Light -> Color.White
            ThemeOptions.Dark -> Color(0xFF121212)
            ThemeOptions.System -> Color(
                context.getColor(
                    R.color.widget_background
                )
            )
        }

        provideContent {
            val settings by settingsRepository
                .getSettings()
                .collectAsState(initial = initialSettings)
            val count = settings.widgetBirthdaysCount
            val widgetContext = LocalContext.current

            var attempt by remember { mutableIntStateOf(0) }

            val birthdaysState by produceState<BirthdaysWidgetState>(
                initialValue = BirthdaysWidgetState.Loading,
                attempt
            ) {
                value = BirthdaysWidgetState.Loading
                value = loadBirthdays(
                    birthdayRepository = birthdayRepository,
                    currentDate = currentDate,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = widgetContext.getString(
                            R.string.upcoming_birthdays
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color =
                                GlanceTheme
                                    .colors
                                    .onSurfaceVariant
                        )
                    )

                    CountButton(
                        context = context,
                        label = "−",
                        delta = -1,
                        enabled = count > 1
                    )

                    Text(
                        text = count.toString(),
                        maxLines = 1,
                        style = TextStyle(
                            color =
                                GlanceTheme
                                    .colors
                                    .onSurfaceVariant
                        )
                    )

                    CountButton(
                        context = context,
                        label = "+",
                        delta = 1,
                        enabled = count < MAX_BIRTHDAYS
                    )
                }

                Spacer(
                    modifier =
                        GlanceModifier
                            .fillMaxWidth()
                            .height(10.dp)
                )

                LazyColumn(
                    modifier = GlanceModifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (val state = birthdaysState) {
                        BirthdaysWidgetState.Loading -> {
                            item(itemId = -1L) {
                                CircularProgressIndicator(
                                    modifier = GlanceModifier.size(48.dp),
                                    color =
                                        GlanceTheme
                                            .colors
                                            .onSurfaceVariant
                                )
                            }
                        }

                        is BirthdaysWidgetState.Success -> {
                            items(
                                items = state.birthdays.take(count),
                                itemId = { birthday -> birthday.id.toLong() }
                            ) { item ->
                                val contactName = item.contactInfo.name

                                val daysUntilBirthday = timeUntilBirthday(
                                    item.birthday.dayOfMonth,
                                    item.birthday.monthValue
                                )

                                val statusText = when (daysUntilBirthday) {
                                    0 -> widgetContext.getString(
                                        R.string.birthday_today
                                    )

                                    1 -> widgetContext.getString(
                                        R.string.birthday_tomorrow
                                    )

                                    in 2..30 -> widgetContext.getString(
                                        R.string.time_until_birthday_in_days,
                                        daysUntilBirthday
                                    )

                                    else -> {
                                        val monthsUntilBirthday = timeUntilBirthday(
                                            item.birthday.dayOfMonth,
                                            item.birthday.monthValue,
                                            inMonths = true
                                        )

                                        widgetContext.resources.getQuantityString(
                                            R.plurals.time_until_birthday_in_months,
                                            monthsUntilBirthday,
                                            monthsUntilBirthday
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlanceContactCard(
                                        backgroundColor = backgroundColor
                                    ) {
                                        GlanceCircleAvatar(
                                            nameInitialChar = contactName.normalizedInitial,
                                            size = 48.dp
                                        )

                                        Spacer(
                                            modifier = GlanceModifier.width(10.dp)
                                        )

                                        Text(
                                            modifier = GlanceModifier.defaultWeight(),
                                            text = contactName,
                                            style = TextStyle(
                                                fontSize = 16.sp,
                                                color = GlanceTheme.colors.onSurfaceVariant
                                            ),
                                            maxLines = 1
                                        )

                                        Spacer(
                                            modifier = GlanceModifier.width(10.dp)
                                        )

                                        GlanceStatusPill(
                                            text = statusText,
                                            color =
                                                if (daysUntilBirthday <= 3) Color(0xFFE53935)
                                                else Color(0xFF757575)
                                        )
                                    }

                                    Spacer(
                                        modifier =
                                            GlanceModifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                    )
                                }
                            }
                        }

                        BirthdaysWidgetState.Error -> {
                            item(itemId = -3L) {
                                Column(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = widgetContext.getString(
                                            R.string.upcoming_birthdays_load_error
                                        ),
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            color =
                                                GlanceTheme
                                                    .colors
                                                    .onSurfaceVariant
                                        )
                                    )

                                    Spacer(
                                        modifier =
                                            GlanceModifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                    )

                                    Button(
                                        text = widgetContext.getString(
                                            R.string.retry
                                        ),
                                        onClick = { attempt++ }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun loadBirthdays(
        birthdayRepository: BirthdayRepository,
        currentDate: LocalDate,
    ): BirthdaysWidgetState {
        return try {
            BirthdaysWidgetState.Success(
                birthdayRepository
                    .getUpcomingBirthdays(
                        limit = MAX_BIRTHDAYS,
                        currentMonth = currentDate.monthValue,
                        currentDay = currentDate.dayOfMonth
                    )
                    .map { it.toDomain() }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                BIRTHDAYS_WIDGET_TAG,
                "Error fetching birthdays: ${e.message}",
                e
            )

            BirthdaysWidgetState.Error
        }
    }
}