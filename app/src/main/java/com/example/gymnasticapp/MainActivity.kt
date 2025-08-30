package com.example.gymnasticapp

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var score = 0
    private var element = 0
    private var deductionTaken = false

    private lateinit var scoreText: TextView
    private lateinit var elementText: TextView
    private lateinit var performBtn: Button
    private lateinit var deductBtn: Button
    private lateinit var resetBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind UI elements
        scoreText = findViewById(R.id.score)
        elementText = findViewById(R.id.elements)
        performBtn = findViewById(R.id.btnPerform)
        deductBtn = findViewById(R.id.btnDeduct)
        resetBtn = findViewById(R.id.btnReset)

        // Restore state if rotated
        if (savedInstanceState != null) {
            score = savedInstanceState.getInt("score")
            element = savedInstanceState.getInt("element")
            deductionTaken = savedInstanceState.getBoolean("deductionTaken")
        }

        updateUI()

        // Perform button logic
        performBtn.setOnClickListener {
            if (deductionTaken) {
                Log.d("GymnasticsApp", "Perform ignored - deduction already taken")
                return@setOnClickListener
            }
            if (element >= 10) {
                Log.d("GymnasticsApp", "Perform ignored - routine complete")
                return@setOnClickListener
            }

            element++

            val points = when (element) {
                in 1..3 -> 1
                in 4..7 -> 2
                in 8..10 -> 3
                else -> 0
            }

            score += points
            if (score > 20) score = 20

            Log.d("GymnasticsApp", "Perform clicked: element=$element, score=$score")
            updateUI()

            if (element == 10) {
                Toast.makeText(this, "Routine complete!", Toast.LENGTH_SHORT).show()
            }
        }

        // Deduction button logic
        deductBtn.setOnClickListener {
            if (element == 0) {
                Toast.makeText(this, "Cannot deduct before first element", Toast.LENGTH_SHORT).show()
                Log.d("GymnasticsApp", "Deduction ignored - before first element")
                return@setOnClickListener
            }
            if (element == 10) {
                Toast.makeText(this, "Cannot deduct after routine complete", Toast.LENGTH_SHORT).show()
                Log.d("GymnasticsApp", "Deduction ignored - after routine")
                return@setOnClickListener
            }
            if (!deductionTaken) {
                score -= 2
                if (score < 0) score = 0
                deductionTaken = true
                Log.d("GymnasticsApp", "Deduction applied: score=$score")
                updateUI()
            }
        }

        // Reset button logic
        resetBtn.setOnClickListener {
            score = 0
            element = 0
            deductionTaken = false
            Log.d("GymnasticsApp", "Reset clicked")
            updateUI()
        }
    }

    // Update UI elements
    private fun updateUI() {
        scoreText.text = String.format("%02d", score)
        elementText.text = String.format("%02d", element)


        // Change score color based on difficulty zone
        when (element) {
            in 1..3 -> scoreText.setTextColor(Color.BLUE)
            in 4..7 -> scoreText.setTextColor(Color.GREEN)
            in 8..10 -> scoreText.setTextColor(Color.rgb(255, 140, 0)) // orange
            else -> scoreText.setTextColor(Color.GRAY)
        }
    }

    // Save state on rotation
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("element", element)
        outState.putBoolean("deductionTaken", deductionTaken)
        Log.d("GymnasticsApp", "State saved: score=$score, element=$element, deduction=$deductionTaken")
    }
}
