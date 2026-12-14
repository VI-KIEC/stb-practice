package com.example.practice

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.practice.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val activityList = listOf(
        "PublishRelay",
        "BehaviorRelay",
        "Coroutine",
        "CoroutineFlow"
    )



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        val intentList = listOf(
            Intent(this, PublishRelayActivity::class.java),
            Intent(this, BehaviorRelayActivity::class.java),
            Intent(this, CoroutineActivity::class.java),
            Intent(this, CoroutineFlowActivity::class.java),
        )

        val recyclerView = binding.recyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        recyclerView.adapter = ItemAdapter(activityList){itemIndex ->
            startActivity(intentList[itemIndex])
        }
    }
}
