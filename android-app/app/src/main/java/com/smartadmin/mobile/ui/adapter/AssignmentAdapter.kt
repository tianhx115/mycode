package com.smartadmin.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.model.AssignmentItem

class AssignmentAdapter(
    private val onClick: (AssignmentItem) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.VH>() {
    private val data = mutableListOf<AssignmentItem>()

    fun submitList(items: List<AssignmentItem>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assignment, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(data[position], onClick)
    }

    override fun getItemCount(): Int = data.size

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvItemAssignTitle)
        private val tvMeta: TextView = itemView.findViewById(R.id.tvItemAssignMeta)
        fun bind(item: AssignmentItem, onClick: (AssignmentItem) -> Unit) {
            tvTitle.text = "#${item.id} ${item.title}"
            tvMeta.text = "截止:${item.deadline}  状态:${item.submitStatus ?: "未提交"}  分数:${item.score ?: "-"}"
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
