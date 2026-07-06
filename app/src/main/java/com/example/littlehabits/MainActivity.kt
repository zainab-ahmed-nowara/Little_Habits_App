package com.example.littlehabits

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Toast
import com.google.android.material.floatingactionbutton.FloatingActionButton
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val fabAddHabit = findViewById<FloatingActionButton>(R.id.fabAddHabit)

        fabAddHabit.setOnClickListener {
            Toast.makeText(this, "Hello to Little Habits", Toast.LENGTH_SHORT).show()
        }
    }
}