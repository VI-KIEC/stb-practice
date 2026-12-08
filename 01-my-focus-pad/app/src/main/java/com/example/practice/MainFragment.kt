package com.example.practice

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.practice.databinding.FragmentMainBinding

class MainFragment : Fragment() {
    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(
            inflater,
            container,
            false
        )





        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val buttons = listOf(
            binding.button1,
            binding.button2,
            binding.button3,
            binding.button4
        )


        //宿題ー＞順番のログを調べる

        for (button in buttons) {
            button.setOnFocusChangeListener { view, hasFocus ->
                Log.d("MainFragment", "button=${button.text}, hasFocus=$hasFocus")

                if (hasFocus) {
                    binding.headerView.text = "${button.text}"
                } else {
                    binding.headerView.text = ""
                }

            }



            button.setOnClickListener {
                println("ボタン１がクリックされました")
                Toast.makeText(
                    requireContext(),
                    "${button.text}がクリックされました",
                    Toast.LENGTH_SHORT
                )
                    .show()
            }

            button.setOnKeyListener { view, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_ENTER &&
                    event.action == KeyEvent.ACTION_DOWN
                ) {
                    Toast.makeText(
                        requireContext(),
                        "${button.text}がEnterされました",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                } else {
                    false
                }
            }
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}