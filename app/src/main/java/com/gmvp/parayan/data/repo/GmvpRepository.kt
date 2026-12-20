package com.gmvp.parayan.data.repo

import android.content.Context
import android.net.Uri
import com.gmvp.parayan.data.model.AdhyayAssignment
import com.gmvp.parayan.data.model.AssignmentStatus
import com.gmvp.parayan.data.model.DevoteeRank
import com.gmvp.parayan.data.model.GroupMessage
import com.gmvp.parayan.data.model.GroupPhoto
import com.gmvp.parayan.data.model.GroupRank
import com.gmvp.parayan.data.model.HistoryType
import com.gmvp.parayan.data.model.LeaderboardStats
import com.gmvp.parayan.data.model.LocationRank
import com.gmvp.parayan.data.model.ParayanGroup
import com.gmvp.parayan.data.model.ParayanHistoryItem
import com.gmvp.parayan.data.model.ParayanMode
import com.gmvp.parayan.data.model.ParayanRecording
import com.gmvp.parayan.data.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.io.File
import java.time.LocalDate
import java.util.UUID

sealed interface RepoResult {
    data object Success : RepoResult
    data class Error(val message: String) : RepoResult
}

/**
 * Unified repository bridging live Firebase (Auth, Firestore, Storage) when
 * `google-services.json` is configured, and an interactive local state layer
 * during Preview Mode before Firebase credentials are supplied.
 */
class GmvpRepository(context: Context) {

    val isFirebaseConfigured: Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    private val auth: FirebaseAuth? get() = if (isFirebaseConfigured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? get() = if (isFirebaseConfigured) FirebaseFirestore.getInstance() else null
    private val storage: FirebaseStorage? get() = if (isFirebaseConfigured) FirebaseStorage.getInstance() else null

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _groups = MutableStateFlow<List<ParayanGroup>>(emptyList())
    val groups: StateFlow<List<ParayanGroup>> = _groups.asStateFlow()

    private val _messagesByGroup = MutableStateFlow<Map<String, List<GroupMessage>>>(emptyMap())
    val messagesByGroup: StateFlow<Map<String, List<GroupMessage>>> = _messagesByGroup.asStateFlow()

    private val _photosByGroup = MutableStateFlow<Map<String, List<GroupPhoto>>>(emptyMap())
    val photosByGroup: StateFlow<Map<String, List<GroupPhoto>>> = _photosByGroup.asStateFlow()

    private val _history = MutableStateFlow<List<ParayanHistoryItem>>(emptyList())
    val history: StateFlow<List<ParayanHistoryItem>> = _history.asStateFlow()

    private val _recordings = MutableStateFlow<List<ParayanRecording>>(emptyList())
    val recordings: StateFlow<List<ParayanRecording>> = _recordings.asStateFlow()

    private val _leaderboard = MutableStateFlow(buildSampleLeaderboard())
    val leaderboard: StateFlow<LeaderboardStats> = _leaderboard.asStateFlow()

    init {
        seedPreviewDataIfNeeded()
        // If Firebase user already signed in, sync profile automatically
        auth?.currentUser?.let { fbUser ->
            _currentUser.value = UserProfile(
                uid = fbUser.uid,
                displayName = fbUser.displayName ?: "Devotee",
                email = fbUser.email ?: "",
                photoUrl = fbUser.photoUrl?.toString() ?: ""
            )
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): RepoResult {
        val fbAuth = auth ?: return RepoResult.Error("Firebase not configured yet. Use Preview Mode until google-services.json is added.")
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = fbAuth.signInWithCredential(credential).await()
            val user = result.user ?: return RepoResult.Error("Google sign-in returned no user.")
            val profile = UserProfile(
                uid = user.uid,
                displayName = user.displayName ?: "GMVP Devotee",
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString() ?: ""
            )
            firestore?.collection("users")?.document(user.uid)
                ?.set(profile, SetOptions.merge())
                ?.await()
            _currentUser.value = profile
            RepoResult.Success
        } catch (e: Exception) {
            RepoResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    fun enterPreviewMode() {
        if (_currentUser.value == null) {
            val today = LocalDate.now()
            val streakDates = (0..5).map { today.minusDays(it.toLong()).toString() }
            _currentUser.value = UserProfile(
                uid = "preview_devotee",
                displayName = "Mahesh Deshmukh",
                email = "devotee@gmvp.app",
                location = "Pune, India",
                personalStreak = 6,
                longestStreak = 14,
                totalAdhyaysRead = 10,
                totalPagesRead = 28,
                lastReadAdhyay = 10,
                nextSimultaneousAdhyay = 11,
                activePageAdhyay = 11,
                activePageIndex = 0,
                joinedGroupIds = listOf("grp_shegaon_1"),
                createdGroupIds = listOf("grp_pune_2"),
                completedDates = streakDates
            )
        }
    }

    fun signOut() {
        auth?.signOut()
        _currentUser.value = null
    }

    fun completeAdhyay(adhyayNumber: Int, groupId: String? = null) {
        val user = _currentUser.value ?: return
        val today = LocalDate.now().toString()
        val updatedDates = (user.completedDates + today).distinct().sorted()
        val newStreak = computeCurrentStreak(updatedDates)
        val nextSim = (adhyayNumber % UserProfile.TOTAL_ADHYAYS) + 1 // e.g., 10 -> 11

        val updated = user.copy(
            lastReadAdhyay = adhyayNumber,
            nextSimultaneousAdhyay = nextSim,
            activePageAdhyay = nextSim,
            activePageIndex = 0,
            totalAdhyaysRead = user.totalAdhyaysRead + 1,
            personalStreak = newStreak,
            longestStreak = maxOf(user.longestStreak, newStreak),
            completedDates = updatedDates,
            updatedAtMillis = System.currentTimeMillis()
        )
        _currentUser.value = updated

        val grpName = groupId?.let { gid -> _groups.value.firstOrNull { it.id == gid }?.title }
        val entry = ParayanHistoryItem(
            id = UUID.randomUUID().toString(),
            dateIso = today,
            timestampMillis = System.currentTimeMillis(),
            adhyayNumber = adhyayNumber,
            type = if (groupId != null) HistoryType.GROUP_SAKHALI else HistoryType.INDIVIDUAL_ADHYAY,
            groupId = groupId,
            groupName = grpName,
            durationMinutes = 18
        )
        _history.update { listOf(entry) + it }

        if (groupId != null) {
            markGroupAssignmentComplete(groupId, adhyayNumber)
        }

        // Sync to Firestore when connected
        firestore?.collection("users")?.document(user.uid)?.set(updated, SetOptions.merge())
        firestore?.collection("users")?.document(user.uid)?.collection("history")?.document(entry.id)?.set(entry)
    }

    fun completeDailyPage(adhyayNumber: Int, pageNumber: Int) {
        val user = _currentUser.value ?: return
        val today = LocalDate.now().toString()
        val updatedDates = (user.completedDates + today).distinct().sorted()
        val newStreak = computeCurrentStreak(updatedDates)
        val updated = user.copy(
            activePageAdhyay = adhyayNumber,
            activePageIndex = pageNumber,
            totalPagesRead = user.totalPagesRead + 1,
            personalStreak = newStreak,
            longestStreak = maxOf(user.longestStreak, newStreak),
            completedDates = updatedDates,
            updatedAtMillis = System.currentTimeMillis()
        )
        _currentUser.value = updated

        val entry = ParayanHistoryItem(
            id = UUID.randomUUID().toString(),
            dateIso = today,
            timestampMillis = System.currentTimeMillis(),
            adhyayNumber = adhyayNumber,
            pageNumber = pageNumber,
            type = HistoryType.DAILY_ONE_PAGE,
            durationMinutes = 5
        )
        _history.update { listOf(entry) + it }
        firestore?.collection("users")?.document(user.uid)?.set(updated, SetOptions.merge())
    }

    /**
     * Unlimited group creation as Admin.
     * Member limit is strictly 21 per group (one per Adhyay).
     */
    fun createGroup(
        title: String,
        location: String,
        welcomeMessage: String,
        mode: ParayanMode,
        photoUri: String = ""
    ): ParayanGroup? {
        val user = _currentUser.value ?: return null
        val id = "grp_${UUID.randomUUID().toString().take(8)}"
        val code = "GMV-${(1000..9999).random()}"
        val assignments = (1..21).map { num ->
            AdhyayAssignment(
                adhyayNumber = num,
                assignedUserId = if (num == 1) user.uid else null,
                assignedUserName = if (num == 1) user.displayName else null,
                status = if (num == 1) AssignmentStatus.ASSIGNED else AssignmentStatus.FLOATING
            )
        }
        val welcome = welcomeMessage.ifBlank { "जय गजानन! गण गण गणात बोते — Welcome to $title." }
        val group = ParayanGroup(
            id = id,
            inviteCode = code,
            title = title.trim(),
            location = location.trim().ifBlank { user.location },
            photoUrl = photoUri,
            adminUserId = user.uid,
            adminName = user.displayName,
            welcomeMessage = welcome,
            mode = mode,
            memberIds = listOf(user.uid),
            memberNames = mapOf(user.uid to user.displayName),
            assignments = assignments,
            completedCycles = 0,
            photoCount = 0
        )
        _groups.update { listOf(group) + it }
        _currentUser.update {
            it?.copy(createdGroupIds = it.createdGroupIds + id)
        }
        addSystemMessage(id, "🙏 $welcome")
        firestore?.collection("groups")?.document(id)?.set(group)
        return group
    }

    /**
     * Enforces BOTH strict rules:
     * 1. Group max 21 members
     * 2. User max 3 joined groups
     */
    fun joinGroup(groupId: String): RepoResult {
        val user = _currentUser.value ?: return RepoResult.Error("Please sign in first.")
        val group = _groups.value.firstOrNull { it.id == groupId }
            ?: return RepoResult.Error("Group not found.")

        if (group.memberIds.contains(user.uid)) return RepoResult.Success
        if (group.isFull) return RepoResult.Error("This group has reached the 21-member limit.")
        if (!user.canJoinAnotherGroup) {
            return RepoResult.Error("You can join up to 3 groups only. Leave a group to join another.")
        }

        val updatedMembers = group.memberIds + user.uid
        val updatedNames = group.memberNames + (user.uid to user.displayName)
        // Assign the first unassigned Adhyay slot or next floating slot
        val nextSlot = group.assignments.firstOrNull { it.assignedUserId == null }?.adhyayNumber
        val updatedAssignments = group.assignments.map { a ->
            if (a.adhyayNumber == nextSlot) {
                a.copy(
                    assignedUserId = user.uid,
                    assignedUserName = user.displayName,
                    status = AssignmentStatus.ASSIGNED
                )
            } else a
        }
        val updatedGroup = group.copy(
            memberIds = updatedMembers,
            memberNames = updatedNames,
            assignments = updatedAssignments
        )
        _groups.update { list -> list.map { if (it.id == groupId) updatedGroup else it } }
        _currentUser.update { it?.copy(joinedGroupIds = it.joinedGroupIds + groupId) }
        addSystemMessage(groupId, "🙏 ${user.displayName} joined! ${group.welcomeMessage}")
        firestore?.collection("groups")?.document(groupId)?.set(updatedGroup, SetOptions.merge())
        return RepoResult.Success
    }

    /**
     * Random Adhyay allocation across all current members (zero duplicates).
     */
    fun allocateRandomly(groupId: String) {
        val group = _groups.value.firstOrNull { it.id == groupId } ?: return
        val members = group.memberIds.shuffled()
        if (members.isEmpty()) return
        val adhyaysShuffled = (1..21).shuffled()

        val updatedAssignments = (1..21).map { num ->
            val idx = adhyaysShuffled.indexOf(num)
            if (idx in members.indices) {
                val uid = members[idx]
                AdhyayAssignment(
                    adhyayNumber = num,
                    assignedUserId = uid,
                    assignedUserName = group.memberNames[uid] ?: "Devotee",
                    status = AssignmentStatus.ASSIGNED
                )
            } else {
                AdhyayAssignment(
                    adhyayNumber = num,
                    status = AssignmentStatus.FLOATING
                )
            }
        }
        val updated = group.copy(mode = ParayanMode.RANDOM, assignments = updatedAssignments)
        _groups.update { list -> list.map { if (it.id == groupId) updated else it } }
        addSystemMessage(groupId, "🎲 Admin randomly allocated Adhyays among ${members.size} members.")
        firestore?.collection("groups")?.document(groupId)?.set(updated, SetOptions.merge())
    }

    /**
     * Release an assigned Adhyay into the Floating handover pool so any member
     * can pick it up. Triggers pickup notification alerts if unclaimed.
     */
    fun releaseToFloating(groupId: String, adhyayNumber: Int) {
        val user = _currentUser.value ?: return
        val group = _groups.value.firstOrNull { it.id == groupId } ?: return
        val updatedAssignments = group.assignments.map { a ->
            if (a.adhyayNumber == adhyayNumber) {
                a.copy(
                    assignedUserId = null,
                    assignedUserName = null,
                    status = AssignmentStatus.FLOATING,
                    releasedAtMillis = System.currentTimeMillis(),
                    releasedByName = user.displayName
                )
            } else a
        }
        val updated = group.copy(assignments = updatedAssignments)
        _groups.update { list -> list.map { if (it.id == groupId) updated else it } }
        addSystemMessage(
            groupId,
            "🔔 Adhyay $adhyayNumber was released by ${user.displayName} into the floating pool. Anyone can accept it!"
        )
        firestore?.collection("groups")?.document(groupId)?.set(updated, SetOptions.merge())
    }

    fun acceptFloatingAdhyay(groupId: String, adhyayNumber: Int) {
        val user = _currentUser.value ?: return
        val group = _groups.value.firstOrNull { it.id == groupId } ?: return
        val updatedAssignments = group.assignments.map { a ->
            if (a.adhyayNumber == adhyayNumber) {
                a.copy(
                    assignedUserId = user.uid,
                    assignedUserName = user.displayName,
                    status = AssignmentStatus.IN_PROGRESS,
                    releasedAtMillis = null
                )
            } else a
        }
        val updated = group.copy(assignments = updatedAssignments)
        _groups.update { list -> list.map { if (it.id == groupId) updated else it } }
        addSystemMessage(groupId, "✅ ${user.displayName} accepted Adhyay $adhyayNumber!")
        firestore?.collection("groups")?.document(groupId)?.set(updated, SetOptions.merge())
    }

    private fun markGroupAssignmentComplete(groupId: String, adhyayNumber: Int) {
        val user = _currentUser.value ?: return
        val group = _groups.value.firstOrNull { it.id == groupId } ?: return
        val updatedAssignments = group.assignments.map { a ->
            if (a.adhyayNumber == adhyayNumber) {
                a.copy(
                    assignedUserId = user.uid,
                    assignedUserName = user.displayName,
                    status = AssignmentStatus.COMPLETED,
                    completedAtMillis = System.currentTimeMillis()
                )
            } else a
        }
        val allDone = updatedAssignments.all { it.status == AssignmentStatus.COMPLETED }
        val updated = group.copy(
            assignments = updatedAssignments,
            completedCycles = if (allDone) group.completedCycles + 1 else group.completedCycles
        )
        _groups.update { list -> list.map { if (it.id == groupId) updated else it } }
        addSystemMessage(groupId, "🌟 ${user.displayName} completed Adhyay $adhyayNumber!")
        firestore?.collection("groups")?.document(groupId)?.set(updated, SetOptions.merge())
    }

    fun sendMessage(groupId: String, text: String) {
        val user = _currentUser.value ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val msg = GroupMessage(
            id = UUID.randomUUID().toString(),
            groupId = groupId,
            senderId = user.uid,
            senderName = user.displayName,
            text = clean,
            isSystem = false
        )
        _messagesByGroup.update { map ->
            map + (groupId to (map[groupId].orEmpty() + msg))
        }
        firestore?.collection("groups")?.document(groupId)?.collection("messages")?.document(msg.id)?.set(msg)
    }

    private fun addSystemMessage(groupId: String, text: String) {
        val msg = GroupMessage(
            id = UUID.randomUUID().toString(),
            groupId = groupId,
            senderId = "system",
            senderName = "GMVP",
            text = text,
            isSystem = true
        )
        _messagesByGroup.update { map ->
            map + (groupId to (map[groupId].orEmpty() + msg))
        }
    }

    /**
     * Enforces strict 10-photo limit per group.
     */
    fun addGroupPhoto(groupId: String, imageUrl: String, caption: String): RepoResult {
        val user = _currentUser.value ?: return RepoResult.Error("Please sign in.")
        val currentPhotos = _photosByGroup.value[groupId].orEmpty()
        if (currentPhotos.size >= ParayanGroup.MAX_PHOTOS) {
            return RepoResult.Error("Photo limit reached (10 photos maximum per group).")
        }
        val photo = GroupPhoto(
            id = UUID.randomUUID().toString(),
            groupId = groupId,
            uploaderId = user.uid,
            uploaderName = user.displayName,
            imageUrl = imageUrl,
            caption = caption.trim().ifBlank { "Jai Gajanan 🙏" }
        )
        _photosByGroup.update { map ->
            map + (groupId to (currentPhotos + photo))
        }
        _groups.update { list ->
            list.map { if (it.id == groupId) it.copy(photoCount = currentPhotos.size + 1) else it }
        }
        firestore?.collection("groups")?.document(groupId)?.collection("photos")?.document(photo.id)?.set(photo)
        return RepoResult.Success
    }

    fun deleteGroupPhoto(groupId: String, photoId: String) {
        val remaining = _photosByGroup.value[groupId].orEmpty().filterNot { it.id == photoId }
        _photosByGroup.update { it + (groupId to remaining) }
        _groups.update { list ->
            list.map { if (it.id == groupId) it.copy(photoCount = remaining.size) else it }
        }
        firestore?.collection("groups")?.document(groupId)?.collection("photos")?.document(photoId)?.delete()
    }

    fun saveRecording(title: String, adhyayNumber: Int, durationSeconds: Int, localPath: String) {
        val user = _currentUser.value ?: return
        val rec = ParayanRecording(
            id = UUID.randomUUID().toString(),
            userId = user.uid,
            userName = user.displayName,
            title = title.ifBlank { "अध्याय $adhyayNumber पारायण" },
            adhyayNumber = adhyayNumber,
            durationSeconds = durationSeconds,
            localPath = localPath
        )
        _recordings.update { listOf(rec) + it }
    }

    suspend fun uploadRecordingToFirebase(recording: ParayanRecording): RepoResult {
        val st = storage ?: return RepoResult.Error("Connect Firebase to upload recordings to cloud storage.")
        return try {
            val file = File(recording.localPath)
            if (!file.exists()) return RepoResult.Error("Local recording file not found.")
            val ref = st.reference.child("recordings/${recording.userId}/${recording.id}.m4a")
            ref.putFile(Uri.fromFile(file)).await()
            val url = ref.downloadUrl.await().toString()
            val updated = recording.copy(remoteUrl = url)
            _recordings.update { list -> list.map { if (it.id == recording.id) updated else it } }
            firestore?.collection("recordings")?.document(recording.id)?.set(updated)?.await()
            RepoResult.Success
        } catch (e: Exception) {
            RepoResult.Error(e.localizedMessage ?: "Upload failed.")
        }
    }

    fun unclaimedFloatingAlerts(): List<Pair<ParayanGroup, AdhyayAssignment>> {
        val uid = _currentUser.value?.uid ?: return emptyList()
        val results = mutableListOf<Pair<ParayanGroup, AdhyayAssignment>>()
        _groups.value.filter { it.memberIds.contains(uid) }.forEach { grp ->
            grp.assignments
                .filter { it.status == AssignmentStatus.FLOATING && it.releasedByName != null }
                .forEach { results.add(grp to it) }
        }
        return results
    }

    private fun computeCurrentStreak(sortedDates: List<String>): Int {
        if (sortedDates.isEmpty()) return 0
        val set = sortedDates.toSet()
        var cursor = LocalDate.now()
        if (!set.contains(cursor.toString())) {
            cursor = cursor.minusDays(1)
        }
        var count = 0
        while (set.contains(cursor.toString())) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    private fun seedPreviewDataIfNeeded() {
        val sampleNames = listOf(
            "Mahesh Deshmukh", "Sneha Kulkarni", "Prasad Joshi", "Anjali Patil", "Rohan Shinde",
            "Kavita Sawant", "Nikhil Gore", "Vaishali Bhosale", "Amit Pawar", "Pooja Jadhav",
            "Omkar Naik", "Priya Kale"
        )
        val grp1Members = (0 until 12).map { i -> if (i == 0) "preview_devotee" else "u_$i" }
        val grp1Names = grp1Members.mapIndexed { i, uid -> uid to sampleNames[i] }.toMap()
        val grp1Assignments = (1..21).map { num ->
            when {
                num == 7 -> AdhyayAssignment(
                    adhyayNumber = 7,
                    assignedUserId = null,
                    assignedUserName = null,
                    status = AssignmentStatus.FLOATING,
                    releasedAtMillis = System.currentTimeMillis() - 95 * 60_000L,
                    releasedByName = "Rohan Shinde"
                )
                num <= 12 -> AdhyayAssignment(
                    adhyayNumber = num,
                    assignedUserId = grp1Members[num - 1],
                    assignedUserName = sampleNames[num - 1],
                    status = if (num <= 4) AssignmentStatus.COMPLETED else AssignmentStatus.ASSIGNED
                )
                else -> AdhyayAssignment(adhyayNumber = num, status = AssignmentStatus.FLOATING)
            }
        }

        val grp1 = ParayanGroup(
            id = "grp_shegaon_1",
            inviteCode = "GMV-1021",
            title = "Shegaon Bhakti Sakhali",
            location = "Shegaon, Maharashtra",
            adminUserId = "u_1",
            adminName = "Sneha Kulkarni",
            welcomeMessage = "जय गजानन! गण गण गणात बोते — Welcome to our weekly Guruvar Sakhali Parayan.",
            mode = ParayanMode.SAKHALI,
            memberIds = grp1Members,
            memberNames = grp1Names,
            assignments = grp1Assignments,
            completedCycles = 8,
            photoCount = 2
        )

        val grp2 = ParayanGroup(
            id = "grp_pune_2",
            inviteCode = "GMV-2027",
            title = "Pune Kothrud Parayan",
            location = "Pune, India",
            adminUserId = "preview_devotee",
            adminName = "Mahesh Deshmukh",
            welcomeMessage = "श्री गजानन महाराज की जय! Daily simultaneous sequential reading group.",
            mode = ParayanMode.SIMULTANEOUS,
            memberIds = listOf("preview_devotee", "u_2", "u_3", "u_4", "u_5"),
            memberNames = mapOf(
                "preview_devotee" to "Mahesh Deshmukh",
                "u_2" to "Prasad Joshi",
                "u_3" to "Anjali Patil",
                "u_4" to "Rohan Shinde",
                "u_5" to "Kavita Sawant"
            ),
            assignments = (1..21).map { num ->
                AdhyayAssignment(
                    adhyayNumber = num,
                    assignedUserId = if (num <= 5) listOf("preview_devotee", "u_2", "u_3", "u_4", "u_5")[num - 1] else null,
                    assignedUserName = if (num <= 5) listOf("Mahesh Deshmukh", "Prasad Joshi", "Anjali Patil", "Rohan Shinde", "Kavita Sawant")[num - 1] else null,
                    status = if (num <= 5) AssignmentStatus.ASSIGNED else AssignmentStatus.FLOATING
                )
            },
            completedCycles = 3,
            photoCount = 1
        )

        val grp3 = ParayanGroup(
            id = "grp_london_3",
            inviteCode = "GMV-4409",
            title = "Global Diaspora Mandal",
            location = "London, UK",
            adminUserId = "u_8",
            adminName = "Amit Pawar",
            welcomeMessage = "Connecting devotees across UK & Europe for Ekadashi Parayan.",
            mode = ParayanMode.RANDOM,
            memberIds = (0 until 16).map { "uk_$it" },
            memberNames = (0 until 16).associate { "uk_$it" to "Devotee ${it + 1}" },
            assignments = (1..21).map { num ->
                AdhyayAssignment(
                    adhyayNumber = num,
                    assignedUserId = if (num <= 16) "uk_${num - 1}" else null,
                    assignedUserName = if (num <= 16) "Devotee $num" else null,
                    status = if (num <= 9) AssignmentStatus.COMPLETED else AssignmentStatus.ASSIGNED
                )
            },
            completedCycles = 14,
            photoCount = 4
        )

        _groups.value = listOf(grp1, grp2, grp3)

        _messagesByGroup.value = mapOf(
            "grp_shegaon_1" to listOf(
                GroupMessage("m1", "grp_shegaon_1", "system", "GMVP", "🙏 जय गजानन! गण गण गणात बोते — Welcome to our weekly Guruvar Sakhali Parayan.", true),
                GroupMessage("m2", "grp_shegaon_1", "u_1", "Sneha Kulkarni", "Today is Guruvar! Let's complete our assigned Adhyays before 8 PM.", false),
                GroupMessage("m3", "grp_shegaon_1", "system", "GMVP", "🔔 Adhyay 7 was released by Rohan Shinde into the floating pool. Anyone can accept it!", true)
            ),
            "grp_pune_2" to listOf(
                GroupMessage("m4", "grp_pune_2", "system", "GMVP", "🙏 श्री गजानन महाराज की जय! Daily simultaneous sequential reading group.", true)
            )
        )

        _photosByGroup.value = mapOf(
            "grp_shegaon_1" to listOf(
                GroupPhoto("p1", "grp_shegaon_1", "u_1", "Sneha Kulkarni", "", "Morning Mandir Darshan"),
                GroupPhoto("p2", "grp_shegaon_1", "u_2", "Prasad Joshi", "", "Guruvar Deepotsav")
            ),
            "grp_pune_2" to listOf(
                GroupPhoto("p3", "grp_pune_2", "preview_devotee", "Mahesh Deshmukh", "", "Ekadashi Parayan Altar")
            )
        )

        val today = LocalDate.now()
        _history.value = listOf(
            ParayanHistoryItem("h1", today.toString(), System.currentTimeMillis() - 3600_000L, 10, null, HistoryType.INDIVIDUAL_ADHYAY, null, null, 20),
            ParayanHistoryItem("h2", today.minusDays(1).toString(), System.currentTimeMillis() - 86400_000L, 9, null, HistoryType.GROUP_SAKHALI, "grp_shegaon_1", "Shegaon Bhakti Sakhali", 18),
            ParayanHistoryItem("h3", today.minusDays(2).toString(), System.currentTimeMillis() - 172800_000L, 9, 2, HistoryType.DAILY_ONE_PAGE, null, null, 6),
            ParayanHistoryItem("h4", today.minusDays(3).toString(), System.currentTimeMillis() - 259200_000L, 8, null, HistoryType.INDIVIDUAL_ADHYAY, null, null, 19)
        )
    }

    private fun buildSampleLeaderboard(): LeaderboardStats = LeaderboardStats(
        totalGlobalParayans = 14820L,
        activeUsersToday = 1284,
        activeLocationsCount = 46,
        devotees = listOf(
            DevoteeRank(1, "Sneha Kulkarni", "Shegaon, IN", 84, 162),
            DevoteeRank(2, "Amit Pawar", "London, UK", 71, 148),
            DevoteeRank(3, "Prasad Joshi", "Pune, IN", 63, 129),
            DevoteeRank(4, "Anjali Patil", "Nagpur, IN", 52, 114),
            DevoteeRank(5, "Rohan Shinde", "San Jose, US", 44, 98)
        ),
        locations = listOf(
            LocationRank(1, "Shegaon", "India", 312, 4120),
            LocationRank(2, "Pune", "India", 289, 3640),
            LocationRank(3, "Nagpur", "India", 198, 2290),
            LocationRank(4, "Mumbai", "India", 174, 1985),
            LocationRank(5, "London", "United Kingdom", 86, 940),
            LocationRank(6, "San Jose", "United States", 64, 710)
        ),
        activeGroups = listOf(
            GroupRank(1, "Global Diaspora Mandal", "London, UK", 16, 14),
            GroupRank(2, "Shegaon Bhakti Sakhali", "Shegaon, IN", 12, 8),
            GroupRank(3, "Pune Kothrud Parayan", "Pune, IN", 5, 3)
        )
    )
}
