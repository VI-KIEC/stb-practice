package com.example.asyncpractice

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.asyncpractice.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rxButton.setOnClickListener {
            startActivity(Intent(this, RxActivity::class.java))
        }
        binding.coroutinesButton.setOnClickListener {
            startActivity(Intent(this, CoroutinesActivity::class.java))
        }
        binding.relayButton.setOnClickListener {
            startActivity(Intent(this, RelayActivity::class.java))
        }
        binding.rxButton.requestFocus()
    }
}
