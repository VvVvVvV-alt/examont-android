package com.examont.core.game

import java.time.LocalDate

/**
 * Правила бесплатного доступа и наград.
 *
 * Экономика:
 *  - 2 бесплатных сборника в день (по 60–70 заданий каждый);
 *  - ежедневный бонус даёт +25 XP и 1 бонусный пропуск в сборник (итого 2–3 сборника в день);
 *  - после исчерпания лимита реклама даёт пакет из 5–10 дополнительных заданий
 *    (не более 3 просмотров рекламы в день);
 *  - XP: 10 за верный ответ, 2 за неверный, бонус за серию верных (до +10),
 *    +50 за завершение сборника, +15 за дневную цель (10 заданий).
 */
object GameRules {
    const val FREE_COLLECTIONS_PER_DAY = 2
    const val MAX_ADS_PER_DAY = 3
    const val AD_PACK_MIN = 5
    const val AD_PACK_MAX = 10
    const val DAILY_BONUS_XP = 25
    const val COLLECTION_BONUS_XP = 50
    const val DAILY_GOAL_TASKS = 10
    const val DAILY_GOAL_BONUS_XP = 15
    const val CORRECT_XP = 10
    const val WRONG_XP = 2
    const val AD_XP = 3
    const val XP_PER_LEVEL = 100
    const val BLITZ_QUESTIONS = 10
    const val BLITZ_SECONDS = 15
}

data class DailyState(
    val date: String = "",
    val freeCollectionsUsed: Int = 0,
    val bonusPasses: Int = 0,
    val bonusTasks: Int = 0,
    val accessedCollectionIds: Set<String> = emptySet(),
    val adsWatchedToday: Int = 0,
    val bonusClaimed: Boolean = false,
    val dailyGoalRewarded: Boolean = false,
    val tasksSolvedToday: Int = 0,
    val correctToday: Int = 0
)

data class CollectionProgress(
    val nextIndex: Int = 0,
    val correct: Int = 0,
    val wrong: Int = 0,
    val finished: Boolean = false
)

data class GameProgress(
    val xp: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDate: String? = null,
    val combo: Int = 0,
    val totalSolved: Int = 0,
    val totalCorrect: Int = 0,
    val adsWatchedTotal: Int = 0,
    /** Задания, в которых пользователь ошибся и ещё не повторил их верно. */
    val mistakeTaskIds: List<String> = emptyList(),
    /** Лучший результат блиц-опроса (верных из [GameRules.BLITZ_QUESTIONS]). */
    val bestBlitzScore: Int = 0,
    /** Сколько раз запускался блиц-опрос. */
    val blitzRuns: Int = 0,
    /** Сколько случайных заданий решено в режиме «Случайное задание». */
    val randomSolved: Int = 0,
    val daily: DailyState = DailyState(),
    val collections: Map<String, CollectionProgress> = emptyMap()
) {
    val level: Int get() = 1 + xp / GameRules.XP_PER_LEVEL
    val xpInLevel: Int get() = xp % GameRules.XP_PER_LEVEL
    val accuracyPercent: Int
        get() = if (totalSolved == 0) 0 else (totalCorrect * 100) / totalSolved
}

/** Доступ к следующему заданию сборника с учётом дневных лимитов. */
sealed interface AccessState {
    /** Сборник уже открыт сегодня — продолжаем без списания лимитов. */
    data object AlreadyOpen : AccessState

    /** Первое задание сборника сегодня: спишется один бесплатный сборник. */
    data class WillUseFree(val freeLeftAfter: Int) : AccessState

    /** Первое задание сборника сегодня: спишется бонусный пропуск (за ежедневный бонус). */
    data class WillUseBonusPass(val passesLeftAfter: Int) : AccessState

    /** Сборник открыт за рекламу: каждое задание списывает 1 бонусное задание. */
    data class WillUseBonusTasks(val bonusTasks: Int) : AccessState

    /** Лимиты исчерпаны: нужна реклама, бонус или подписка. */
    data object Locked : AccessState
}

data class DailyBonusOutcome(
    val progress: GameProgress,
    val granted: Boolean,
    val xp: Int,
    val passes: Int
)

data class AdRewardOutcome(
    val progress: GameProgress,
    val granted: Boolean,
    val tasks: Int,
    val adsLeftToday: Int
)

data class AnswerOutcome(
    val progress: GameProgress,
    val isCorrect: Boolean,
    val correctVariantId: String,
    val baseXp: Int,
    val comboBonus: Int,
    val completionBonus: Int,
    val goalBonus: Int,
    val totalXp: Int,
    val combo: Int,
    val finishedCollection: Boolean,
    val levelUp: Boolean,
    val newLevel: Int,
    val bonusTasksLeft: Int,
    val freeCollectionsLeft: Int
)

/** Итог ответа в свободных режимах («Случайное задание», «Блиц-опрос»). */
data class PracticeOutcome(
    val progress: GameProgress,
    val isCorrect: Boolean,
    val baseXp: Int,
    val comboBonus: Int,
    val goalBonus: Int,
    val totalXp: Int,
    val combo: Int,
    val levelUp: Boolean,
    val newLevel: Int
)

object GameEngine {

    /** Сбрасывает дневные лимиты при смене дня; серия сгорает, если пропущен день. */
    fun normalize(progress: GameProgress, today: LocalDate): GameProgress {
        val todayStr = today.toString()
        if (progress.daily.date == todayStr) return progress
        var streak = progress.streak
        val last = progress.lastActiveDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (last == null || last.isBefore(today.minusDays(1))) streak = 0
        return progress.copy(
            streak = streak,
            combo = 0,
            daily = DailyState(date = todayStr)
        )
    }

    fun collectionProgress(progress: GameProgress, collectionId: String): CollectionProgress =
        progress.collections[collectionId] ?: CollectionProgress()

    fun accessFor(progress: GameProgress, collectionId: String): AccessState {
        val d = progress.daily
        if (collectionId in d.accessedCollectionIds) return AccessState.AlreadyOpen
        return when {
            d.freeCollectionsUsed < GameRules.FREE_COLLECTIONS_PER_DAY ->
                AccessState.WillUseFree(GameRules.FREE_COLLECTIONS_PER_DAY - d.freeCollectionsUsed - 1)
            d.bonusPasses > 0 -> AccessState.WillUseBonusPass(d.bonusPasses - 1)
            d.bonusTasks > 0 -> AccessState.WillUseBonusTasks(d.bonusTasks)
            else -> AccessState.Locked
        }
    }

    fun claimDailyBonus(progress: GameProgress, today: LocalDate): DailyBonusOutcome {
        val p = normalize(progress, today)
        if (p.daily.bonusClaimed) {
            return DailyBonusOutcome(p, granted = false, xp = 0, passes = 0)
        }
        val daily = p.daily.copy(
            bonusClaimed = true,
            bonusPasses = p.daily.bonusPasses + 1
        )
        val updated = p.copy(
            xp = p.xp + GameRules.DAILY_BONUS_XP,
            daily = daily
        )
        return DailyBonusOutcome(updated, granted = true, xp = GameRules.DAILY_BONUS_XP, passes = 1)
    }

    /** Детерминированный размер пакета 5–10 заданий за просмотр рекламы. */
    fun adPackSize(adsWatchedTotal: Int, today: LocalDate): Int {
        val range = GameRules.AD_PACK_MAX - GameRules.AD_PACK_MIN + 1
        return GameRules.AD_PACK_MIN + ((adsWatchedTotal * 7 + today.dayOfYear) % range)
    }

    fun watchAd(progress: GameProgress, today: LocalDate): AdRewardOutcome {
        val p = normalize(progress, today)
        if (p.daily.adsWatchedToday >= GameRules.MAX_ADS_PER_DAY) {
            return AdRewardOutcome(p, granted = false, tasks = 0, adsLeftToday = 0)
        }
        val reward = adPackSize(p.adsWatchedTotal, today)
        val daily = p.daily.copy(
            adsWatchedToday = p.daily.adsWatchedToday + 1,
            bonusTasks = p.daily.bonusTasks + reward
        )
        val updated = p.copy(
            adsWatchedTotal = p.adsWatchedTotal + 1,
            xp = p.xp + GameRules.AD_XP,
            daily = daily
        )
        return AdRewardOutcome(
            progress = updated,
            granted = true,
            tasks = reward,
            adsLeftToday = GameRules.MAX_ADS_PER_DAY - daily.adsWatchedToday
        )
    }

    /**
     * Учитывает ответ на задание. Возвращает null, если сборник заблокирован
     * дневным лимитом (нужно посмотреть рекламу или забрать бонус).
     */
    fun answer(
        progress: GameProgress,
        today: LocalDate,
        collectionId: String,
        collectionSize: Int,
        isCorrect: Boolean,
        taskId: String? = null
    ): AnswerOutcome? {
        val p = normalize(progress, today)
        val access = accessFor(p, collectionId)
        if (access == AccessState.Locked) return null

        var daily = p.daily
        when (access) {
            is AccessState.WillUseFree -> daily = daily.copy(
                freeCollectionsUsed = daily.freeCollectionsUsed + 1,
                accessedCollectionIds = daily.accessedCollectionIds + collectionId
            )
            is AccessState.WillUseBonusPass -> daily = daily.copy(
                bonusPasses = (daily.bonusPasses - 1).coerceAtLeast(0),
                accessedCollectionIds = daily.accessedCollectionIds + collectionId
            )
            is AccessState.WillUseBonusTasks -> daily = daily.copy(
                bonusTasks = (daily.bonusTasks - 1).coerceAtLeast(0)
            )
            AccessState.AlreadyOpen -> Unit
            AccessState.Locked -> return null
        }

        val cp = collectionProgress(p, collectionId)
        val newCombo = if (isCorrect) p.combo + 1 else 0
        val baseXp = if (isCorrect) GameRules.CORRECT_XP else GameRules.WRONG_XP
        val comboBonus = if (isCorrect) minOf(maxOf(newCombo - 1, 0) * 2, 10) else 0

        val nextIndex = (cp.nextIndex + 1).coerceAtMost(collectionSize)
        var finished = cp.finished
        var completionBonus = 0
        if (!cp.finished && collectionSize > 0 && nextIndex >= collectionSize) {
            finished = true
            completionBonus = GameRules.COLLECTION_BONUS_XP
        }
        val newCp = cp.copy(
            nextIndex = nextIndex,
            correct = cp.correct + if (isCorrect) 1 else 0,
            wrong = cp.wrong + if (isCorrect) 0 else 1,
            finished = finished
        )

        val tasksSolvedToday = daily.tasksSolvedToday + 1
        val goalBonus = if (!daily.dailyGoalRewarded && tasksSolvedToday >= GameRules.DAILY_GOAL_TASKS) {
            GameRules.DAILY_GOAL_BONUS_XP
        } else {
            0
        }
        daily = daily.copy(
            tasksSolvedToday = tasksSolvedToday,
            correctToday = daily.correctToday + if (isCorrect) 1 else 0,
            dailyGoalRewarded = daily.dailyGoalRewarded || goalBonus > 0
        )

        val todayStr = today.toString()
        var streak = p.streak
        if (p.lastActiveDate != todayStr) {
            val last = p.lastActiveDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            streak = if (last != null && last == today.minusDays(1)) p.streak + 1 else 1
        }

        // Разбор ошибок: неверный ответ добавляет задание в список, верный — убирает.
        val mistakes = when {
            taskId == null -> p.mistakeTaskIds
            isCorrect -> p.mistakeTaskIds - taskId
            taskId in p.mistakeTaskIds -> p.mistakeTaskIds
            else -> p.mistakeTaskIds + taskId
        }

        val totalXp = baseXp + comboBonus + completionBonus + goalBonus
        val updated = p.copy(
            xp = p.xp + totalXp,
            streak = streak,
            bestStreak = maxOf(p.bestStreak, streak),
            lastActiveDate = todayStr,
            combo = newCombo,
            totalSolved = p.totalSolved + 1,
            totalCorrect = p.totalCorrect + if (isCorrect) 1 else 0,
            mistakeTaskIds = mistakes,
            daily = daily,
            collections = p.collections + (collectionId to newCp)
        )

        return AnswerOutcome(
            progress = updated,
            isCorrect = isCorrect,
            correctVariantId = "",
            baseXp = baseXp,
            comboBonus = comboBonus,
            completionBonus = completionBonus,
            goalBonus = goalBonus,
            totalXp = totalXp,
            combo = newCombo,
            finishedCollection = finished,
            levelUp = updated.level > p.level,
            newLevel = updated.level,
            bonusTasksLeft = daily.bonusTasks,
            freeCollectionsLeft = GameRules.FREE_COLLECTIONS_PER_DAY - daily.freeCollectionsUsed
        )
    }

    /**
     * Ответ в свободном режиме: «Случайное задание» или «Блиц-опрос».
     * Не расходует дневные лимиты сборников и не двигает прогресс сборника,
     * но начисляет XP, влияет на серию, цель дня, статистику и разбор ошибок.
     */
    fun practiceAnswer(
        progress: GameProgress,
        today: LocalDate,
        isCorrect: Boolean,
        taskId: String? = null,
        countRandom: Boolean = false
    ): PracticeOutcome {
        val p = normalize(progress, today)
        val newCombo = if (isCorrect) p.combo + 1 else 0
        val baseXp = if (isCorrect) GameRules.CORRECT_XP else GameRules.WRONG_XP
        val comboBonus = if (isCorrect) minOf(maxOf(newCombo - 1, 0) * 2, 10) else 0

        val tasksSolvedToday = p.daily.tasksSolvedToday + 1
        val goalBonus = if (!p.daily.dailyGoalRewarded && tasksSolvedToday >= GameRules.DAILY_GOAL_TASKS) {
            GameRules.DAILY_GOAL_BONUS_XP
        } else {
            0
        }
        val daily = p.daily.copy(
            tasksSolvedToday = tasksSolvedToday,
            correctToday = p.daily.correctToday + if (isCorrect) 1 else 0,
            dailyGoalRewarded = p.daily.dailyGoalRewarded || goalBonus > 0
        )

        val todayStr = today.toString()
        var streak = p.streak
        if (p.lastActiveDate != todayStr) {
            val last = p.lastActiveDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            streak = if (last != null && last == today.minusDays(1)) p.streak + 1 else 1
        }

        val mistakes = when {
            taskId == null -> p.mistakeTaskIds
            isCorrect -> p.mistakeTaskIds - taskId
            taskId in p.mistakeTaskIds -> p.mistakeTaskIds
            else -> p.mistakeTaskIds + taskId
        }

        val totalXp = baseXp + comboBonus + goalBonus
        val updated = p.copy(
            xp = p.xp + totalXp,
            streak = streak,
            bestStreak = maxOf(p.bestStreak, streak),
            lastActiveDate = todayStr,
            combo = newCombo,
            totalSolved = p.totalSolved + 1,
            totalCorrect = p.totalCorrect + if (isCorrect) 1 else 0,
            mistakeTaskIds = mistakes,
            randomSolved = if (countRandom) p.randomSolved + 1 else p.randomSolved,
            daily = daily
        )

        return PracticeOutcome(
            progress = updated,
            isCorrect = isCorrect,
            baseXp = baseXp,
            comboBonus = comboBonus,
            goalBonus = goalBonus,
            totalXp = totalXp,
            combo = newCombo,
            levelUp = updated.level > p.level,
            newLevel = updated.level
        )
    }

    /** Фиксирует результат блиц-опроса (лучший счёт и число запусков). */
    fun recordBlitz(progress: GameProgress, correct: Int, total: Int = GameRules.BLITZ_QUESTIONS): GameProgress =
        progress.copy(
            blitzRuns = progress.blitzRuns + 1,
            bestBlitzScore = maxOf(progress.bestBlitzScore, correct.coerceIn(0, total))
        )
}
