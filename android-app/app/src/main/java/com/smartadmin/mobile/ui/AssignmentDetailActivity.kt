package com.smartadmin.mobile.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView
import com.smartadmin.mobile.R

class AssignmentDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignment_detail)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val tvTitle = findViewById<MaterialTextView>(R.id.tvDetailTitle)
        val tvDeadline = findViewById<MaterialTextView>(R.id.tvDetailDeadline)
        val tvStatus = findViewById<MaterialTextView>(R.id.tvDetailStatus)
        val tvScore = findViewById<MaterialTextView>(R.id.tvDetailScore)
        val tvRate = findViewById<MaterialTextView>(R.id.tvDetailRate)
        val tvContent = findViewById<MaterialTextView>(R.id.tvDetailContent)
        val cardSubmissionContent = findViewById<MaterialCardView>(R.id.cardSubmissionContent)
        val tvSubmissionContent = findViewById<MaterialTextView>(R.id.tvSubmissionContent)

        val id = intent.getLongExtra("id", -1)
        val title = intent.getStringExtra("title").orEmpty()
        val content = intent.getStringExtra("content").orEmpty()
        val deadline = intent.getStringExtra("deadline").orEmpty()
        val status = intent.getStringExtra("status").orEmpty()
        val score = intent.getStringExtra("score").orEmpty()
        val rate = intent.getStringExtra("rate").orEmpty()
        val submissionContent = intent.getStringExtra("submissionContent").orEmpty()

        tvTitle.text = title
        tvDeadline.text = deadline.ifBlank { "-" }
        tvStatus.text = status.ifBlank { "未提交" }
        tvScore.text = if (score == "-" || score.isBlank()) "待批改" else score
        tvRate.text = rate.ifBlank { "-" }
        tvContent.text = content.ifBlank { "暂无内容" }

        if (submissionContent.isNotBlank()) {
            cardSubmissionContent.visibility = View.VISIBLE
            tvSubmissionContent.text = submissionContent
        } else {
            cardSubmissionContent.visibility = View.GONE
        }

        when {
            status.contains("已提交") || status.contains("通过") -> tvStatus.setTextColor(getColor(R.color.success))
            status.contains("待批改") -> tvStatus.setTextColor(getColor(R.color.warning))
            else -> tvStatus.setTextColor(getColor(R.color.text_secondary))
        }

        val rateValue = rate.replace("%", "").toIntOrNull() ?: 0
        when {
            rateValue < 30 -> tvRate.setTextColor(getColor(R.color.success))
            rateValue < 60 -> tvRate.setTextColor(getColor(R.color.warning))
            else -> tvRate.setTextColor(getColor(R.color.error))
        }
    }
}