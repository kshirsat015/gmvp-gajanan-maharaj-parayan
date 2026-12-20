package com.gmvp.parayan.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gmvp.parayan.data.granth.GranthContentRepository
import com.gmvp.parayan.data.model.UserProfile
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.TulsiContainer
import com.gmvp.parayan.ui.theme.TulsiGreen
import kotlinx.coroutines.launch

@Composable
fun GranthReaderScreen(
    contentPadding: PaddingValues,
    initialAdhyay: Int,
    user: UserProfile,
    granthRepo: GranthContentRepository,
    audioEnabled: Boolean,
    onePageMode: Boolean,
    onToggleAudio: (Boolean) -> Unit,
    onToggleOnePageMode: (Boolean) -> Unit,
    onPlayBell: suspend () -> Unit,
    onPlayEndingMusic: suspend () -> Unit,
    onCompleteAdhyay: (Int) -> Unit,
    onCompleteDailyPage: (adhyay: Int, page: Int) -> Unit
) {
    val s = gmvpStrings()
    val scope = rememberCoroutineScope()
    var selectedAdhyay by remember {
        mutableIntStateOf(if (initialAdhyay in 1..21) initialAdhyay else user.nextSimultaneousAdhyay.coerceIn(1, 21))
    }
    val indexList = remember { granthRepo.loadIndex() }
    val currentAdhyay = remember(selectedAdhyay) { granthRepo.loadAdhyay(selectedAdhyay) }
    var fontSizeSp by remember { mutableFloatStateOf(19f) }
    var pageIdx by remember(selectedAdhyay) { mutableIntStateOf(0) }
    var justCompleted by remember(selectedAdhyay) { mutableStateOf(false) }

    // Ring temple bell when opening an Adhyay if audio is enabled
    LaunchedEffect(selectedAdhyay) {
        if (audioEnabled) onPlayBell()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 12.dp
            )
    ) {
        // Title & Marathi-only badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(s.granthTitle, style = MaterialTheme.typography.titleLarge)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = s.marathiOnlyBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            IconButton(onClick = { onToggleAudio(!audioEnabled) }) {
                Icon(
                    imageVector = if (audioEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = s.bellSoundLabel,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Selector strip for Adhyay 1..21
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(
                items = indexList,
                key = { it.number },
                contentType = { "adhyay_chip" }
            ) { item ->
                val isSelected = item.number == selectedAdhyay
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedAdhyay = item.number },
                    label = { Text("अ. ${item.number}") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Reading mode + Font controls + Bell / Arzav controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = onePageMode,
                    onClick = { onToggleOnePageMode(true) },
                    label = { Text(s.onePageDayMode) }
                )
                FilterChip(
                    selected = !onePageMode,
                    onClick = { onToggleOnePageMode(false) },
                    label = { Text(s.fullAdhyayMode) }
                )
            }
            Row {
                IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(15f) }) {
                    Icon(Icons.Rounded.TextDecrease, contentDescription = "Smaller")
                }
                IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) }) {
                    Icon(Icons.Rounded.TextIncrease, contentDescription = "Larger")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Main Marathi Adhyay Reader Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "॥ श्री गजानन महाराज प्रसन्न ॥",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = currentAdhyay.titleMarathi,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (currentAdhyay.subtitleMarathi.isNotBlank()) {
                    Text(
                        text = currentAdhyay.subtitleMarathi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))

                if (currentAdhyay.hasVerifiedText && currentAdhyay.pages.isNotEmpty()) {
                    val contentText = if (onePageMode) {
                        currentAdhyay.pages[pageIdx.coerceIn(0, currentAdhyay.pages.lastIndex)]
                    } else {
                        currentAdhyay.pages.joinToString("\n\n")
                    }
                    Text(
                        text = contentText,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.65f).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (onePageMode && currentAdhyay.pages.size > 1) {
                        Spacer(Modifier.height(18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                enabled = pageIdx > 0,
                                onClick = { pageIdx-- }
                            ) { Text("Prev") }
                            Text(
                                text = "${s.pageLabel} ${pageIdx + 1} / ${currentAdhyay.pages.size}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            OutlinedButton(
                                enabled = pageIdx < currentAdhyay.pages.lastIndex,
                                onClick = { pageIdx++ }
                            ) { Text("Next") }
                        }
                    }
                } else {
                    // Clean respectful drop-in notice — NO fabricated Granth text
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = s.verifiedContentNoticeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = s.verifiedContentNoticeBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Expected file: assets/granth/adhyay_${"%02d".format(selectedAdhyay)}.json",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Bell & Arzav music buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { scope.launch { onPlayBell() } },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.playBell)
                    }
                    OutlinedButton(
                        onClick = { scope.launch { onPlayEndingMusic() } },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.playEndingMusic)
                    }
                }

                if (justCompleted) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TulsiContainer,
                        modifier = Modifier.clickable {
                            selectedAdhyay = (selectedAdhyay % 21) + 1
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = TulsiGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${s.completedBadge}! Next → ${s.adhyayPrefix} ${(selectedAdhyay % 21) + 1}",
                                color = TulsiGreen,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Completion action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onePageMode) {
                OutlinedButton(
                    onClick = {
                        onCompleteDailyPage(selectedAdhyay, pageIdx + 1)
                        justCompleted = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.completeTodayPage)
                }
            }
            Button(
                onClick = {
                    onCompleteAdhyay(selectedAdhyay)
                    justCompleted = true
                    if (audioEnabled) {
                        scope.launch { onPlayEndingMusic() }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.completeAdhyay)
            }
        }
    }
}
