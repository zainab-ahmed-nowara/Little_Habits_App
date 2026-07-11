package com.example.littlehabits

import android.app.AlertDialog
import android.graphics.Paint
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog as AppCompatAlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class HabitAdapter(private val habits: MutableList<Habit>) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    private val activeTimers = HashMap<Int, CountDownTimer>()

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHabitName: TextView = itemView.findViewById(R.id.tvHabitName)
        val cbHabitDone: CheckBox = itemView.findViewById(R.id.cbHabitDone)
        val tvTimer: TextView = itemView.findViewById(R.id.tvTimer)
        val btnStartTimer: ImageButton = itemView.findViewById(R.id.btnStartTimer)
        val btnResetTimer: ImageButton = itemView.findViewById(R.id.btnResetTimer) // Added reset button reference
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val currentHabit = habits[position]
        holder.tvHabitName.text = currentHabit.name

        holder.cbHabitDone.setOnCheckedChangeListener(null)
        holder.cbHabitDone.isChecked = currentHabit.isCompleted

        updateTextStrikethrough(holder.tvHabitName, currentHabit.isCompleted)
        updateTimerText(holder.tvTimer, currentHabit.remainingSeconds)

        activeTimers[currentHabit.id]?.cancel()

        // Set up initial play/pause icon state
        if (activeTimers.containsKey(currentHabit.id)) {
            holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_pause)
            startCountDown(holder, currentHabit)
        } else {
            holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_play)
        }

        // Play / Pause Button Listener
        holder.btnStartTimer.setOnClickListener {
            val context = holder.itemView.context
            if (activeTimers.containsKey(currentHabit.id)) {
                // Pause action
                activeTimers[currentHabit.id]?.cancel()
                activeTimers.remove(currentHabit.id)
                holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_play)
                if (context is MainActivity) context.saveData()
            } else {
                // Play action (only works if time remains)
                if (currentHabit.remainingSeconds > 0L) {
                    holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_pause)
                    startCountDown(holder, currentHabit)
                }
            }
        }

        // Dedicated Reset Button Listener
        holder.btnResetTimer.setOnClickListener {
            val context = holder.itemView.context

            // Cancel running timer if active
            activeTimers[currentHabit.id]?.cancel()
            activeTimers.remove(currentHabit.id)

            // Reset timing values and swap back to Play state graphic
            currentHabit.remainingSeconds = currentHabit.totalTimerSeconds
            updateTimerText(holder.tvTimer, currentHabit.remainingSeconds)
            holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_play)

            if (context is MainActivity) context.saveData()
        }

        holder.cbHabitDone.setOnCheckedChangeListener { _, isChecked ->
            currentHabit.isCompleted = isChecked
            updateTextStrikethrough(holder.tvHabitName, isChecked)

            val context = holder.itemView.context
            if (context is MainActivity) {
                context.saveData()
                context.updateProgressHeader()
            }
        }

        holder.itemView.setOnLongClickListener {
            val context = holder.itemView.context
            AlertDialog.Builder(context)
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete \"${currentHabit.name}\"?")
                .setPositiveButton("Delete") { _, _ ->
                    val currentPosition = holder.adapterPosition
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        activeTimers[currentHabit.id]?.cancel()
                        activeTimers.remove(currentHabit.id)
                        habits.removeAt(currentPosition)
                        notifyItemRemoved(currentPosition)
                        if (context is MainActivity) {
                            context.saveData()
                            context.updateProgressHeader()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }

    private fun startCountDown(holder: HabitViewHolder, habit: Habit) {
        val timer = object : CountDownTimer(habit.remainingSeconds * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                habit.remainingSeconds = millisUntilFinished / 1000
                updateTimerText(holder.tvTimer, habit.remainingSeconds)
            }

            override fun onFinish() {
                habit.remainingSeconds = 0
                updateTimerText(holder.tvTimer, 0)
                holder.btnStartTimer.setImageResource(android.R.drawable.ic_media_play)
                activeTimers.remove(habit.id)

                val context = holder.itemView.context
                if (context is MainActivity) context.saveData()
            }
        }
        timer.start()
        activeTimers[habit.id] = timer
    }

    private fun updateTimerText(textView: TextView, totalSeconds: Long) {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        textView.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun updateTextStrikethrough(textView: TextView, isCompleted: Boolean) {
        if (isCompleted) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.setTextColor(ContextCompat.getColor(textView.context, android.R.color.darker_gray))
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.setTextColor(ContextCompat.getColor(textView.context, android.R.color.black))
        }
    }

    override fun getItemCount(): Int = habits.size
}