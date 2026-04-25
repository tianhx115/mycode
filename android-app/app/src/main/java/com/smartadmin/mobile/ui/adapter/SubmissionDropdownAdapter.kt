package com.smartadmin.mobile.ui.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.model.SubmissionItem

class SubmissionDropdownAdapter(
    private val context: Context,
    private val submissions: List<SubmissionItem>
) : BaseAdapter(), Filterable {

    private var filteredSubmissions: List<SubmissionItem> = submissions

    override fun getCount(): Int = filteredSubmissions.size

    override fun getItem(position: Int): SubmissionItem = filteredSubmissions[position]

    override fun getItemId(position: Int): Long = filteredSubmissions[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent, false)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent, true)
    }

    private fun createItemView(position: Int, convertView: View?, parent: ViewGroup, isDropdown: Boolean): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            if (isDropdown) R.layout.item_submission_dropdown else R.layout.item_submission_selected,
            parent,
            false
        )
        val item = filteredSubmissions[position]

        if (isDropdown) {
            val tvTitle = view.findViewById<TextView>(R.id.tvDropdownTitle)
            val tvMeta = view.findViewById<TextView>(R.id.tvDropdownMeta)
            val tvStatus = view.findViewById<TextView>(R.id.tvDropdownStatus)

            tvTitle.text = item.assignmentTitle ?: "作业 #${item.assignmentId}"
            tvMeta.text = "学生：${item.studentName ?: item.studentId} | ${item.submittedAt}"

            val isGraded = item.score != null
            tvStatus.text = if (isGraded) "已批改" else "未批改"
            val bgColor = if (isGraded) context.getColor(R.color.success) else context.getColor(R.color.error)
            (tvStatus.background as? GradientDrawable)?.setColor(bgColor)
        } else {
            val tvSelected = view.findViewById<TextView>(R.id.tvSelectedText)
            val tvStatusBadge = view.findViewById<TextView>(R.id.tvStatusBadge)

            val title = item.assignmentTitle ?: "作业 #${item.assignmentId}"
            val student = item.studentName ?: "学生 #${item.studentId}"
            val isGraded = item.score != null
            tvSelected.text = "$title - $student"
            tvStatusBadge.text = if (isGraded) "✓ 已批改" else "✗ 未批改"
            tvStatusBadge.setTextColor(if (isGraded) context.getColor(R.color.success) else context.getColor(R.color.error))
        }

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()
                results.values = submissions
                results.count = submissions.size
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                notifyDataSetChanged()
            }
        }
    }

    fun getDisplayText(position: Int): String {
        if (position < 0 || position >= filteredSubmissions.size) return ""
        val item = filteredSubmissions[position]
        return "${item.assignmentTitle ?: "作业 #${item.assignmentId}"} - ${item.studentName ?: "学生 #${item.studentId}"}"
    }
}