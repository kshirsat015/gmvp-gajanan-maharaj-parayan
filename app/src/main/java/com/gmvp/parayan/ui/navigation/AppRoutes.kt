package com.gmvp.parayan.ui.navigation

import kotlinx.serialization.Serializable

sealed interface GmvpRoute {
    @Serializable data object Onboarding : GmvpRoute
    @Serializable data object Auth : GmvpRoute
    @Serializable data object Home : GmvpRoute
    @Serializable data class Granth(val adhyayNumber: Int = 0) : GmvpRoute
    @Serializable data object Groups : GmvpRoute
    @Serializable data class GroupDetail(val groupId: String) : GmvpRoute
    @Serializable data object Calendar : GmvpRoute
    @Serializable data object Leaderboard : GmvpRoute
    @Serializable data object Recording : GmvpRoute
    @Serializable data object More : GmvpRoute
}
