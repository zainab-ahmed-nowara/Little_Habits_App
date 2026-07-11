package com.example.littlehabits

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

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
            // Fallback initial structures if app is launched for the first time[cite: 4]
            listOf(
                Habit(1, "Study Kotlin", false, 1500, 1500),
            Habit(2, "Study UX", false, 1500, 1500)
            )
        }

        // Return a structural copy with reset completion marks and countdown timers[cite: 2]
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
}