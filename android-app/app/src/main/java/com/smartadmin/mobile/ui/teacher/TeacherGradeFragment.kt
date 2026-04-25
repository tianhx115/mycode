package com.smartadmin.mobile.ui.teacher

import android.content.Intent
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
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.AssignmentItem
import com.smartadmin.mobile.model.GradeReq
import com.smartadmin.mobile.model.SubmissionItem
import com.smartadmin.mobile.ui.AssignmentDetailActivity
import com.smartadmin.mobile.ui.adapter.SubmissionDropdownAdapter
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class TeacherGradeFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var spSubmission: AutoCompleteTextView
    private lateinit var tvEmpty: TextView
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvPlagiarismDetail: TextView
    private lateinit var cardPlagiarismResult: MaterialCardView
    private lateinit var tvPlagiarismRate: TextView
    private lateinit var tvSimilarItems: TextView
    private lateinit var etSubmissionId: TextInputEditText
    private lateinit var etScore: TextInputEditText
    private lateinit var etFeedback: TextInputEditText
    private lateinit var btnSubmitGrade: MaterialButton
    private lateinit var btnRefresh: MaterialButton
    private lateinit var btnViewAssignmentDetail: MaterialButton
    private var currentSubmissionItem: SubmissionItem? = null
    private var assignmentList: List<AssignmentItem> = emptyList()
    private var submissionList: List<SubmissionItem> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_grade, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        btnRefresh.setOnClickListener { loadSubmissions() }
        btnSubmitGrade.setOnClickListener { submitGrade() }
        loadSubmissions()
    }

    private fun bindViews(view: View) {
        spSubmission = view.findViewById(R.id.spSubmission)
        tvEmpty = view.findViewById(R.id.tvGradeEmpty)
        pbLoading = view.findViewById(R.id.pbGradeLoading)
        tvPlagiarismDetail = view.findViewById(R.id.tvPlagiarismDetail)
        cardPlagiarismResult = view.findViewById(R.id.cardPlagiarismResult)
        tvPlagiarismRate = view.findViewById(R.id.tvPlagiarismRate)
        tvSimilarItems = view.findViewById(R.id.tvSimilarItems)
        etSubmissionId = view.findViewById(R.id.etGradeSubmissionId)
        etScore = view.findViewById(R.id.etGradeScore)
        etFeedback = view.findViewById(R.id.etGradeFeedback)
        btnSubmitGrade = view.findViewById(R.id.btnGradeSubmit)
        btnRefresh = view.findViewById(R.id.btnGradeRefresh)
        btnViewAssignmentDetail = view.findViewById(R.id.btnViewAssignmentDetail)
        btnViewAssignmentDetail.setOnClickListener { viewAssignmentDetail() }
    }

    private fun loadSubmissions() {
        pbLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getTeacherDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    assignmentList = resp.data.assignments
                    submissionList = resp.data.submissions
                    tvEmpty.visibility = if (submissionList.isEmpty()) View.VISIBLE else View.GONE
                    setupDropdown()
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

    private fun setupDropdown() {
        if (submissionList.isEmpty()) {
            spSubmission.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            return
        }
        spSubmission.visibility = View.VISIBLE
        val adapter = SubmissionDropdownAdapter(requireContext(), submissionList)
        spSubmission.setAdapter(adapter)

        spSubmission.setOnItemClickListener { _, _, position, _ ->
            if (position < submissionList.size) {
                showPlagiarismDetail(submissionList[position])
                spSubmission.setText(adapter.getDisplayText(position), false)
            }
        }
    }

    private fun showPlagiarismDetail(item: SubmissionItem) {
        currentSubmissionItem = item
        val rate = ((item.plagiarismRate ?: 0.0) * 100).toInt()
        tvPlagiarismDetail.text = "提交ID: ${item.id} | 学生: ${item.studentName ?: item.studentId}"
        tvPlagiarismRate.text = "${rate}%"
        tvPlagiarismRate.setTextColor(
            when {
                rate < 30 -> 0xFF388E3C.toInt()
                rate < 60 -> 0xFFF57C00.toInt()
                else -> 0xFFD32F2F.toInt()
            }
        )
        tvSimilarItems.text = item.similarItems?.joinToString("\n") ?: "无相似片段"
        cardPlagiarismResult.visibility = View.VISIBLE
        etSubmissionId.setText(item.id.toString())
    }

    private fun viewAssignmentDetail() {
        val item = currentSubmissionItem
        if (item == null) {
            Toast.makeText(requireContext(), "请先选择一条提交记录", Toast.LENGTH_SHORT).show()
            return
        }
        val assignment = assignmentList.find { it.id == item.assignmentId }
        val intent = Intent(requireContext(), AssignmentDetailActivity::class.java).apply {
            putExtra("id", item.assignmentId)
            putExtra("title", item.assignmentTitle ?: "作业")
            putExtra("content", assignment?.content ?: "暂无内容")
            putExtra("deadline", assignment?.deadline ?: "")
            putExtra("status", "已提交")
            putExtra("score", item.score?.toString() ?: "-")
            putExtra("rate", "${((item.plagiarismRate ?: 0.0) * 100).toInt()}%")
            putExtra("submissionContent", item.content ?: "")
        }
        startActivity(intent)
    }

    private fun submitGrade() {
        val submissionId = etSubmissionId.text.toString().toLongOrNull()
        val score = etScore.text.toString().toDoubleOrNull()
        if (submissionId == null || score == null) {
            Toast.makeText(requireContext(), "请输入提交ID和分数", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.gradeHomework(GradeReq(submissionId, score, etFeedback.text.toString()))
                if (resp.code == 0) {
                    Toast.makeText(requireContext(), "批改成功", Toast.LENGTH_SHORT).show()
                    etSubmissionId.text?.clear()
                    etScore.text?.clear()
                    etFeedback.text?.clear()
                    currentSubmissionItem = null
                    spSubmission.text?.clear()
                    cardPlagiarismResult.visibility = View.GONE
                    loadSubmissions()
                } else {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "批改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}