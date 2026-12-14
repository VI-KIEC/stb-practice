package com.example.practice

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice.databinding.ActivityCoroutineBinding
import com.example.practice.databinding.ActivityMainBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class CoroutineActivity : AppCompatActivity() {
    private lateinit var binding : ActivityCoroutineBinding

    override fun onCreate(savedInstanceState : Bundle?){
        super.onCreate(savedInstanceState)

        binding = ActivityCoroutineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonView.setOnClickListener {
            binding.textView.text = "番組を取得しています..."
            lifecycleScope.launch {
                fetchProgram()
            }
        }
    }

    private suspend fun fetchProgram() {
        binding.progressCircular.visibility = View.VISIBLE
        delay(5000)
        binding.progressCircular.visibility = View.GONE
        binding.textView.text = "番組を取得しました"
    }
}