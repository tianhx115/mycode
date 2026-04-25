package com.smartadmin.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.model.SubmissionItem

class SubmissionAdapter(
    private val onClick: (SubmissionItem) -> Unit
) : RecyclerView.Adapter<SubmissionAdapter.VH>() {
    private val data = mutableListOf<SubmissionItem>()

    fun submitList(items: List<SubmissionItem>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_submission, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(data[position], onClick)
    }

    override fun getItemCount(): Int = data.size

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvItemSubTitle)
        private val tvMeta: TextView = itemView.findViewById(R.id.tvItemSubMeta)
        fun bind(item: SubmissionItem, onClick: (SubmissionItem) -> Unit) {
            tvTitle.text = "提交#${item.id} 作业#${item.assignmentId} 学生:${item.studentName ?: item.studentId}"
            tvMeta.text = "查重:${((item.plagiarismRate ?: 0.0) * 100).toInt()}% 分数:${item.score ?: "-"} 时间:${item.submittedAt}"
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
