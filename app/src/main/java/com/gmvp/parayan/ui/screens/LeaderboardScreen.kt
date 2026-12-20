package com.gmvp.parayan.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gmvp.parayan.data.model.LeaderboardStats
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.BrassGoldSoft
import com.gmvp.parayan.ui.theme.BrassGoldDark

@Composable
fun LeaderboardScreen(
    contentPadding: PaddingValues,
    stats: LeaderboardStats,
    onBack: () -> Unit
) {
    val s = gmvpStrings()
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text(s.leaderboardTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    s.globalPulseSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Global pulse summary card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PulseMetric("${stats.totalGlobalParayans}", s.totalGlobalParayans)
                PulseMetric("${stats.activeUsersToday}", s.activeUsersLabel)
                PulseMetric("${stats.activeLocationsCount}", s.activeLocationsLabel)
            }
        }

        TabRow(selectedTabIndex = tabIndex, containerColor = Color.Transparent) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(s.tabDevotees) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(s.tabLocations) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(s.tabActiveGroups) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> items(stats.devotees, key = { it.rank }, contentType = { "devotee_rank" }) { d ->
                    RankRowCard(
                        rank = d.rank,
                        title = d.name,
                        subtitle = "${d.location} • ${d.streakDays}d streak",
                        metric = "${d.adhyaysCompleted} अ."
                    )
                }
                1 -> items(stats.locations, key = { it.rank }, contentType = { "location_rank" }) { loc ->
                    RankRowCard(
                        rank = loc.rank,
                        title = "${loc.city}, ${loc.country}",
                        subtitle = "${loc.activeUsers} active devotees",
                        metric = "${loc.parayansCompleted}"
                    )
                }
                2 -> items(stats.activeGroups, key = { it.rank }, contentType = { "group_rank" }) { g ->
                    RankRowCard(
                        rank = g.rank,
                        title = g.title,
                        subtitle = "${g.location} • ${g.members}/21 members",
                        metric = "${g.completedCycles} cycles"
                    )
                }
            }
        }
    }
}

@Composable
private fun PulseMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun RankRowCard(rank: Int, title: String, subtitle: String, metric: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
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
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (rank <= 3) BrassGoldSoft else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (rank <= 3) BrassGoldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(metric, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
