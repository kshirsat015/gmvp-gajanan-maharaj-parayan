package com.gmvp.parayan.data.model

import kotlinx.serialization.Serializable

/**
 * Strictly Marathi Adhyay content model loaded from `assets/granth/`.
 * The app ships with an index of all 21 Adhyays of Shri Gajanan Vijay Granth
 * ready for the user's verified Marathi text JSON files.
 */
@Serializable
data class GranthAdhyay(
    val number: Int,
    val titleMarathi: String,
    val subtitleMarathi: String = "",
    val hasVerifiedText: Boolean = false,
    val pages: List<String> = emptyList()
)

@Serializable
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val location: String = "Shegaon, India",
    val preferredLanguage: String = "en",
    val personalStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalAdhyaysRead: Int = 0,
    val totalPagesRead: Int = 0,
    val lastReadAdhyay: Int = 0,
    val nextSimultaneousAdhyay: Int = 1,
    val activePageAdhyay: Int = 1,
    val activePageIndex: Int = 0,
    val joinedGroupIds: List<String> = emptyList(),
    val createdGroupIds: List<String> = emptyList(),
    val completedDates: List<String> = emptyList(), // ISO yyyy-MM-dd
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val canJoinAnotherGroup: Boolean get() = joinedGroupIds.size < MAX_JOINED_GROUPS

    companion object {
        const val MAX_JOINED_GROUPS = 3
        const val TOTAL_ADHYAYS = 21
    }
}

@Serializable
data class ParayanHistoryItem(
    val id: String = "",
    val dateIso: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val adhyayNumber: Int = 1,
    val pageNumber: Int? = null,
    val type: HistoryType = HistoryType.INDIVIDUAL_ADHYAY,
    val groupId: String? = null,
    val groupName: String? = null,
    val durationMinutes: Int = 0
)

@Serializable
enum class HistoryType {
    INDIVIDUAL_ADHYAY,
    DAILY_ONE_PAGE,
    GROUP_SAKHALI,
    GROUP_SIMULTANEOUS,
    FLOATING_PICKUP
}

@Serializable
enum class ParayanMode {
    SAKHALI,
    SIMULTANEOUS,
    RANDOM
}

@Serializable
enum class AssignmentStatus {
    ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    FLOATING
}

@Serializable
data class AdhyayAssignment(
    val adhyayNumber: Int = 1,
    val assignedUserId: String? = null,
    val assignedUserName: String? = null,
    val status: AssignmentStatus = AssignmentStatus.ASSIGNED,
    val releasedAtMillis: Long? = null,
    val releasedByName: String? = null,
    val completedAtMillis: Long? = null
)

@Serializable
data class ParayanGroup(
    val id: String = "",
    val inviteCode: String = "",
    val title: String = "",
    val location: String = "",
    val photoUrl: String = "",
    val adminUserId: String = "",
    val adminName: String = "",
    val welcomeMessage: String = "",
    val mode: ParayanMode = ParayanMode.SAKHALI,
    val memberIds: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val assignments: List<AdhyayAssignment> = emptyList(),
    val completedCycles: Int = 0,
    val photoCount: Int = 0,
    val escalationHours: Int = 2,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val memberCount: Int get() = memberIds.size
    val isFull: Boolean get() = memberIds.size >= MAX_MEMBERS
    val canAddPhoto: Boolean get() = photoCount < MAX_PHOTOS

    companion object {
        const val MAX_MEMBERS = 21
        const val MAX_PHOTOS = 10
    }
}

@Serializable
data class GroupMessage(
    val id: String = "",
    val groupId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val isSystem: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Serializable
data class GroupPhoto(
    val id: String = "",
    val groupId: String = "",
    val uploaderId: String = "",
    val uploaderName: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val uploadedAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class ParayanRecording(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val title: String = "",
    val adhyayNumber: Int = 1,
    val durationSeconds: Int = 0,
    val localPath: String = "",
    val remoteUrl: String? = null,
    val groupId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class ReminderRule(
    val id: String = "",
    val label: String = "",
    val type: ReminderType = ReminderType.CUSTOM,
    val hour: Int = 6,
    val minute: Int = 30,
    val dayOfWeek: Int? = null, // 1=Mon .. 7=Sun (java.time DayOfWeek.value)
    val enabled: Boolean = true
)

@Serializable
enum class ReminderType {
    GURUVAR,
    EKADASHI_CYCLE,
    DAILY,
    CUSTOM
}

data class LeaderboardStats(
    val totalGlobalParayans: Long = 0L,
    val activeUsersToday: Int = 0,
    val activeLocationsCount: Int = 0,
    val devotees: List<DevoteeRank> = emptyList(),
    val locations: List<LocationRank> = emptyList(),
    val activeGroups: List<GroupRank> = emptyList()
)

data class DevoteeRank(
    val rank: Int,
    val name: String,
    val location: String,
    val streakDays: Int,
    val adhyaysCompleted: Int
)

data class LocationRank(
    val rank: Int,
    val city: String,
    val country: String,
    val activeUsers: Int,
    val parayansCompleted: Int
)

data class GroupRank(
    val rank: Int,
    val title: String,
    val location: String,
    val members: Int,
    val completedCycles: Int
)
