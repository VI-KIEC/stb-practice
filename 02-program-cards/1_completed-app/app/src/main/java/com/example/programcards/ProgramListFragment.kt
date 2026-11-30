package com.example.programcards

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.programcards.databinding.FragmentProgramListBinding

class ProgramListFragment : Fragment(R.layout.fragment_program_list) {

    private var _binding: FragmentProgramListBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProgramListBinding.bind(view)

        val adapter = ProgramAdapter { program ->
            val intent = Intent(requireContext(), DetailActivity::class.java)
                .putExtra(DetailActivity.EXTRA_ID, program.id)
            startActivity(intent)
        }
        binding.recycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recycler.adapter = adapter

        adapter.submitList(DummyData.programs) {
            _binding?.recycler?.let { recycler ->
                recycler.post {
                    recycler.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
