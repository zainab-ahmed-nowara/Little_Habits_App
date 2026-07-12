package com.example.littlehabits

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HabitRepository(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("shared_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Save habits for a specific calendar snapshot date
    fun saveHabitsForDate(dateKey: String, habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habit_list_$dateKey", json).apply()
    }

    // Load habits snapshot for a specific day
    fun loadHabitsForDate(dateKey: String): MutableList<Habit> {
        val json = sharedPreferences.getString("habit_list_$dateKey", null)
        val type = object : TypeToken<ArrayList<Habit>>() {}.type

        if (json != null) {
            return gson.fromJson(json, type)
        } else {
            // It's a brand new day! Generate structural copy from master definitions
            return getNewDayHabitsTemplate()
        }
    }

    // Helper to carry forward habit listings while clearing daily progress checklists
    private fun getNewDayHabitsTemplate(): MutableList<Habit> {
        val masterJson = sharedPreferences.getString("habit_list_master", null)
        val type = object : TypeToken<ArrayList<Habit>>() {}.type

        val baseList: List<Habit> = if (masterJson != null) {
            gson.fromJson(masterJson, type)
        } else {
            // Fallback initial structures if app is launched for the first time
            listOf(
                Habit(1, "Study Kotlin", false, 1500, 1500),
                Habit(2, "Study UX", false, 1500, 1500)
            )
        }

        // Return a structural copy with reset completion marks and countdown timers
        return baseList.map {
            Habit(
                id = it.id,
                name = it.name,
                isCompleted = false,
                totalTimerSeconds = it.totalTimerSeconds,
                remainingSeconds = it.totalTimerSeconds
            )
        }.toMutableList()
    }

    // Saves the core checklist definition so new days inherit the updated items
    fun saveMasterTemplate(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habit_list_master", json).apply()
    }

    fun calculateProgress(habits: List<Habit>): Int {
        if (habits.isEmpty()) return 0
        val completedCount = habits.count { it.isCompleted }
        return (completedCount * 100) / habits.size
    }

    // New Feature Logic: Traverses past records dynamically to calculate consecutive completion streak
    fun calculateStreak(): Int {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        var streak = 0

        // Look back day-by-day starting with today
        while (true) {
            val dateKey = dateFormat.format(calendar.time)
            val json = sharedPreferences.getString("habit_list_$dateKey", null)
            val type = object : TypeToken<ArrayList<Habit>>() {}.type

            val habits: List<Habit>? = if (json != null) gson.fromJson(json, type) else null

            // Streak increments if the user finished at least one habit on that day
            if (habits != null && habits.any { it.isCompleted }) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1) // Step back to yesterday
            } else {
                // Special safety case: If today hasn't had any habits completed yet,
                // don't break the streak immediately; check if yesterday kept it alive.
                if (dateKey == DateUtils.getTodayDateString()) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterdayKey = dateFormat.format(calendar.time)
                    val yesterdayJson = sharedPreferences.getString("habit_list_$yesterdayKey", null)
                    val yesterdayHabits: List<Habit>? = if (yesterdayJson != null) gson.fromJson(yesterdayJson, type) else null

                    if (yesterdayHabits != null && yesterdayHabits.any { it.isCompleted }) {
                        // Yesterday is complete, meaning the streak is still valid, waiting on today!
                        calendar.add(Calendar.DAY_OF_YEAR, 0)
                        continue
                    }
                }
                break // Break sequence when a complete gap is detected
            }
        }
        return streak
    }
}