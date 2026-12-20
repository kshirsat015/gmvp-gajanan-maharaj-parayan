package com.gmvp.parayan.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gmvp.parayan.R
import com.gmvp.parayan.data.calendar.AstronomicalKalnirnayEngine
import com.gmvp.parayan.data.model.AdhyayAssignment
import com.gmvp.parayan.data.model.LeaderboardStats
import com.gmvp.parayan.data.model.ParayanGroup
import com.gmvp.parayan.data.model.UserProfile
import com.gmvp.parayan.ui.i18n.AppLanguage
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.FloatingAmber
import com.gmvp.parayan.ui.theme.FloatingContainer
import com.gmvp.parayan.ui.theme.GuruvarContainer
import com.gmvp.parayan.ui.theme.GuruvarGold
import com.gmvp.parayan.ui.theme.TulsiContainer
import com.gmvp.parayan.ui.theme.TulsiGreen
import java.time.LocalDate

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    user: UserProfile,
    leaderboard: LeaderboardStats,
    floatingAlerts: List<Pair<ParayanGroup, AdhyayAssignment>>,
    onAcceptFloating: (groupId: String, adhyayNumber: Int) -> Unit,
    onOpenReader: (adhyayNumber: Int) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenRecording: () -> Unit
) {
    val s = gmvpStrings()
    val panchang = remember { AstronomicalKalnirnayEngine().getDayInfo(LocalDate.now()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header greeting over mandir backdrop
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.mantra,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "${s.jaiGajanan}, ${user.displayName.substringBefore(" ")}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${panchang.marathiMonth} • ${panchang.paksha} ${panchang.tithiNameMarathi}" +
                            (if (s.language == AppLanguage.MARATHI) panchang.specialNoteMr else panchang.specialNoteEn)
                                ?.let { " • $it" }.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.app_lotus_lamp),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                )
            }
        }

        // Core Stats Strip: Streak | Individual Count | Group Count | Global Count
        item(key = "stats", contentType = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${user.personalStreak}",
                    label = "${s.personalStreak} (${s.daysUnit})",
                    tint = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onOpenCalendar
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.AutoStories,
                    value = "${user.totalAdhyaysRead}",
                    label = s.individualRead,
                    tint = TulsiGreen,
                    bg = TulsiContainer,
                    onClick = { onOpenReader(user.nextSimultaneousAdhyay) }
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Groups,
                    value = "${user.joinedGroupIds.size}/3",
                    label = s.groupParayans,
                    tint = MaterialTheme.colorScheme.secondary,
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onOpenGroups
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Public,
                    value = "${leaderboard.totalGlobalParayans}",
                    label = s.globalActive,
                    tint = GuruvarGold,
                    bg = GuruvarContainer,
                    onClick = onOpenLeaderboard
                )
            }
        }

        // Pickup Notification Banner if any floating Adhyay is unclaimed
        floatingAlerts.firstOrNull()?.let { (group, assignment) ->
            item(key = "floating_alert", contentType = "alert") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = FloatingContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = FloatingAmber,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.floatingAlertTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = "${group.title} • ${s.adhyayPrefix} ${assignment.adhyayNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF92400E)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onAcceptFloating(group.id, assignment.adhyayNumber) },
                            colors = ButtonDefaults.buttonColors(containerColor = FloatingAmber),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(s.acceptHandover, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Simultaneous Next Adhyay Card (e.g., if read 10 -> next is 11)
        item(key = "next_adhyay", contentType = "hero") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.continueReadingTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = s.marathiOnlyBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${s.adhyayPrefix} ${user.nextSimultaneousAdhyay} / २१",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (user.lastReadAdhyay > 0) {
                        Text(
                            text = "Last read: ${s.adhyayPrefix} ${user.lastReadAdhyay} → Next: ${s.adhyayPrefix} ${user.nextSimultaneousAdhyay}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenReader(user.nextSimultaneousAdhyay) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.openReader)
                        }
                        FilledTonalButton(
                            onClick = { onOpenReader(user.activePageAdhyay) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(s.onePageDayMode)
                        }
                    }
                }
            }
        }

        // Daily 1-Page Parayan card
        item(key = "daily_one_page", contentType = "card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenReader(user.activePageAdhyay) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(TulsiContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "१",
                            style = MaterialTheme.typography.titleLarge,
                            color = TulsiGreen
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.dailyOnePageTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${s.dailyOnePageSubtitle} • ${user.totalPagesRead} pages read",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick shortcuts
        item(key = "shortcuts", contentType = "shortcuts") {
            Text(
                text = s.quickActions,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShortcutButton(Modifier.weight(1f), Icons.Rounded.Public, s.actionLeaderboard, onOpenLeaderboard)
                ShortcutButton(Modifier.weight(1f), Icons.Rounded.Mic, s.actionRecord, onOpenRecording)
                ShortcutButton(Modifier.weight(1f), Icons.Rounded.CalendarMonth, s.actionCalendar, onOpenCalendar)
                ShortcutButton(Modifier.weight(1f), Icons.Rounded.Groups, s.actionGroups, onOpenGroups)
            }
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ShortcutButton(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
