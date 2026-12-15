package com.example.practice

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice.databinding.ActivityCoroutineFlowBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CoroutineFlowActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoroutineFlowBinding

    private val viewModel: CoroutineStateFlowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCoroutineFlowBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //ボタンを押したら背景色を変更する
        binding.button.setOnClickListener {
            viewModel.changeBackgroundColor()
        }


        // 時計のFlowを監視
        lifecycleScope.launch {
            clockFlow().collect { time ->
                binding.clock.text = time
            }
        }

        // 背景色の状態を監視
        lifecycleScope.launch {
            viewModel.backgroundColorState.collect { color ->
                binding.root.setBackgroundColor(color)
            }
        }
    }

    //Flowを作る関数
    private fun clockFlow(): Flow<String> = flow {
        while(true) {

            val time = SimpleDateFormat(
                "HH:mm:ss",
                Locale.getDefault()
            ).format(Date())

            emit(time)

            delay(1000)
        }
    }

}