package com.examont.app.data

import android.content.Context
import com.examont.core.game.GameEngine
import com.examont.core.game.GameProgress
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Локальное хранилище прогресса (XP, серия, лимиты дня, пройденные задания).
 * Пока это SharedPreferences + JSON — без Room/SQLCipher (БД отложена по договорённости).
 */
@Singleton
class ProgressStore @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<GameProgress> = _state.asStateFlow()

    init {
        val normalized = GameEngine.normalize(_state.value, LocalDate.now())
        if (normalized != _state.value) set(normalized)
    }

    @Synchronized
    fun set(progress: GameProgress) {
        _state.value = progress
        prefs.edit().putString(KEY_PROGRESS, gson.toJson(progress)).apply()
    }

    private fun load(): GameProgress {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return GameProgress()
        return runCatching { gson.fromJson(raw, GameProgress::class.java) }.getOrNull() ?: GameProgress()
    }

    companion object {
        private const val PREFS_NAME = "examont_progress"
        private const val KEY_PROGRESS = "game_progress_v1"
    }
}
