package com.example.getgoingfinal.viewmodel

import androidx.lifecycle.ViewModel
import com.example.getgoingfinal.data.model.Activity
import com.example.getgoingfinal.data.model.ActivityType
import com.example.getgoingfinal.data.model.Goal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

class AppViewModel : ViewModel() {

    // StateFlow som håller hela appens state
    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    // Nyckelord för att tolka användarens text till aktiviteter
    private val activityKeywords: Map<String, ActivityType> = mapOf(
        "walk" to ActivityType.WALK,
        "walked" to ActivityType.WALK,
        "walking" to ActivityType.WALK,
        "gym" to ActivityType.GYM,
        "weights" to ActivityType.GYM,
        "workout" to ActivityType.GYM,
        "worked out" to ActivityType.GYM,
        "lifting" to ActivityType.GYM,
        "run" to ActivityType.RUN,
        "ran" to ActivityType.RUN,
        "running" to ActivityType.RUN,
        "jog" to ActivityType.RUN,
        "jogging" to ActivityType.RUN,
        "yoga" to ActivityType.YOGA,
        "stretch" to ActivityType.STRETCH,
        "stretched" to ActivityType.STRETCH,
        "stretching" to ActivityType.STRETCH,
        "cycle" to ActivityType.CYCLE,
        "cycled" to ActivityType.CYCLE,
        "cycling" to ActivityType.CYCLE,
        "bike" to ActivityType.CYCLE,
        "biking" to ActivityType.CYCLE,
        "swim" to ActivityType.SWIM,
        "swam" to ActivityType.SWIM,
        "swimming" to ActivityType.SWIM,
    )

    // Regex för att identifiera duration i text (minuter eller timmar)
    private val durationRegex =
        Regex("""(\d+)\s*(min|minute|minutes|hour|hours|h|m|hr)""", RegexOption.IGNORE_CASE)

    // Lista med motiverande meddelanden
    private val motivations = listOf(
        "Amazing work! Every step counts 💪",
        "You're building great habits! Keep it up 🌟",
        "Consistency is key — and you're nailing it! 🎯",
        "That's the spirit! Your future self thanks you 🙌",
        "Great job showing up today! 🏆",
        "Bam Scored 83! Nothing Is Impossible",
        "LeBron Came Back From 3-1, Never Give Up",
        "Never Give Up, Always Try",
        "You Miss 100% Of the Shots You Do Not Take, So Take This One",
        "Believe You Can And You Are Halfway There",


    )

    // Lägg till ny aktivitet och uppdatera mål
    fun addActivity(
        type: ActivityType,
        label: String,
        duration: Int,
        date: String,
        note: String? = null
    ) {
        val newActivity = Activity(
            type = type,
            label = label,
            duration = duration,
            date = date,
            note = note
        )

        // Uppdatera state: lägg till aktiviteten och uppdatera målprogress
        _state.value = _state.value.copy(
            activities = _state.value.activities + newActivity,
            goals = _state.value.goals.map { goal ->
                if (goal.activityType == type && !goal.completed) {
                    val newCount = goal.currentCount + 1
                    goal.copy(
                        currentCount = newCount,
                        completed = newCount >= goal.targetCount
                    )
                } else {
                    goal
                }
            },
            lastActivityTimestamp = System.currentTimeMillis()
        )
    }

    // Lägg till nytt mål
    fun addGoal(title: String, targetCount: Int, activityType: ActivityType) {
        val newGoal = Goal(
            title = title,
            targetCount = targetCount,
            activityType = activityType,
            startDate = LocalDate.now().toString()
        )

        _state.value = _state.value.copy(
            goals = _state.value.goals + newGoal
        )
    }

    // Ta bort mål baserat på id
    fun removeGoal(id: String) {
        _state.value = _state.value.copy(
            goals = _state.value.goals.filter { it.id != id }
        )
    }

    // Hämta aktiviteter som tillhör denna vecka (från måndag)
    fun getWeekActivities(): List<Activity> {
        val startOfWeek = LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        return _state.value.activities.filter {
            LocalDate.parse(it.date) >= startOfWeek
        }
    }

    // Beräkna procentuell progress för alla aktiva mål
    fun getWeekProgress(): Int {
        val activeGoals = _state.value.goals.filter { !it.completed }

        if (activeGoals.isEmpty()) return 100 // allt klart

        val total = activeGoals.sumOf { it.targetCount }
        val current = activeGoals.sumOf { minOf(it.currentCount, it.targetCount) }

        return ((current.toFloat() / total) * 100).toInt()
    }

    // Hälsningsmeddelande baserat på aktuell tid
    fun getGreeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    // Tolka användarens text till aktivitetstyp och duration
    fun parseActivity(input: String): ParsedActivity? {
        val lower = input.lowercase()
        var foundType: ActivityType? = null

        // Kolla mot alla keywords
        for ((keyword, type) in activityKeywords) {
            if (lower.contains(keyword)) {
                foundType = type
                break
            }
        }

        if (foundType == null) return null

        // Default duration är 30 min
        var duration = 30
        val match = durationRegex.find(lower)

        if (match != null) {
            duration = match.groupValues[1].toInt()
            val unit = match.groupValues[2]
            if (unit.startsWith("h")) {
                duration *= 60
            }
        }

        return ParsedActivity(
            type = foundType,
            duration = duration,
            label = input.trim()
        )
    }

    // Hämta slumpmässigt motiverande meddelande
    fun getRandomMotivation(): String {
        return motivations.random()
    }

    // Skapa initialt state med exempelaktiviteter och mål
    private fun createInitialState(): AppState {
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        return AppState(
            activities = listOf(
                Activity(
                    id = "1",
                    type = ActivityType.WALK,
                    label = "30 min walk",
                    duration = 30,
                    date = today,
                    note = "Morning walk in the park"
                ),
                Activity(
                    id = "2",
                    type = ActivityType.GYM,
                    label = "Upper body workout",
                    duration = 45,
                    date = yesterday
                ),
                Activity(
                    id = "3",
                    type = ActivityType.STRETCH,
                    label = "Morning stretch",
                    duration = 15,
                    date = yesterday
                )
            ),
            goals = listOf(
                Goal(
                    id = "1",
                    title = "Walk 4 times this week",
                    targetCount = 4,
                    currentCount = 1,
                    activityType = ActivityType.WALK,
                    startDate = today
                ),
                Goal(
                    id = "2",
                    title = "Go to the gym 3 times",
                    targetCount = 3,
                    currentCount = 1,
                    activityType = ActivityType.GYM,
                    startDate = today
                )
            )
        )
    }
}