package com.example.littlehabits

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var habitAdapter: HabitAdapter
    private val habitList = mutableListOf<Habit>()

    private val addHabitLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val habitName = data?.getStringExtra("HABIT_NAME")

            if (habitName != null) {
                val newId = habitList.size + 1
                habitList.add(Habit(newId, habitName, false))

                habitAdapter.notifyItemInserted(habitList.size - 1)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (habitList.isEmpty()) {
            habitList.add(Habit(1, "Study Kotlin", false))
            habitList.add(Habit(2, "Study UX", false))
        }

        val rvHabits = findViewById<RecyclerView>(R.id.rvHabits)
        val fabAddHabit = findViewById<FloatingActionButton>(R.id.fabAddHabit)

        rvHabits.layoutManager = LinearLayoutManager(this)
        habitAdapter = HabitAdapter(habitList)
        rvHabits.adapter = habitAdapter

        fabAddHabit.setOnClickListener {
            val intent = Intent(this, AddHabitActivity::class.java)
            addHabitLauncher.launch(intent)
        }
    }
}