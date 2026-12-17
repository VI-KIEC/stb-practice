package com.example.practice

import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.jakewharton.rxrelay3.BehaviorRelay
import io.reactivex.rxjava3.core.Observable

class BehaviorRelayViewModel : ViewModel() {

    private val _backgroundColorRelay = BehaviorRelay.createDefault(Color.BLUE)

    val backgroundColorRelay: Observable<Int> = _backgroundColorRelay.hide()

    fun changeBackgroundColor() {
        val nextColor = if (_backgroundColorRelay.value == Color.BLUE) {
            Color.GREEN
        } else {
            Color.BLUE
        }
        _backgroundColorRelay.accept(nextColor)
    }
}
