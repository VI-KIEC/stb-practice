package com.example.programcards

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.programcards.databinding.ViewProgramCardBinding

class ProgramCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = ViewProgramCardBinding.inflate(LayoutInflater.from(context), this)

    init {
        isFocusable = true
        isClickable = true
        setBackgroundResource(R.drawable.card_bg)
    }

    fun bind(program: Program) {
        binding.titleText.text = program.title
        binding.timeText.text = "${program.channel}ch  ${program.time}"
        binding.progressView.progress = program.progress
    }
}
