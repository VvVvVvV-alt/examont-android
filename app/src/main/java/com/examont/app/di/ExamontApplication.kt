package com.examont.app.di

import android.app.Application
import com.examont.app.ads.AdsManager
import com.examont.app.reminders.ReminderNotifier
import com.examont.app.reminders.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ExamontApplication : Application() {

    @Inject lateinit var adsManager: AdsManager
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onCreate() {
        super.onCreate()
        // Канал уведомлений и ежедневное напоминание (если включено в профиле).
        ReminderNotifier.ensureChannel(this)
        reminderScheduler.schedule()
        // Яндекс РСЯ (Yandex Mobile Ads SDK): инициализация и предзагрузка rewarded-ролика.
        adsManager.init()
    }
}
