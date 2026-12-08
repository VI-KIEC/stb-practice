package com.example.practice

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.practice.databinding.CustomButtonBinding

class CustomButton @JvmOverloads constructor (
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr){

    init{
        setBackgroundColor(Color.GRAY)
        isFocusable = true
    }

    private val binding =
        CustomButtonBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    override fun onFocusChanged(
        gainFocus: Boolean,
        direction: Int,
        previousFocusedRect: Rect?
    ) {
        super.onFocusChanged(gainFocus, direction, previousFocusedRect)

        if (gainFocus) {
            setBackgroundColor(Color.RED)
        } else {
            setBackgroundColor(Color.GRAY)
        }
    }

    fun setTitle(text: String) {
        binding.titleText.text = text
    }

    fun setGenre(text: String) {
        binding.genreText.text = text
    }

}