package com.example.programcards

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class ProgramAdapter(
    private val onClick: (Program) -> Unit
) : ListAdapter<Program, ProgramAdapter.VH>(DIFF) {

    class VH(val card: ProgramCardView) : RecyclerView.ViewHolder(card)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val density = parent.resources.displayMetrics.density
        val card = ProgramCardView(parent.context)
        val margin = (8 * density).toInt()
        card.layoutParams = RecyclerView.LayoutParams(
            (220 * density).toInt(),
            (120 * density).toInt()
        ).apply { setMargins(margin, margin, margin, margin) }
        return VH(card)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val program = getItem(position)
        holder.card.bind(program)
        holder.card.setOnClickListener { onClick(program) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Program>() {
            override fun areItemsTheSame(oldItem: Program, newItem: Program) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Program, newItem: Program) = oldItem == newItem
        }
    }
}
