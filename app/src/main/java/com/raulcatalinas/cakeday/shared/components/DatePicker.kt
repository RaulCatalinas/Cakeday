package com.raulcatalinas.cakeday.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kizitonwose.calendar.compose.CalendarState
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import com.raulcatalinas.cakeday.R
import com.raulcatalinas.cakeday.shared.extensions.verticalScrollbar
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val CalendarAccent = Color(0xFFFF6B6B)

@Composable
fun AppDatePicker(
    trigger: @Composable (open: () -> Unit) -> Unit,
    onSelectedDate: (LocalDate?) -> Unit
) {
    val today = remember { LocalDate.now() }
    val currentMonth = remember { YearMonth.from(today) }
    val firstMonth = remember { YearMonth.of(1900, 1) }
    val lastMonth = remember { YearMonth.of(currentMonth.year, 12) }

    val state = rememberCalendarState(
        startMonth = firstMonth,
        endMonth = lastMonth,
        firstVisibleMonth = currentMonth,
        outDateStyle = OutDateStyle.EndOfGrid
    )

    val visibleMonth by remember(state) {
        derivedStateOf {
            state.lastVisibleMonth.yearMonth
                .takeIf { it == lastMonth }
                ?: state.firstVisibleMonth.yearMonth
        }
    }

    var headerMonth by remember { mutableStateOf(visibleMonth) }

    val coroutineScope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0]

    val years = remember(currentMonth.year) {
        (currentMonth.year downTo firstMonth.year).toList()
    }

    var showCalendar by remember { mutableStateOf(false) }
    var showMonthSelector by remember { mutableStateOf(false) }
    var showYearSelector by remember { mutableStateOf(false) }

    var selectedDate by remember { mutableStateOf(today) }
    var pendingDate by remember { mutableStateOf(today) }
    var selectedYear by remember {
        mutableIntStateOf(currentMonth.year)
    }

    var selectedMonth by remember {
        mutableIntStateOf(currentMonth.monthValue)
    }

    var initialSelectedYear by remember {
        mutableIntStateOf(currentMonth.year)
    }

    LaunchedEffect(visibleMonth) {
        headerMonth = visibleMonth
    }

    trigger {
        pendingDate = selectedDate
        selectedYear = selectedDate.year
        selectedMonth = selectedDate.monthValue
        showMonthSelector = false
        showYearSelector = false
        showCalendar = true
    }

    if (!showCalendar) return

    Dialog(
        onDismissRequest = {
            showCalendar = false
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showYearSelector) {
                YearSelector(
                    years = years,
                    selectedYear = selectedYear,
                    currentYear = currentMonth.year,
                    onYearSelected = { year ->
                        selectedYear = year
                    },
                    onConfirm = {
                        showYearSelector = false
                    },
                    onCancel = {
                        selectedYear = initialSelectedYear
                        showYearSelector = false
                    }
                )
            }

            if (showMonthSelector && !showYearSelector) {
                MonthSelector(
                    selectedYear = selectedYear,
                    selectedMonth = selectedMonth,
                    currentMonth = currentMonth,
                    firstMonth = firstMonth,
                    lastMonth = lastMonth,
                    locale = locale,
                    onPreviousYear = {
                        if (selectedYear > firstMonth.year) {
                            selectedYear--
                        }
                    },
                    onNextYear = {
                        if (selectedYear < lastMonth.year) {
                            selectedYear++
                        }
                    },
                    onOpenYearSelector = {
                        initialSelectedYear = selectedYear
                        showYearSelector = true
                    },
                    onMonthSelected = { month ->
                        selectedMonth = month
                    },
                    onConfirm = {
                        val month = YearMonth.of(
                            selectedYear,
                            selectedMonth
                        )

                        pendingDate = month.atDay(
                            pendingDate.dayOfMonth.coerceAtMost(
                                month.lengthOfMonth()
                            )
                        )

                        coroutineScope.launch {
                            state.scrollToMonth(month)
                        }

                        showMonthSelector = false
                    },
                    onCancel = {
                        showMonthSelector = false
                    }
                )
            }

            if (!showMonthSelector) {
                DaysSelector(
                    state = state,
                    visibleMonth = visibleMonth,
                    headerMonth = headerMonth,
                    today = today,
                    pendingDate = pendingDate,
                    locale = locale,
                    onOpenMonthSelector = {
                        selectedYear = visibleMonth.year
                        selectedMonth = visibleMonth.monthValue
                        showMonthSelector = true
                    },
                    onPreviousMonth = {
                        coroutineScope.launch {
                            state.animateScrollToMonth(
                                visibleMonth.minusMonths(1)
                            )
                        }
                    },
                    onNextMonth = {
                        coroutineScope.launch {
                            state.animateScrollToMonth(
                                visibleMonth.plusMonths(1)
                            )
                        }
                    },
                    onDateSelected = { date ->
                        pendingDate = date
                    }
                )
            }

            if (!showMonthSelector && !showYearSelector) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            showCalendar = false
                        }
                    ) {
                        Text(
                            stringResource(
                                android.R.string.cancel
                            )
                        )
                    }

                    TextButton(
                        onClick = {
                            selectedDate = pendingDate
                            onSelectedDate(selectedDate)
                            showCalendar = false
                        }
                    ) {
                        Text(
                            stringResource(
                                android.R.string.ok
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorCell(
    text: String,
    isSelected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(
                    enabled = enabled,
                    onClick = onClick,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            fontWeight =
                if (isSelected || isCurrent) FontWeight.Bold
                else FontWeight.Normal,
            color = when {
                isSelected -> Color.White
                isCurrent -> CalendarAccent
                !enabled ->
                    MaterialTheme
                        .colorScheme
                        .onSurface
                        .copy(alpha = 0.38f)

                else -> MaterialTheme.colorScheme.onSurface
            },
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) CalendarAccent
                        else Color.Transparent
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
        )
    }
}

@Composable
private fun YearSelector(
    years: List<Int>,
    selectedYear: Int,
    currentYear: Int,
    onYearSelected: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(selectedYear) {
        gridState.scrollToItem(currentYear - selectedYear)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(
                R.string.select_year
            ),
            style = MaterialTheme.typography.titleMedium
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 64.dp),
            state = gridState,
            modifier =
                Modifier
                    .height(300.dp)
                    .verticalScrollbar(
                        state = gridState,
                        itemHeight = 48.dp
                    ),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = years,
                key = { year -> year }
            ) { year ->
                SelectorCell(
                    text = year.toString(),
                    isSelected = year == selectedYear,
                    isCurrent = year == currentYear,
                    onClick = { onYearSelected(year) }
                )
            }
        }

        SelectorActions(
            onConfirm = onConfirm,
            onCancel = onCancel
        )
    }
}

@Composable
private fun MonthSelector(
    selectedYear: Int,
    selectedMonth: Int,
    currentMonth: YearMonth,
    firstMonth: YearMonth,
    lastMonth: YearMonth,
    locale: Locale,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onOpenYearSelector: () -> Unit,
    onMonthSelected: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                enabled = selectedYear > firstMonth.year,
                onClick = onPreviousYear
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = stringResource(
                        R.string.previous_year
                    )
                )
            }

            TextButton(
                onClick = onOpenYearSelector
            ) {
                Text(
                    text = selectedYear.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                enabled = selectedYear < lastMonth.year,
                onClick = onNextYear
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = stringResource(
                        R.string.next_year
                    )
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 80.dp),
            modifier = Modifier.height(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = (1..12).toList(),
                key = { monthNumber -> monthNumber }
            ) { monthNumber ->
                val month = YearMonth.of(
                    selectedYear,
                    monthNumber
                )

                val enabled = month in firstMonth..lastMonth

                SelectorCell(
                    text =
                        month
                            .month
                            .getDisplayName(
                                TextStyle.SHORT,
                                locale
                            )
                            .replaceFirstChar {
                                it.uppercase(locale)
                            },
                    isSelected = monthNumber == selectedMonth,
                    isCurrent = month == currentMonth,
                    enabled = enabled,
                    onClick = { onMonthSelected(monthNumber) }
                )
            }
        }

        SelectorActions(
            onConfirm = onConfirm,
            onCancel = onCancel
        )
    }
}

@Composable
private fun SelectorActions(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onCancel) {
            Text(
                stringResource(
                    android.R.string.cancel
                )
            )
        }

        TextButton(onClick = onConfirm) {
            Text(
                stringResource(
                    android.R.string.ok
                )
            )
        }
    }
}

@Composable
private fun DaysSelector(
    state: CalendarState,
    visibleMonth: YearMonth,
    headerMonth: YearMonth,
    today: LocalDate,
    pendingDate: LocalDate,
    locale: Locale,
    onOpenMonthSelector: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                enabled =
                    !state.isScrollInProgress &&
                            visibleMonth.monthValue > 1,
                onClick = onPreviousMonth
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = stringResource(
                        R.string.previous_month
                    )
                )
            }

            TextButton(
                onClick = onOpenMonthSelector
            ) {
                Text(
                    text = "${
                        headerMonth
                            .month
                            .getDisplayName(
                                TextStyle.FULL,
                                locale
                            )
                            .replaceFirstChar {
                                it.uppercase(locale)
                            }
                    } ${visibleMonth.year}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            IconButton(
                enabled =
                    !state.isScrollInProgress &&
                            visibleMonth.monthValue < 12,
                onClick = onNextMonth
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = stringResource(
                        R.string.next_month
                    )
                )
            }
        }

        HorizontalCalendar(
            state = state,
            dayContent = dayContent@{ day ->
                if (day.position != DayPosition.MonthDate) {
                    Box(Modifier.aspectRatio(1f))

                    return@dayContent
                }

                val isSelected = day.date == pendingDate
                val isToday = day.date == today

                Box(
                    modifier =
                        Modifier
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) {
                                    CalendarAccent
                                } else {
                                    Color.Transparent
                                }
                            )
                            .clickable {
                                onDateSelected(day.date)
                            },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text =
                            day
                                .date
                                .dayOfMonth
                                .toString(),
                        color = when {
                            isSelected -> Color.White
                            isToday -> CalendarAccent
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        fontWeight = if (isSelected || isToday) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            }
        )
    }
}
