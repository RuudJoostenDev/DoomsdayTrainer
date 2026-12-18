package com.doomsday.trainer

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel

sealed interface Round {
    /** Waiting for a guess; the timer runs from [startedAt] (elapsedRealtime millis). */
    data class Guessing(val startedAt: Long) : Round

    data class Answered(val guess: Int, val correct: Int, val seconds: Double) : Round {
        val isCorrect get() = guess == correct
    }

    /** The explanation was opened before guessing: the answer is shown and the round is not scored. */
    data class Revealed(val correct: Int, val seconds: Double) : Round
}

data class Stats(val guesses: Int = 0, val totalSeconds: Double = 0.0, val correct: Int = 0, val streak: Int = 0, val bestStreak: Int = 0) {
    val wrong get() = guesses - correct
    val average get() = if (guesses == 0) 0.0 else totalSeconds / guesses
    val accuracy get() = if (guesses == 0) 0 else Math.round(correct * 100.0 / guesses).toInt()
}

class TrainerViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("trainer", Context.MODE_PRIVATE)

    var fromYear by mutableIntStateOf(prefs.getInt("from", 1900))
        private set
    var toYear by mutableIntStateOf(prefs.getInt("to", 2099))
        private set

    var stats by mutableStateOf(
        Stats(
            guesses = prefs.getInt("guesses", 0),
            totalSeconds = prefs.getFloat("total", 0f).toDouble(),
            correct = prefs.getInt("correct", 0),
            streak = prefs.getInt("streak", 0),
            bestStreak = prefs.getInt("best", 0),
        )
    )
        private set

    var date by mutableStateOf(Doomsday.randomDate(fromYear, toYear))
        private set

    var round by mutableStateOf<Round>(Round.Guessing(SystemClock.elapsedRealtime()))
        private set

    /** Bumped on every scored guess so the UI can replay the flash animation. */
    var flashId by mutableIntStateOf(0)
        private set

    val explanation get() = Doomsday.explain(date)

    fun elapsedSeconds(startedAt: Long) = (SystemClock.elapsedRealtime() - startedAt) / 1000.0

    fun guess(day: Int) {
        val r = round as? Round.Guessing ?: return
        val seconds = elapsedSeconds(r.startedAt)
        val correct = Doomsday.weekday(date)
        val ok = day == correct
        val s = stats
        val streak = if (ok) s.streak + 1 else 0
        stats = s.copy(
            guesses = s.guesses + 1,
            totalSeconds = s.totalSeconds + seconds,
            correct = s.correct + if (ok) 1 else 0,
            streak = streak,
            bestStreak = maxOf(s.bestStreak, streak),
        )
        round = Round.Answered(day, correct, seconds)
        flashId++
        saveStats()
    }

    /** Called when the explanation is opened. Opening it mid-round reveals the answer. */
    fun reveal() {
        val r = round as? Round.Guessing ?: return
        round = Round.Revealed(Doomsday.weekday(date), elapsedSeconds(r.startedAt))
    }

    fun next() {
        date = Doomsday.randomDate(fromYear, toYear)
        round = Round.Guessing(SystemClock.elapsedRealtime())
    }

    fun setRange(from: Int, to: Int) {
        fromYear = from
        toYear = to
        prefs.edit { putInt("from", from); putInt("to", to) }
        next()
    }

    fun resetStats() {
        stats = Stats()
        saveStats()
    }

    private fun saveStats() = prefs.edit {
        putInt("guesses", stats.guesses)
        putFloat("total", stats.totalSeconds.toFloat())
        putInt("correct", stats.correct)
        putInt("streak", stats.streak)
        putInt("best", stats.bestStreak)
    }
}
