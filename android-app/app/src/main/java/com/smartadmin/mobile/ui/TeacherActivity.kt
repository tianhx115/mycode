package com.smartadmin.mobile.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.ChangePwdReq
import com.smartadmin.mobile.model.GradeReq
import com.smartadmin.mobile.model.PublishReq
import com.smartadmin.mobile.ui.adapter.SubmissionAdapter
import com.smartadmin.mobile.util.AuthGuard
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch
import android.content.Intent

class TeacherActivity : AppCompatActivity() {
    private lateinit var session: SessionManager
    private lateinit var tvTeacherInfo: TextView
    private lateinit var rvTeacherSubmissions: RecyclerView
    private lateinit var tvTeacherEmpty: TextView
    private lateinit var pbTeacherLoading: ProgressBar
    private lateinit var etTitle: EditText
    private lateinit var etClassId: EditText
    private lateinit var etContent: EditText
    private lateinit var etDeadline: EditText
    private lateinit var btnPublish: Button
    private lateinit var etSubmissionId: EditText
    private lateinit var etScore: EditText
    private lateinit var etFeedback: EditText
    private lateinit var btnGrade: Button
    private lateinit var btnRefresh: Button
    private lateinit var tvTeacherReport: TextView
    private lateinit var etOldPwd: EditText
    private lateinit var etNewPwd: EditText
    private lateinit var chartCompletion: BarChart
    private lateinit var chartAvgScore: LineChart
    private val submissionAdapter = SubmissionAdapter { item ->
        val intent = Intent(this, SubmissionDetailActivity::class.java).apply {
            putExtra("id", item.id)
            putExtra("assignmentId", item.assignmentId)
            putExtra("student", item.studentName ?: item.studentId.toString())
            putExtra("submitTime", item.submittedAt)
            putExtra("score", item.score?.toString() ?: "-")
            putExtra("rate", "${((item.plagiarismRate ?: 0.0) * 100).toInt()}%")
            putExtra("feedback", item.feedback ?: "")
        }
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher)
        session = SessionManager(this)
        bindViews()
        btnRefresh.setOnClickListener { loadDashboard() }
        btnPublish.setOnClickListener { publishHomework() }
        btnGrade.setOnClickListener { gradeHomework() }
        findViewById<Button>(R.id.btnTeacherChangePwd).setOnClickListener { changePwd() }
        findViewById<Button>(R.id.btnTeacherLogout).setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        loadDashboard()
    }

    private fun bindViews() {
        tvTeacherInfo = findViewById(R.id.tvTeacherProfile)
        rvTeacherSubmissions = findViewById(R.id.rvTeacherSubmissions)
        tvTeacherEmpty = findViewById(R.id.tvTeacherEmpty)
        pbTeacherLoading = findViewById(R.id.pbTeacherLoading)
        etTitle = findViewById(R.id.etTeacherTitle)
        etClassId = findViewById(R.id.etTeacherClassId)
        etContent = findViewById(R.id.etTeacherContent)
        etDeadline = findViewById(R.id.etTeacherDeadline)
        btnPublish = findViewById(R.id.btnTeacherPublish)
        etSubmissionId = findViewById(R.id.etTeacherSubmissionId)
        etScore = findViewById(R.id.etTeacherScore)
        etFeedback = findViewById(R.id.etTeacherFeedback)
        btnGrade = findViewById(R.id.btnTeacherGrade)
        btnRefresh = findViewById(R.id.btnTeacherRefresh)
        tvTeacherReport = findViewById(R.id.tvTeacherReport)
        etOldPwd = findViewById(R.id.etTeacherOldPwd)
        etNewPwd = findViewById(R.id.etTeacherNewPwd)
        chartCompletion = findViewById(R.id.chartCompletion)
        chartAvgScore = findViewById(R.id.chartAvgScore)
        rvTeacherSubmissions.layoutManager = LinearLayoutManager(this)
        rvTeacherSubmissions.adapter = submissionAdapter
    }

    private fun loadDashboard() {
        pbTeacherLoading.visibility = android.view.View.VISIBLE
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getTeacherDashboard(session.getUserId())
                if (AuthGuard.handleIfTokenInvalid(this@TeacherActivity, session, resp.message)) return@launch
                val data = resp.data ?: return@launch
                tvTeacherInfo.text = "教师：${data.profile.realName}\n班级：${data.classes.joinToString { it.name }}"
                submissionAdapter.submitList(data.submissions)
                tvTeacherEmpty.visibility = if (data.submissions.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                tvTeacherReport.text = buildReport(data)
                renderCharts(data)
            } catch (e: Exception) {
                Toast.makeText(this@TeacherActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbTeacherLoading.visibility = android.view.View.GONE
            }
        }
    }

    private fun publishHomework() {
        val classId = etClassId.text.toString().toLongOrNull()
        if (classId == null) {
            Toast.makeText(this, "请输入班级ID", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val req = PublishReq(
                    title = etTitle.text.toString(),
                    content = etContent.text.toString(),
                    type = "text",
                    classId = classId,
                    deadline = etDeadline.text.toString(),
                    attachmentUrl = ""
                )
                val resp = api.publishHomework(session.getUserId(), req)
                if (resp.code == 0) {
                    Toast.makeText(this@TeacherActivity, "发布成功", Toast.LENGTH_SHORT).show()
                    loadDashboard()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@TeacherActivity, session, resp.message)) return@launch
                    Toast.makeText(this@TeacherActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TeacherActivity, "发布失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun gradeHomework() {
        val submissionId = etSubmissionId.text.toString().toLongOrNull()
        val score = etScore.text.toString().toDoubleOrNull()
        if (submissionId == null || score == null) {
            Toast.makeText(this, "请输入提交ID和分数", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.gradeHomework(GradeReq(submissionId, score, etFeedback.text.toString()))
                if (resp.code == 0) {
                    Toast.makeText(this@TeacherActivity, "批改成功", Toast.LENGTH_SHORT).show()
                    loadDashboard()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@TeacherActivity, session, resp.message)) return@launch
                    Toast.makeText(this@TeacherActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TeacherActivity, "批改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun buildReport(data: com.smartadmin.mobile.model.TeacherDashboard): String {
        val classSize = data.classes.associate { cls ->
            cls.id to data.profile.classIds.count { it == cls.id }.coerceAtLeast(1)
        }
        return data.assignments.joinToString("\n") { assignment ->
            val subs = data.submissions.filter { it.assignmentId == assignment.id }
            val scores = subs.mapNotNull { it.score }
            val avg = if (scores.isEmpty()) 0.0 else scores.average()
            val total = classSize[assignment.classId] ?: 1
            val completion = (subs.size.toDouble() / total.toDouble()) * 100
            "${assignment.title} 完成率:${completion.toInt()}% 平均分:${"%.1f".format(avg)}"
        }.ifBlank { "暂无学情数据" }
    }

    private fun changePwd() {
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.changePassword(
                    ChangePwdReq(
                        userId = session.getUserId(),
                        oldPassword = etOldPwd.text.toString(),
                        newPassword = etNewPwd.text.toString()
                    )
                )
                if (resp.code == 0) {
                    Toast.makeText(this@TeacherActivity, "密码修改成功", Toast.LENGTH_SHORT).show()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@TeacherActivity, session, resp.message)) return@launch
                    Toast.makeText(this@TeacherActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TeacherActivity, "修改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderCharts(data: com.smartadmin.mobile.model.TeacherDashboard) {
        val labels = data.assignments.map { it.title }
        val completionEntries = mutableListOf<BarEntry>()
        val scoreEntries = mutableListOf<Entry>()

        data.assignments.forEachIndexed { index, assignment ->
            val subs = data.submissions.filter { it.assignmentId == assignment.id }
            val classCount = data.classes.count { it.id == assignment.classId }.coerceAtLeast(1)
            val completionRate = (subs.size.toFloat() / classCount.toFloat()) * 100f
            val avgScore = subs.mapNotNull { it.score }.ifEmpty { listOf(0.0) }.average().toFloat()
            completionEntries.add(BarEntry(index.toFloat(), completionRate))
            scoreEntries.add(Entry(index.toFloat(), avgScore))
        }

        val completionSet = BarDataSet(completionEntries, "完成率(%)").apply {
            color = 0xFF1E88E5.toInt()
            valueTextSize = 11f
        }
        chartCompletion.data = BarData(completionSet)
        chartCompletion.description.isEnabled = false
        chartCompletion.axisRight.isEnabled = false
        chartCompletion.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chartCompletion.xAxis.granularity = 1f
        chartCompletion.xAxis.valueFormatter = labelFormatter(labels)
        chartCompletion.invalidate()

        val scoreSet = LineDataSet(scoreEntries, "平均分").apply {
            color = 0xFFE53935.toInt()
            setCircleColor(0xFFE53935.toInt())
            lineWidth = 2f
            circleRadius = 4f
            valueTextSize = 11f
        }
        chartAvgScore.data = LineData(scoreSet)
        chartAvgScore.description.isEnabled = false
        chartAvgScore.axisRight.isEnabled = false
        chartAvgScore.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chartAvgScore.xAxis.granularity = 1f
        chartAvgScore.xAxis.valueFormatter = labelFormatter(labels)
        chartAvgScore.invalidate()
    }

    private fun labelFormatter(labels: List<String>): ValueFormatter {
        return object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val i = value.toInt()
                if (i < 0 || i >= labels.size) return ""
                return labels[i].take(6)
            }
        }
    }
}
