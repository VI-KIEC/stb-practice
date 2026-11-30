package com.example.asyncpractice

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.asyncpractice.databinding.FragmentSenderBinding

class SenderFragment : Fragment(R.layout.fragment_sender) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSenderBinding.bind(view)
        binding.addButton.setOnClickListener { FavoriteEvents.increment() }
    }
}
