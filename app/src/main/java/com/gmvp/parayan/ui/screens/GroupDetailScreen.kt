package com.gmvp.parayan.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.gmvp.parayan.data.model.AssignmentStatus
import com.gmvp.parayan.data.model.GroupMessage
import com.gmvp.parayan.data.model.GroupPhoto
import com.gmvp.parayan.data.model.ParayanGroup
import com.gmvp.parayan.data.model.UserProfile
import com.gmvp.parayan.data.repo.RepoResult
import com.gmvp.parayan.ui.i18n.gmvpStrings
import com.gmvp.parayan.ui.theme.FloatingAmber
import com.gmvp.parayan.ui.theme.FloatingContainer
import com.gmvp.parayan.ui.theme.TulsiContainer
import com.gmvp.parayan.ui.theme.TulsiGreen

@Composable
fun GroupDetailScreen(
    contentPadding: PaddingValues,
    group: ParayanGroup,
    user: UserProfile,
    messages: List<GroupMessage>,
    photos: List<GroupPhoto>,
    onBack: () -> Unit,
    onAllocateRandomly: () -> Unit,
    onReleaseToFloating: (adhyayNumber: Int) -> Unit,
    onAcceptFloating: (adhyayNumber: Int) -> Unit,
    onReadAdhyay: (adhyayNumber: Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onAddPhoto: (imageUrl: String, caption: String) -> RepoResult,
    onDeletePhoto: (photoId: String) -> Unit
) {
    val s = gmvpStrings()
    var tabIndex by remember { mutableIntStateOf(0) }
    var chatDraft by remember { mutableStateOf("") }
    var photoFeedback by remember { mutableStateOf<String?>(null) }
    var viewingPhotoIndex by remember { mutableStateOf<Int?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val res = onAddPhoto(uri.toString(), "Jai Gajanan 🙏")) {
                is RepoResult.Success -> photoFeedback = null
                is RepoResult.Error -> photoFeedback = res.message
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
            .imePadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(group.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "${group.location} • ${s.memberLimitFormat.format(group.memberCount)} • Code: ${group.inviteCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (group.adminUserId == user.uid) {
                IconButton(onClick = onAllocateRandomly) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = s.assignRandomly,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Welcome message card
        if (group.welcomeMessage.isNotBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
            ) {
                Text(
                    text = "🙏 ${s.welcomeBannerTitle}: ${group.welcomeMessage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        TabRow(selectedTabIndex = tabIndex, containerColor = Color.Transparent) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(s.tabAssignments) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(s.tabChat) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("${s.tabPhotos} (${photos.size}/10)") })
        }

        when (tabIndex) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "alloc_row", contentType = "actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAllocateRandomly,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.assignRandomly)
                        }
                    }
                }
                items(
                    items = group.assignments,
                    key = { it.adhyayNumber },
                    contentType = { "assignment_row" }
                ) { a ->
                    val isMine = a.assignedUserId == user.uid
                    val statusBg = when (a.status) {
                        AssignmentStatus.COMPLETED -> TulsiContainer
                        AssignmentStatus.FLOATING -> FloatingContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = statusBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.adhyayPrefix} ${a.adhyayNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(86.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = a.assignedUserName ?: if (a.releasedByName != null) "Floating (from ${a.releasedByName})" else "Available",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = a.status.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (a.status) {
                                        AssignmentStatus.COMPLETED -> TulsiGreen
                                        AssignmentStatus.FLOATING -> FloatingAmber
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                            when {
                                a.status == AssignmentStatus.FLOATING -> Button(
                                    onClick = { onAcceptFloating(a.adhyayNumber) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text(s.acceptFloating) }
                                isMine && a.status != AssignmentStatus.COMPLETED -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onReleaseToFloating(a.adhyayNumber) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text(s.releaseFloatAdhyay, style = MaterialTheme.typography.labelSmall) }
                                    Button(
                                        onClick = { onReadAdhyay(a.adhyayNumber) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text(s.openReader, style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }
            }

            1 -> Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = messages,
                        key = { it.id },
                        contentType = { if (it.isSystem) "sys_msg" else "chat_msg" }
                    ) { msg ->
                        if (msg.isSystem) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = FloatingContainer.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            val isMe = msg.senderId == user.uid
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.align(if (isMe) Alignment.CenterEnd else Alignment.CenterStart)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                        if (!isMe) {
                                            Text(
                                                text = msg.senderName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text(s.chatHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (chatDraft.isNotBlank()) {
                                onSendMessage(chatDraft)
                                chatDraft = ""
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = s.send,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            2 -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.photosLimitLabel.format(photos.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        enabled = photos.size < ParayanGroup.MAX_PHOTOS,
                        onClick = {
                            galleryPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photos.size >= ParayanGroup.MAX_PHOTOS) s.photoLimitReached else s.addPhoto)
                    }
                }
                if (photoFeedback != null) {
                    Text(
                        text = photoFeedback.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = photos,
                        key = { it.id },
                        contentType = { "photo_tile" }
                    ) { photo ->
                        val idx = photos.indexOf(photo)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clickable { viewingPhotoIndex = idx },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (photo.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = photo.imageUrl,
                                        contentDescription = photo.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.PhotoLibrary,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Surface(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                ) {
                                    Text(
                                        text = photo.caption,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen swipeable "Screen of Photos" viewer
    viewingPhotoIndex?.let { startIdx ->
        Dialog(
            onDismissRequest = { viewingPhotoIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val pager = rememberPagerState(initialPage = startIdx.coerceIn(0, (photos.size - 1).coerceAtLeast(0))) {
                photos.size
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { idx ->
                    val p = photos[idx]
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (p.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = p.imageUrl,
                                contentDescription = p.caption,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(96.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(20.dp)
                        ) {
                            Text(p.caption, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text("Shared by ${p.uploaderName} • ${idx + 1} / ${photos.size}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewingPhotoIndex = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                    val current = photos.getOrNull(pager.currentPage)
                    if (current != null && (current.uploaderId == user.uid || group.adminUserId == user.uid)) {
                        IconButton(onClick = {
                            onDeletePhoto(current.id)
                            viewingPhotoIndex = null
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = s.delete, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
