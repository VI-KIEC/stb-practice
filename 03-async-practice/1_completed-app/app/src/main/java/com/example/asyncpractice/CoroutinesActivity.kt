package com.example.asyncpractice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.asyncpractice.databinding.ActivityCoroutinesBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CoroutinesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoroutinesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoroutinesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loadButton.setOnClickListener { load() }
        binding.loadButton.requestFocus()
    }

    private fun load() {
        val shouldFail = binding.failCheck.isChecked
        lifecycleScope.launch {
            binding.progress.isVisible = true
            binding.resultText.text = ""
            try {
                val list = FakeRepository.loadSuspend(shouldFail)
                binding.resultText.text = list.joinToString("\n")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                binding.resultText.text = "エラー: ${e.message}"
            } finally {
                binding.progress.isVisible = false
            }
        }
    }
}
