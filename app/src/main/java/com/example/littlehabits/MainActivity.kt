package com.example.littlehabits

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var habitAdapter: HabitAdapter
    private lateinit var habitList: List<Habit>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        habitList = listOf(
            Habit(1, "Read", false),
            Habit(2, "Walk", true),
            Habit(3, "Eat Healthy️", false),
            Habit(4, "Study", false)
        )

        val rvHabits = findViewById<RecyclerView>(R.id.rvHabits)
        val fabAddHabit = findViewById<FloatingActionButton>(R.id.fabAddHabit)

        rvHabits.layoutManager = LinearLayoutManager(this)
        habitAdapter = HabitAdapter(habitList)
        rvHabits.adapter = habitAdapter


        fabAddHabit.setOnClickListener {
            Toast.makeText(this, "Hello to Little Habits", Toast.LENGTH_SHORT).show()
        }
    }
}