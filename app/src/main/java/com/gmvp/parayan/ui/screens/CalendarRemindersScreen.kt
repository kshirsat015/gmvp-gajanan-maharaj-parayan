package com.gmvp.parayan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gmvp.parayan.data.calendar.AstronomicalKalnirnayEngine
import com.gmvp.parayan.data.calendar.PanchangDay
import com.gmvp.parayan.data.model.ParayanHistoryItem
import com.gmvp.parayan.data.model.ReminderRule
import com.gmvp.parayan.data.model.ReminderType
import com.gmvp.parayan.data.model.UserProfile
import com.gmvp.parayan.ui.i18n.AppLanguage
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.EkadashiContainer
import com.gmvp.parayan.ui.theme.EkadashiPurple
import com.gmvp.parayan.ui.theme.GuruvarContainer
import com.gmvp.parayan.ui.theme.GuruvarGold
import com.gmvp.parayan.ui.theme.TulsiContainer
import com.gmvp.parayan.ui.theme.TulsiGreen
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
fun CalendarRemindersScreen(
    contentPadding: PaddingValues,
    user: UserProfile,
    history: List<ParayanHistoryItem>,
    reminders: List<ReminderRule>,
    onUpdateReminders: (List<ReminderRule>) -> Unit
) {
    val s = gmvpStrings()
    val engine = remember { AstronomicalKalnirnayEngine() }
    var tabIndex by remember { mutableIntStateOf(0) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val monthDays = remember(currentMonth) { engine.getMonthInfo(currentMonth.year, currentMonth.monthValue) }
    var selectedDay by remember(currentMonth) {
        val today = LocalDate.now()
        val match = monthDays.firstOrNull { it.date == today } ?: monthDays.first()
        mutableStateOf(match)
    }
    val completedDateSet = remember(user.completedDates) { user.completedDates.toSet() }
    val daysToEkadashi = remember { engine.daysUntilNextEkadashi(LocalDate.now()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = contentPadding.calculateTopPadding() + 10.dp,
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        Text(
            text = s.calendarTitle,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))

        TabRow(selectedTabIndex = tabIndex, containerColor = Color.Transparent) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(s.streakCalendarTab) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(s.historyTab) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(s.remindersTab) })
        }

        when (tabIndex) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak summary row
                item(key = "streak_row", contentType = "summary") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryChipCard(
                            modifier = Modifier.weight(1f),
                            title = s.personalStreak,
                            value = "${user.personalStreak} ${s.daysUnit}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        SummaryChipCard(
                            modifier = Modifier.weight(1f),
                            title = s.longestStreak,
                            value = "${user.longestStreak} ${s.daysUnit}",
                            tint = TulsiGreen
                        )
                        SummaryChipCard(
                            modifier = Modifier.weight(1f),
                            title = s.ekadashiBadge,
                            value = "in ${daysToEkadashi}d",
                            tint = EkadashiPurple
                        )
                    }
                }

                // Kalnirnay Calendar Grid
                item(key = "calendar_grid", contentType = "calendar") {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${currentMonth.year}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${s.kalnirnaySection} • ${monthDays.first().marathiMonth}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            // Weekday headers (Sun..Sat)
                            val weekLabels = listOf("S", "M", "T", "W", "T", "F", "S")
                            Row(modifier = Modifier.fillMaxWidth()) {
                                weekLabels.forEachIndexed { idx, label ->
                                    Text(
                                        text = label,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 4) GuruvarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (idx == 4) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            val leadingEmpty = monthDays.first().date.dayOfWeek.value % 7 // Sun=0..Sat=6
                            val totalCells = leadingEmpty + monthDays.size
                            val rows = (totalCells + 6) / 7
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val idx = r * 7 + c - leadingEmpty
                                        if (idx in monthDays.indices) {
                                            val day = monthDays[idx]
                                            CalendarDayCell(
                                                modifier = Modifier.weight(1f),
                                                day = day,
                                                isCompleted = completedDateSet.contains(day.date.toString()),
                                                isSelected = selectedDay.date == day.date,
                                                onClick = { selectedDay = day }
                                            )
                                        } else {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            // Legend
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                LegendDot(TulsiGreen, "Read")
                                LegendDot(GuruvarGold, s.guruvarBadge)
                                LegendDot(EkadashiPurple, s.ekadashiBadge)
                            }
                        }
                    }
                }

                // Selected Day Panchang Details
                item(key = "selected_day_detail", contentType = "detail") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${selectedDay.date} • ${selectedDay.marathiMonth} ${selectedDay.paksha} ${selectedDay.tithiNameMarathi}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val note = if (s.language == AppLanguage.MARATHI) selectedDay.specialNoteMr else selectedDay.specialNoteEn
                            if (!note.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "✨ $note",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (completedDateSet.contains(selectedDay.date.toString())) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "✅ Parayan logged on this day",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TulsiGreen
                                )
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (history.isEmpty()) {
                    item(key = "empty_history", contentType = "empty") {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = s.noHistoryYet,
                                modifier = Modifier.padding(20.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    items(
                        items = history,
                        key = { it.id },
                        contentType = { "history_item" }
                    ) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TulsiContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = TulsiGreen)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    val pageSuffix = item.pageNumber?.let { " • Page $it" }.orEmpty()
                                    Text(
                                        text = "${s.adhyayPrefix} ${item.adhyayNumber}$pageSuffix",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${item.dateIso} • ${item.groupName ?: item.type.name.replace('_', ' ')}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${item.durationMinutes}m",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = reminders,
                    key = { it.id },
                    contentType = { "reminder_rule" }
                ) { rule ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "%02d:%02d • %s".format(rule.hour, rule.minute, rule.type.name),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (rule.type == ReminderType.CUSTOM) {
                                IconButton(onClick = {
                                    onUpdateReminders(reminders.filterNot { it.id == rule.id })
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = s.delete)
                                }
                            }
                            Switch(
                                checked = rule.enabled,
                                onCheckedChange = { checked ->
                                    onUpdateReminders(
                                        reminders.map { if (it.id == rule.id) it.copy(enabled = checked) else it }
                                    )
                                }
                            )
                        }
                    }
                }

                item(key = "add_rem_btn", contentType = "button") {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.addCustomReminder)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var label by remember { mutableStateOf("") }
        var hourText by remember { mutableStateOf("07") }
        var minuteText by remember { mutableStateOf("30") }
        var selectedDow by remember { mutableIntStateOf(4) } // Thursday default

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(s.addCustomReminder) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hourText,
                            onValueChange = { hourText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Hour (0-23)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minuteText,
                            onValueChange = { minuteText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Min (0-59)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S").forEach { (dow, ch) ->
                            FilterChip(
                                selected = selectedDow == dow,
                                onClick = { selectedDow = dow },
                                label = { Text(ch) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 7
                    val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 30
                    val newRule = ReminderRule(
                        id = "custom_${UUID.randomUUID().toString().take(6)}",
                        label = label.ifBlank { "Custom Parayan Reminder" },
                        type = ReminderType.CUSTOM,
                        hour = h,
                        minute = m,
                        dayOfWeek = selectedDow,
                        enabled = true
                    )
                    onUpdateReminders(reminders + newRule)
                    showAddDialog = false
                }) { Text(s.create) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun CalendarDayCell(
    modifier: Modifier,
    day: PanchangDay,
    isCompleted: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isSelected -> MaterialTheme.colorScheme.primary
        day.isEkadashi -> EkadashiContainer
        day.isGuruvar -> GuruvarContainer
        isCompleted -> TulsiContainer
        else -> Color.Transparent
    }
    val fg = when {
        isSelected -> Color.White
        day.isEkadashi -> EkadashiPurple
        day.isGuruvar -> GuruvarGold
        isCompleted -> TulsiGreen
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${day.date.dayOfMonth}",
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                fontWeight = if (day.isEkadashi || day.isGuruvar || isSelected) FontWeight.Bold else FontWeight.Medium
            )
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else TulsiGreen)
                )
            }
        }
    }
}

@Composable
private fun SummaryChipCard(
    modifier: Modifier,
    title: String,
    value: String,
    tint: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
