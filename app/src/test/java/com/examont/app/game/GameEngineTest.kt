package com.examont.app.game

import com.examont.core.game.AccessState
import com.examont.core.game.GameEngine
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

class GameEngineTest {

    private val day1: LocalDate = LocalDate.of(2026, 3, 10)
    private val day2: LocalDate = LocalDate.of(2026, 3, 11)
    private val day3: LocalDate = LocalDate.of(2026, 3, 13)

    @Test
    fun twoCollectionsAreFreePerDay_thirdIsLocked() {
        var p = GameProgress()
        assertThat(GameEngine.accessFor(p, "c1")).isInstanceOf(AccessState.WillUseFree::class.java)

        val first = GameEngine.answer(p, day1, "c1", 60, true)!!
        p = first.progress
        assertThat(p.daily.freeCollectionsUsed).isEqualTo(1)
        assertThat(GameEngine.accessFor(p, "c1")).isEqualTo(AccessState.AlreadyOpen)
        assertThat(GameEngine.accessFor(p, "c2")).isInstanceOf(AccessState.WillUseFree::class.java)

        val second = GameEngine.answer(p, day1, "c2", 60, true)!!
        p = second.progress
        assertThat(p.daily.freeCollectionsUsed).isEqualTo(2)
        assertThat(GameEngine.accessFor(p, "c3")).isEqualTo(AccessState.Locked)
        assertThat(GameEngine.answer(p, day1, "c3", 60, true)).isNull()
    }

    @Test
    fun continuingAnOpenedCollectionDoesNotConsumeExtraLimit() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        repeat(5) { p = GameEngine.answer(p, day1, "c1", 60, true)!!.progress }
        assertThat(p.daily.freeCollectionsUsed).isEqualTo(1)
        assertThat(p.collections["c1"]!!.nextIndex).isEqualTo(6)
    }

    @Test
    fun dailyBonusGivesXpAndThirdCollectionPass() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        p = GameEngine.answer(p, day1, "c2", 60, true)!!.progress
        assertThat(GameEngine.accessFor(p, "c3")).isEqualTo(AccessState.Locked)

        val bonus = GameEngine.claimDailyBonus(p, day1)
        assertThat(bonus.granted).isTrue()
        assertThat(bonus.xp).isEqualTo(GameRules.DAILY_BONUS_XP)
        p = bonus.progress
        assertThat(GameEngine.accessFor(p, "c3")).isEqualTo(AccessState.WillUseBonusPass(0))

        val third = GameEngine.answer(p, day1, "c3", 60, true)!!
        p = third.progress
        assertThat(p.daily.bonusPasses).isEqualTo(0)
        assertThat(p.daily.freeCollectionsUsed).isEqualTo(2)
        assertThat(GameEngine.accessFor(p, "c4")).isEqualTo(AccessState.Locked)

        // Повторно бонус в тот же день не выдаётся.
        val again = GameEngine.claimDailyBonus(p, day1)
        assertThat(again.granted).isFalse()
    }

    @Test
    fun adGivesPackOfFiveToTenTasks_andLimitedToThreePerDay() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        p = GameEngine.answer(p, day1, "c2", 60, true)!!.progress

        var lastLeft = 0
        var totalGranted = 0
        repeat(GameRules.MAX_ADS_PER_DAY) {
            val ad = GameEngine.watchAd(p, day1)
            assertThat(ad.granted).isTrue()
            assertThat(ad.tasks).isAtLeast(GameRules.AD_PACK_MIN)
            assertThat(ad.tasks).isAtMost(GameRules.AD_PACK_MAX)
            totalGranted += ad.tasks
            lastLeft = ad.adsLeftToday
            p = ad.progress
        }
        assertThat(lastLeft).isEqualTo(0)
        assertThat(totalGranted).isIn(com.google.common.collect.Range.closed(15, 30))
        assertThat(GameEngine.accessFor(p, "c3")).isInstanceOf(AccessState.WillUseBonusTasks::class.java)

        val fourth = GameEngine.watchAd(p, day1)
        assertThat(fourth.granted).isFalse()
        assertThat(fourth.tasks).isEqualTo(0)
    }

    @Test
    fun adOnlyAccessSpendsOneBonusTaskPerAnswer() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        p = GameEngine.answer(p, day1, "c2", 60, true)!!.progress
        val ad = GameEngine.watchAd(p, day1)
        p = ad.progress
        val pack = ad.tasks

        assertThat(GameEngine.accessFor(p, "c3")).isEqualTo(AccessState.WillUseBonusTasks(pack))
        p = GameEngine.answer(p, day1, "c3", 60, true)!!.progress
        assertThat(p.daily.bonusTasks).isEqualTo(pack - 1)
        assertThat(p.daily.freeCollectionsUsed).isEqualTo(2)
    }

    @Test
    fun newDayResetsLimitsAndKeepsProgress() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        p = GameEngine.answer(p, day1, "c2", 60, true)!!.progress
        assertThat(GameEngine.accessFor(p, "c3")).isEqualTo(AccessState.Locked)

        val next = GameEngine.normalize(p, day2)
        assertThat(next.daily.freeCollectionsUsed).isEqualTo(0)
        assertThat(next.daily.bonusTasks).isEqualTo(0)
        assertThat(next.collections["c1"]!!.nextIndex).isEqualTo(1)
        assertThat(GameEngine.accessFor(next, "c3")).isInstanceOf(AccessState.WillUseFree::class.java)
    }

    @Test
    fun streakIncrementsOnConsecutiveDaysAndResetsAfterGap() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        assertThat(p.streak).isEqualTo(1)

        p = GameEngine.answer(p, day2, "c1", 60, true)!!.progress
        assertThat(p.streak).isEqualTo(2)
        assertThat(p.bestStreak).isEqualTo(2)

        // Пропуск дня: серия сгорает.
        val afterGap = GameEngine.normalize(p, day3)
        assertThat(afterGap.streak).isEqualTo(0)
        p = GameEngine.answer(afterGap, day3, "c1", 60, true)!!.progress
        assertThat(p.streak).isEqualTo(1)
        assertThat(p.bestStreak).isEqualTo(2)
    }

    @Test
    fun finishingCollectionGivesBonusXpOnce() {
        var p = GameProgress()
        var last = GameEngine.answer(p, day1, "small", 2, true)!!
        p = last.progress
        assertThat(last.finishedCollection).isFalse()
        assertThat(last.completionBonus).isEqualTo(0)

        last = GameEngine.answer(p, day1, "small", 2, true)!!
        p = last.progress
        assertThat(last.finishedCollection).isTrue()
        assertThat(last.completionBonus).isEqualTo(GameRules.COLLECTION_BONUS_XP)
        assertThat(p.collections["small"]!!.finished).isTrue()
    }

    @Test
    fun comboBonusAndDailyGoalBonusAreAwarded() {
        var p = GameProgress()
        val xpBefore = p.xp
        val first = GameEngine.answer(p, day1, "c1", 60, true)!!
        assertThat(first.baseXp).isEqualTo(GameRules.CORRECT_XP)
        assertThat(first.comboBonus).isEqualTo(0)
        p = first.progress

        val second = GameEngine.answer(p, day1, "c1", 60, true)!!
        assertThat(second.combo).isEqualTo(2)
        assertThat(second.comboBonus).isEqualTo(2)
        p = second.progress

        // Добираем до дневной цели в 10 заданий.
        var goalSeen = false
        while (p.daily.tasksSolvedToday < GameRules.DAILY_GOAL_TASKS) {
            val outcome = GameEngine.answer(p, day1, "c1", 60, true)!!
            if (outcome.goalBonus > 0) {
                goalSeen = true
                assertThat(outcome.goalBonus).isEqualTo(GameRules.DAILY_GOAL_BONUS_XP)
            }
            p = outcome.progress
        }
        assertThat(goalSeen).isTrue()
        assertThat(p.daily.dailyGoalRewarded).isTrue()
        assertThat(p.xp).isGreaterThan(xpBefore + GameRules.CORRECT_XP)
    }

    @Test
    fun wrongAnswerResetsComboAndAwardsSmallXp() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, true)!!.progress
        val wrong = GameEngine.answer(p, day1, "c1", 60, false)!!
        assertThat(wrong.isCorrect).isFalse()
        assertThat(wrong.combo).isEqualTo(0)
        assertThat(wrong.baseXp).isEqualTo(GameRules.WRONG_XP)
        assertThat(wrong.comboBonus).isEqualTo(0)
        assertThat(wrong.progress.collections["c1"]!!.wrong).isEqualTo(1)
        assertThat(wrong.progress.collections["c1"]!!.nextIndex).isEqualTo(2)
    }

    @Test
    fun wrongAnswerAddsTaskToMistakeReview_andCorrectAnswerRemovesIt() {
        var p = GameEngine.answer(GameProgress(), day1, "c1", 60, false, "t1")!!.progress
        assertThat(p.mistakeTaskIds).containsExactly("t1")

        // Повторная ошибка в том же задании не дублирует запись.
        p = GameEngine.answer(p, day1, "c1", 60, false, "t1")!!.progress
        assertThat(p.mistakeTaskIds).containsExactly("t1")

        p = GameEngine.answer(p, day1, "c1", 60, false, "t2")!!.progress
        assertThat(p.mistakeTaskIds).containsExactly("t1", "t2").inOrder()

        // Верный ответ убирает задание из разбора.
        p = GameEngine.answer(p, day1, "c1", 60, true, "t1")!!.progress
        assertThat(p.mistakeTaskIds).containsExactly("t2")

        // Без taskId (старые вызовы) разбор ошибок не меняется.
        val withoutTask = GameEngine.answer(p, day1, "c1", 60, true)!!.progress
        assertThat(withoutTask.mistakeTaskIds).containsExactly("t2")
    }

    @Test
    fun adPackSizeIsAlwaysWithinRange() {
        for (total in 0..50) {
            for (offset in 0..30) {
                val size = GameEngine.adPackSize(total, day1.plusDays(offset.toLong()))
                assertThat(size).isAtLeast(GameRules.AD_PACK_MIN)
                assertThat(size).isAtMost(GameRules.AD_PACK_MAX)
            }
        }
    }

    @Test
    fun practiceAnswerDoesNotConsumeLimits_andTracksMistakesAndRandom() {
        val p = GameProgress()
        val wrong = GameEngine.practiceAnswer(p, day1, isCorrect = false, taskId = "t1", countRandom = true)
        assertThat(wrong.isCorrect).isFalse()
        assertThat(wrong.baseXp).isEqualTo(GameRules.WRONG_XP)
        assertThat(wrong.progress.mistakeTaskIds).containsExactly("t1")
        assertThat(wrong.progress.daily.freeCollectionsUsed).isEqualTo(0)
        assertThat(wrong.progress.daily.tasksSolvedToday).isEqualTo(1)
        assertThat(wrong.progress.collections).isEmpty()
        assertThat(wrong.progress.randomSolved).isEqualTo(1)
        assertThat(wrong.progress.streak).isEqualTo(1)

        val correct = GameEngine.practiceAnswer(wrong.progress, day1, isCorrect = true, taskId = "t1")
        assertThat(correct.isCorrect).isTrue()
        assertThat(correct.baseXp).isEqualTo(GameRules.CORRECT_XP)
        assertThat(correct.progress.mistakeTaskIds).isEmpty()
        assertThat(correct.progress.randomSolved).isEqualTo(1)
        assertThat(correct.progress.daily.freeCollectionsUsed).isEqualTo(0)
        assertThat(correct.progress.totalSolved).isEqualTo(2)
        assertThat(correct.progress.totalCorrect).isEqualTo(1)
        assertThat(correct.progress.xp).isEqualTo(GameRules.WRONG_XP + GameRules.CORRECT_XP)
    }

    @Test
    fun practiceAnswerTriggersDailyGoalBonusOnTenthTask() {
        var p = GameProgress()
        var goalBonus = 0
        var lastCombo = 0
        repeat(GameRules.DAILY_GOAL_TASKS) {
            val outcome = GameEngine.practiceAnswer(p, day1, isCorrect = true, taskId = "t$it")
            goalBonus = outcome.goalBonus
            lastCombo = outcome.combo
            p = outcome.progress
        }
        assertThat(goalBonus).isEqualTo(GameRules.DAILY_GOAL_BONUS_XP)
        assertThat(lastCombo).isEqualTo(GameRules.DAILY_GOAL_TASKS)
        assertThat(p.daily.dailyGoalRewarded).isTrue()
        assertThat(p.daily.tasksSolvedToday).isEqualTo(GameRules.DAILY_GOAL_TASKS)
        // Комбо ограничено +10 за ответ.
        val next = GameEngine.practiceAnswer(p, day1, isCorrect = true, taskId = "extra")
        assertThat(next.comboBonus).isEqualTo(10)
        assertThat(next.goalBonus).isEqualTo(0)
    }

    @Test
    fun recordBlitzKeepsBestScoreAndCountsRuns() {
        var p = GameEngine.recordBlitz(GameProgress(), correct = 6)
        assertThat(p.bestBlitzScore).isEqualTo(6)
        assertThat(p.blitzRuns).isEqualTo(1)

        p = GameEngine.recordBlitz(p, correct = 4)
        assertThat(p.bestBlitzScore).isEqualTo(6)
        assertThat(p.blitzRuns).isEqualTo(2)

        p = GameEngine.recordBlitz(p, correct = GameRules.BLITZ_QUESTIONS)
        assertThat(p.bestBlitzScore).isEqualTo(GameRules.BLITZ_QUESTIONS)
        assertThat(p.blitzRuns).isEqualTo(3)
    }
}
