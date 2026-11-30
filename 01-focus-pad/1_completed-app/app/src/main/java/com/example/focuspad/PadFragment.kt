package com.example.focuspad

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.focuspad.databinding.FragmentPadBinding

class PadFragment : Fragment(R.layout.fragment_pad) {

    private var _binding: FragmentPadBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPadBinding.bind(view)

        val buttons: List<Button> = listOf(
            binding.buttonA, binding.buttonB, binding.buttonC,
            binding.buttonD, binding.buttonE, binding.buttonF,
            binding.buttonG, binding.buttonH, binding.buttonI
        )
        buttons.forEach { button ->
            button.setOnClickListener {
                Toast.makeText(requireContext(), "押した: ${button.text}", Toast.LENGTH_SHORT).show()
            }
            button.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    binding.focusText.text = "フォーカス: ${button.text}"
                }
            }
        }
        binding.buttonA.requestFocus()
    }

    fun showKey(keyCode: Int) {
        _binding?.keyText?.text = "最後のキー: ${KeyEvent.keyCodeToString(keyCode)}"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
