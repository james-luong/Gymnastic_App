package com.example.gymnasticsapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gymnasticapp.databinding.ActivityMainBinding
import androidx.core.content.ContextCompat
import com.example.gymnasticapp.R

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var score = 0
    private var currentElement = 0
    private var hasDeduction = false
    private val TAG = "GymnasticsApp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Restore state if available
        savedInstanceState?.let {
            score = it.getInt("score", 0)
            currentElement = it.getInt("currentElement", 0)
            hasDeduction = it.getBoolean("hasDeduction", false)
            Log.d(TAG, "Restored state: score=$score, element=$currentElement, hasDeduction=$hasDeduction")
        }

        updateUI()

        // Perform button logic
        binding.performButton.setOnClickListener {
            Log.d(TAG, "Perform button clicked")
            if (currentElement < 10 && !hasDeduction) {
                currentElement++
                score += when (currentElement) {
                    in 1..3 -> 1
                    in 4..7 -> 2
                    in 8..10 -> 3
                    else -> 0
                }
                score = score.coerceIn(0, 20)
                Log.d(TAG, "Element $currentElement performed, score=$score")
                if (currentElement == 10) {
                    Toast.makeText(this, R.string.routine_complete, Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Routine completed")
                }
                updateUI()
            }
        }

        // Deduction button logic
        binding.deductionButton.setOnClickListener {
            Log.d(TAG, "Deduction button clicked")
            if (currentElement > 0 && currentElement < 10 && !hasDeduction) {
                score -= 2
                score = score.coerceIn(0, 20)
                hasDeduction = true
                Log.d(TAG, "Deduction applied, score=$score")
                updateUI()
            }
        }

        // Reset button logic
        binding.resetButton.setOnClickListener {
            Log.d(TAG, "Reset button clicked")
            score = 0
            currentElement = 0
            hasDeduction = false
            Log.d(TAG, "Reset: score=$score, element=$currentElement")
            updateUI()
        }
    }

    private fun updateUI() {
        // Update score and element display
        binding.scoreText.text = getString(R.string.score, score)
        binding.elementText.text = getString(R.string.element, currentElement)

        // Update score color based on element zone
        val color = when (currentElement) {
            in 1..3 -> R.color.blue
            in 4..7 -> R.color.green
            in 8..10 -> R.color.orange
            else -> R.color.black
        }
        binding.scoreText.setTextColor(ContextCompat.getColor(this, color))

        // Update button states
        binding.performButton.isEnabled = currentElement < 10 && !hasDeduction
        binding.deductionButton.isEnabled = currentElement in 1..9 && !hasDeduction
        Log.d(TAG, "UI updated: performEnabled=${binding.performButton.isEnabled}, deductionEnabled=${binding.deductionButton.isEnabled}")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("currentElement", currentElement)
        outState.putBoolean("hasDeduction", hasDeduction)
        Log.d(TAG, "Saved state: score=$score, element=$currentElement, hasDeduction=$hasDeduction")
    }
}