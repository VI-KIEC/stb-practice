package com.example.practice

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.practice.databinding.ActivityTopBinding

class TopActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTopBinding

    val programs = listOf(
        Program("chikawa","anime"),
        Program("Spiderman","action"),
        Program("Star Wars","sci-fi"),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTopBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val buttons = listOf(
            binding.button1,
            binding.button2,
            binding.button3
        )

        for ((index, button) in buttons.withIndex()) {
            button.setTitle(programs[index].title)
            button.setGenre(programs[index].genre)
        }

        for ((index, button) in buttons.withIndex()) {
            button.setOnClickListener {
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("TITLE", programs[index].title)
                startActivity(intent)
            }
        }
    }
}
