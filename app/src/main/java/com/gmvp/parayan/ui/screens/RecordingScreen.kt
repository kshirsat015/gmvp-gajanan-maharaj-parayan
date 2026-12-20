package com.gmvp.parayan.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.gmvp.parayan.audio.AudioRecorderManager
import com.gmvp.parayan.data.model.ParayanRecording
import com.gmvp.parayan.data.repo.RepoResult
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.KumkumSecondary
import com.gmvp.parayan.ui.theme.TulsiGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RecordingScreen(
    contentPadding: PaddingValues,
    recordings: List<ParayanRecording>,
    onBack: () -> Unit,
    onSaveRecording: (title: String, adhyay: Int, durationSec: Int, localPath: String) -> Unit,
    onUploadRecording: suspend (ParayanRecording) -> RepoResult
) {
    val s = gmvpStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { AudioRecorderManager(context) }

    var isRecording by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var playingId by remember { mutableStateOf<String?>(null) }
    var titleDraft by remember { mutableStateOf("") }
    var adhyayDraft by remember { mutableStateOf("1") }
    var feedback by remember { mutableStateOf<String?>(null) }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val path = recorder.startRecording()
            if (path != null) {
                isRecording = true
                elapsedSeconds = 0
                feedback = null
            } else {
                feedback = "Unable to start microphone recorder."
            }
        } else {
            feedback = s.permissionRationaleAudio
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            elapsedSeconds++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.stopRecording()
            recorder.stopPlayback()
        }
    }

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
                Text(s.recordingTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(s.recordingSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    label = { Text("Recording title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = adhyayDraft,
                    onValueChange = { adhyayDraft = it.filter(Char::isDigit).take(2) },
                    label = { Text("Adhyay (1-21)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRecording) KumkumSecondary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = if (isRecording) KumkumSecondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (isRecording) {
                            val savedPath = recorder.stopRecording()
                            isRecording = false
                            if (!savedPath.isNullOrBlank()) {
                                val adhyay = adhyayDraft.toIntOrNull()?.coerceIn(1, 21) ?: 1
                                onSaveRecording(titleDraft, adhyay, elapsedSeconds, savedPath)
                                titleDraft = ""
                                feedback = "Saved locally. Tap Upload to sync to Firebase Storage."
                            }
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val path = recorder.startRecording()
                                if (path != null) {
                                    isRecording = true
                                    elapsedSeconds = 0
                                    feedback = null
                                }
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) KumkumSecondary else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(if (isRecording) s.stopRecording else s.startRecording)
                }

                if (feedback != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = feedback.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            text = s.savedRecordings,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(recordings, key = { it.id }, contentType = { "recording_item" }) { rec ->
                val isPlaying = playingId == rec.id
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
                        IconButton(onClick = {
                            if (isPlaying) {
                                recorder.stopPlayback()
                                playingId = null
                            } else {
                                playingId = rec.id
                                recorder.playFile(rec.localPath) { playingId = null }
                            }
                        }) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) s.stop else s.play,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${s.adhyayPrefix} ${rec.adhyayNumber} • %02d:%02d".format(rec.durationSeconds / 60, rec.durationSeconds % 60),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (rec.remoteUrl != null) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = "Uploaded", tint = TulsiGreen)
                        } else {
                            IconButton(onClick = {
                                scope.launch {
                                    when (val res = onUploadRecording(rec)) {
                                        is RepoResult.Success -> feedback = "Uploaded to Firebase Storage!"
                                        is RepoResult.Error -> feedback = res.message
                                    }
                                }
                            }) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = s.uploadRecording, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
