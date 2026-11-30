package com.example.mvpmvi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mvpmvi.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.failCheck.isChecked = FakeProgramRepository.shouldFail
        binding.failCheck.setOnCheckedChangeListener { _, isChecked ->
            FakeProgramRepository.shouldFail = isChecked
        }
        binding.mvpButton.setOnClickListener {
            startActivity(Intent(this, MvpActivity::class.java))
        }
        binding.mviButton.setOnClickListener {
            startActivity(Intent(this, MviActivity::class.java))
        }
        binding.mvpButton.requestFocus()
    }
}
