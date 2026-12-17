package com.example.practice

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.practice.databinding.ActivityBehaviorRelayBinding
import io.reactivex.rxjava3.disposables.CompositeDisposable

class BehaviorRelayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBehaviorRelayBinding
    private val viewModel: BehaviorRelayViewModel by viewModels()
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBehaviorRelayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ボタンが押されたら背景色を変える
        binding.button.setOnClickListener {
            viewModel.changeBackgroundColor()
        }

        disposables.add(
            viewModel.backgroundColorRelay.subscribe { color ->
                binding.root.setBackgroundColor(color)
            }
        )
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }
}
