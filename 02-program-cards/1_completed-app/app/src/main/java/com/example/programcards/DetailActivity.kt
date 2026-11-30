package com.example.programcards

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.programcards.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val program = DummyData.findById(id)
        if (program == null) {
            finish()
            return
        }

        binding.titleText.text = program.title
        binding.infoText.text = "${program.channel}ch  ${program.time}"
        binding.descriptionText.text = program.description
        binding.progressView.progress = program.progress
        binding.backButton.setOnClickListener { finish() }
        binding.backButton.requestFocus()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}
