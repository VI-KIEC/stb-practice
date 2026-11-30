package com.example.mvpmvi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mvpmvi.databinding.ItemProgramBinding

class ProgramAdapter(
    private val onClick: (Program) -> Unit
) : ListAdapter<Program, ProgramAdapter.VH>(DIFF) {

    class VH(val binding: ItemProgramBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemProgramBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val program = getItem(position)
        holder.binding.titleText.text = program.title
        holder.binding.root.setOnClickListener { onClick(program) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Program>() {
            override fun areItemsTheSame(oldItem: Program, newItem: Program) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Program, newItem: Program) = oldItem == newItem
        }
    }
}
