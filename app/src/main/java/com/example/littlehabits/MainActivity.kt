package com.example.littlehabits

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var habitAdapter: HabitAdapter
    private lateinit var repository: HabitRepository
    private var habitList = mutableListOf<Habit>()
    private lateinit var tvProgressStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvCurrentDateLabel: TextView
    private lateinit var tvStreakBadge: TextView // Reference hook for new feature
    private lateinit var fabAddHabit: FloatingActionButton

    // Tracks which date the user is actively viewing
    private var selectedDateKey: String = ""

    private val addHabitLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val habitName = data?.getStringExtra("HABIT_NAME")
            val durationSeconds = data?.getLongExtra("HABIT_DURATION", 1500L) ?: 1500L

            if (habitName != null) {
                val newId = habitList.size + 1
                habitList.add(Habit(newId, habitName, false, durationSeconds, durationSeconds))

                habitAdapter.notifyItemRangeInserted(habitList.size - 1, 1)
                saveData()

                repository.saveMasterTemplate(habitList)
                updateProgressHeader()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = HabitRepository(this)

        // Default on launch to today's date context
        selectedDateKey = DateUtils.getTodayDateString()

        tvProgressStatus = findViewById(R.id.tvProgressStatus)
        progressBar = findViewById(R.id.progressBar)
        tvCurrentDateLabel = findViewById(R.id.tvCurrentDateLabel)
        tvStreakBadge = findViewById(R.id.tvStreakBadge) // Connecting view element
        val rvHabits = findViewById<RecyclerView>(R.id.rvHabits)
        fabAddHabit = findViewById(R.id.fabAddHabit)
        val btnSelectDate = findViewById<ImageButton>(R.id.btnSelectDate)

        rvHabits.layoutManager = LinearLayoutManager(this)

        // Load structural initial dataset
        loadDataForSelectedDate()

        habitAdapter = HabitAdapter(habitList)
        rvHabits.adapter = habitAdapter

        fabAddHabit.setOnClickListener {
            val intent = Intent(this, AddHabitActivity::class.java)
            addHabitLauncher.launch(intent)
        }

        // Calendar Button Click Logic
        btnSelectDate.setOnClickListener {
            showDatePicker()
        }
    }

    private fun loadDataForSelectedDate() {
        val habitsData = repository.loadHabitsForDate(selectedDateKey)
        habitList.clear()
        habitList.addAll(habitsData)

        if (::habitAdapter.isInitialized) {
            habitAdapter.notifyDataSetChanged()
        }

        // Update headers and restrict FAB operations on historical dates
        updateProgressHeader()
        updateUiForSelectedDate()
    }

    private fun showDatePicker() {
        // Default fallback to the current system date
        val calendar = Calendar.getInstance()
        var year = calendar.get(Calendar.YEAR)
        var month = calendar.get(Calendar.MONTH)
        var day = calendar.get(Calendar.DAY_OF_MONTH)

        // Parse the currently selected preview date key (e.g., "2026-07-11") if it is valid
        try {
            val dateParts = selectedDateKey.split("-")
            if (dateParts.size == 3) {
                year = dateParts[0].toInt()
                month = dateParts[1].toInt() - 1 // Calendar months are 0-indexed (0 = January)
                day = dateParts[2].toInt()
            }
        } catch (e: Exception) {
            // If parsing fails for any reason, it safely falls back to the current day setup
            e.printStackTrace()
        }

        // Pass the parsed preview dates so the calendar highlights them on open
        val datePickerDialog = DatePickerDialog(this, { _, selYear, selMonth, selDay ->
            val formattedMonth = String.format("%02d", selMonth + 1)
            val formattedDay = String.format("%02d", selDay)

            selectedDateKey = "$selYear-$formattedMonth-$formattedDay"
            loadDataForSelectedDate()
        }, year, month, day)

        datePickerDialog.show()
    }

    private fun updateUiForSelectedDate() {
        val today = DateUtils.getTodayDateString()
        if (selectedDateKey == today) {
            tvCurrentDateLabel.text = "Today"
            fabAddHabit.visibility = View.VISIBLE
        } else {
            tvCurrentDateLabel.text = "$selectedDateKey"
            // Hide adding features on old records to avoid timeline corruption
            fabAddHabit.visibility = View.GONE
        }
    }

    fun saveData() {
        repository.saveHabitsForDate(selectedDateKey, habitList)
    }

    fun updateProgressHeader() {
        if (habitList.isEmpty()) {
            tvProgressStatus.text = "No habits recorded!"
            progressBar.progress = 0
            tvStreakBadge.text = "🔥 Streak: 0 Days"
            return
        }
        val percentage = repository.calculateProgress(habitList)
        tvProgressStatus.text = "Progress: $percentage%"
        progressBar.progress = percentage

        // Live calculation update to reflect changes in streaks instantly
        val streakCount = repository.calculateStreak()
        tvStreakBadge.text = "🔥 Streak: $streakCount Days"
    }
}