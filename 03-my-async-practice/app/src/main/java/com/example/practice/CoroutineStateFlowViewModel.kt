package com.example.practice

import android.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class CoroutineStateFlowViewModel : ViewModel() {

    private val _backgroundColorState = MutableStateFlow(Color.BLUE)

    val backgroundColorState = _backgroundColorState

    fun changeBackgroundColor() {
        if (_backgroundColorState.value == Color.BLUE) {
            _backgroundColorState.value = Color.GREEN
        } else {
            _backgroundColorState.value = Color.BLUE
        }
    }

}