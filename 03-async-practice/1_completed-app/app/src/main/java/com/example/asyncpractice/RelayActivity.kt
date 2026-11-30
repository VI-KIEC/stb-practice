package com.example.asyncpractice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.asyncpractice.databinding.ActivityRelayBinding

class RelayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityRelayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recreateButton.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.receiverContainer, ReceiverFragment())
                .commit()
        }
    }
}
