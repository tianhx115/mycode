package com.smartadmin.mobile.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.button.MaterialButton
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.AssignmentItem
import com.smartadmin.mobile.model.SubmissionItem
import com.smartadmin.mobile.model.TeacherDashboard
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class TeacherStatsFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var spAssignment: AutoCompleteTextView
    private lateinit var chartCompletion: BarChart
    private lateinit var chartAvgScore: LineChart
    private lateinit var tvSummary: TextView
    private lateinit var tvCompletionRate: TextView
    private lateinit var tvAvgScore: TextView
    private lateinit var pbLoading: ProgressBar
    private lateinit var btnRefresh: MaterialButton

    private var allAssignments: List<AssignmentItem> = emptyList()
    private var allSubmissions: List<SubmissionItem> = emptyList()
    private var selectedAssignmentId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        setupCharts()
        btnRefresh.setOnClickListener { loadStats() }
        loadStats()
    }

    private fun bindViews(view: View) {
        spAssignment = view.findViewById(R.id.spAssignment)
        chartCompletion = view.findViewById(R.id.chartCompletion)
        chartAvgScore = view.findViewById(R.id.chartAvgScore)
        tvSummary = view.findViewById(R.id.tvStatsSummary)
        tvCompletionRate = view.findViewById(R.id.tvCompletionRate)
        tvAvgScore = view.findViewById(R.id.tvAvgScore)
        pbLoading = view.findViewById(R.id.pbStatsLoading)
        btnRefresh = view.findViewById(R.id.btnStatsRefresh)

        spAssignment.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                selectedAssignmentId = null
                updateCharts()
            } else if (position - 1 < allAssignments.size) {
                selectedAssignmentId = allAssignments[position - 1].id
                updateCharts()
            }
        }
    }

    private fun setupCharts() {
        chartCompletion.description.isEnabled = false
        chartCompletion.axisRight.isEnabled = false
        chartCompletion.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chartCompletion.xAxis.granularity = 1f

        chartAvgScore.description.isEnabled = false
        chartAvgScore.axisRight.isEnabled = false
        chartAvgScore.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chartAvgScore.xAxis.granularity = 1f
    }

    private fun loadStats() {
        pbLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getTeacherDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    allAssignments = resp.data.assignments
                    allSubmissions = resp.data.submissions
                    setupAssignmentSpinner()
                    updateCharts()
                } else {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = View.GONE
            }
        }
    }

    private fun setupAssignmentSpinner() {
        val items = listOf("全部作业") + allAssignments.map { it.title }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, items)
        spAssignment.setAdapter(adapter)
        spAssignment.setText("全部作业", false)
    }

    private fun updateCharts() {
        val filteredSubmissions = if (selectedAssignmentId == null) {
            allSubmissions
        } else {
            allSubmissions.filter { it.assignmentId == selectedAssignmentId }
        }

        val filteredAssignments = if (selectedAssignmentId == null) {
            allAssignments
        } else {
            allAssignments.filter { it.id == selectedAssignmentId }
        }

        val selectedAssignment = if (selectedAssignmentId == null) null else allAssignments.find { it.id == selectedAssignmentId }

        val totalStudents = (selectedAssignment?.classId ?: 0) * 10
        val submittedCount = filteredSubmissions.size
        val completionRate = if (totalStudents > 0) (submittedCount.toFloat() / totalStudents * 100).coerceAtMost(100f).toInt() else 0

        val gradedScores = filteredSubmissions.mapNotNull { it.score }
        val avgScore = if (gradedScores.isEmpty()) 0.0 else gradedScores.average()

        tvCompletionRate.text = "${completionRate}%"
        tvAvgScore.text = "${"%.1f".format(avgScore)}分"

        renderCompletionChart(filteredSubmissions, filteredAssignments)
        renderAvgScoreChart(filteredSubmissions, filteredAssignments)
        tvSummary.text = buildSummary(filteredSubmissions, filteredAssignments, completionRate, avgScore)
    }

    private fun renderCompletionChart(submissions: List<SubmissionItem>, assignments: List<AssignmentItem>) {
        if (assignments.isEmpty()) {
            chartCompletion.clear()
            return
        }

        val entries = mutableListOf<BarEntry>()
        assignments.forEachIndexed { index, assignment ->
            val count = submissions.count { it.assignmentId == assignment.id }
            entries.add(BarEntry(index.toFloat(), count.toFloat()))
        }

        val dataSet = BarDataSet(entries, "提交数").apply {
            color = 0xFF1E88E5.toInt()
            valueTextSize = 10f
        }

        chartCompletion.data = BarData(dataSet)
        chartCompletion.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val i = value.toInt()
                if (i < 0 || i >= assignments.size) return ""
                return assignments[i].title.take(6)
            }
        }
        chartCompletion.invalidate()
    }

    private fun renderAvgScoreChart(submissions: List<SubmissionItem>, assignments: List<AssignmentItem>) {
        if (assignments.isEmpty()) {
            chartAvgScore.clear()
            return
        }

        val entries = mutableListOf<Entry>()
        assignments.forEachIndexed { index, assignment ->
            val scores = submissions.filter { it.assignmentId == assignment.id }.mapNotNull { it.score }
            val avg = if (scores.isEmpty()) 0f else scores.average().toFloat()
            entries.add(Entry(index.toFloat(), avg))
        }

        val dataSet = LineDataSet(entries, "平均分").apply {
            color = 0xFFE53935.toInt()
            setCircleColor(0xFFE53935.toInt())
            lineWidth = 2f
            circleRadius = 4f
            valueTextSize = 10f
        }

        chartAvgScore.data = LineData(dataSet)
        chartAvgScore.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val i = value.toInt()
                if (i < 0 || i >= assignments.size) return ""
                return assignments[i].title.take(6)
            }
        }
        chartAvgScore.invalidate()
    }

    private fun buildSummary(submissions: List<SubmissionItem>, assignments: List<AssignmentItem>, completionRate: Int, avgScore: Double): String {
        val totalAssignments = assignments.size
        val totalSubmissions = submissions.size
        val gradedCount = submissions.count { it.score != null }
        val ungradedCount = totalSubmissions - gradedCount

        return """
            作业总数：$totalAssignments
            提交总数：$totalSubmissions
            已批改：$gradedCount
            待批改：$ungradedCount
            整体完成率：${completionRate}%
            整体平均分：${"%.1f".format(avgScore)}
        """.trimIndent()
    }
}