package com.smartadmin.mobile.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textview.MaterialTextView
import com.smartadmin.mobile.R

class SubmissionDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_submission_detail)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val tvSubmissionId = findViewById<MaterialTextView>(R.id.tvSubmissionId)
        val tvAssignmentId = findViewById<MaterialTextView>(R.id.tvAssignmentId)
        val tvStudentName = findViewById<MaterialTextView>(R.id.tvStudentName)
        val tvSubmitTime = findViewById<MaterialTextView>(R.id.tvSubmitTime)
        val tvScore = findViewById<MaterialTextView>(R.id.tvSubmissionScore)
        val tvRate = findViewById<MaterialTextView>(R.id.tvSubmissionRate)
        val tvFeedback = findViewById<MaterialTextView>(R.id.tvSubmissionFeedback)

        val id = intent.getLongExtra("id", -1)
        val assignmentId = intent.getLongExtra("assignmentId", -1)
        val student = intent.getStringExtra("student").orEmpty()
        val submitTime = intent.getStringExtra("submitTime").orEmpty()
        val score = intent.getStringExtra("score").orEmpty()
        val rate = intent.getStringExtra("rate").orEmpty()
        val feedback = intent.getStringExtra("feedback").orEmpty()

        tvSubmissionId.text = id.toString()
        tvAssignmentId.text = assignmentId.toString()
        tvStudentName.text = student.ifBlank { "-" }
        tvSubmitTime.text = submitTime.ifBlank { "-" }
        tvScore.text = if (score == "-" || score.isBlank()) "待批改" else score
        tvRate.text = rate.ifBlank { "-" }
        tvFeedback.text = feedback.ifBlank { "暂无评语" }

        val rateValue = rate.replace("%", "").toIntOrNull() ?: 0
        when {
            rateValue < 30 -> tvRate.setTextColor(getColor(R.color.success))
            rateValue < 60 -> tvRate.setTextColor(getColor(R.color.warning))
            else -> tvRate.setTextColor(getColor(R.color.error))
        }
    }
}