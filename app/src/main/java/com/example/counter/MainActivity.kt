package com.example.counter

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.counter.databinding.ActivityMainBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var job: Job? = null
    private var number = 0
    private var timeInSeconds = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.btnStart.setOnClickListener {
            val input = binding.time.text.toString().trim()
            if (input.isNotEmpty() && (job == null || job?.isActive == false)) {
                if (input.endsWith("M", ignoreCase = true)) {
                    val num = input.dropLast(1).toInt()
                    timeInSeconds = num * 60
                } else if (input.endsWith("H", ignoreCase = true)) {
                    val num = input.dropLast(1).toInt()
                    timeInSeconds = num * 3600
                } else if (input.endsWith("S", ignoreCase = true)) {
                    val num = input.dropLast(1).toInt()
                    timeInSeconds = num
                } else {
                    timeInSeconds = input.toInt()
                }

                job = lifecycleScope.launch {
                    while (timeInSeconds > 0) {
                        binding.counterCircle.text = timeInSeconds.toString()
                        timeInSeconds--
                        delay(1000)
                    }
                    binding.counterCircle.text = "0"
                }

            } else if (input.isEmpty() && (job == null || job?.isActive == false)) {
                job = lifecycleScope.launch {
                    while (true) {
                        number++
                        binding.counterCircle.text = number.toString()
                        delay(1000)
                    }
                }
            }
        }
        binding.btnPause.setOnClickListener {
            job?.cancel()
            job = null
        }

        binding.btnReset.setOnClickListener {
            job?.cancel()
            job = null
            number = 0
            binding.counterCircle.text = "0"
        }
    }
}
