package com.gmvp.parayan

import android.app.Application
import com.gmvp.parayan.audio.TempleAudioManager
import com.gmvp.parayan.data.granth.GranthContentRepository
import com.gmvp.parayan.data.prefs.AppPreferences
import com.gmvp.parayan.data.repo.GmvpRepository
import com.gmvp.parayan.notifications.GmvpNotificationChannels
import com.gmvp.parayan.notifications.ReminderScheduler

class GmvpApplication : Application() {

    lateinit var preferences: AppPreferences
        private set
    lateinit var repository: GmvpRepository
        private set
    lateinit var granthRepository: GranthContentRepository
        private set
    lateinit var audioManager: TempleAudioManager
        private set
    lateinit var reminderScheduler: ReminderScheduler
        private set

    override fun onCreate() {
        super.onCreate()
        GmvpNotificationChannels.createAll(this)
        preferences = AppPreferences(this)
        repository = GmvpRepository(this)
        granthRepository = GranthContentRepository(this)
        audioManager = TempleAudioManager(this)
        reminderScheduler = ReminderScheduler(this)
    }
}
