package com.smartadmin.mobile.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.SubmitReq
import com.smartadmin.mobile.ui.AssignmentDetailActivity
import com.smartadmin.mobile.ui.LoginActivity
import com.smartadmin.mobile.ui.adapter.AssignmentAdapter
import com.smartadmin.mobile.util.AuthGuard
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class StudentHomeFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var rvAssignments: RecyclerView
    private lateinit var tvNotices: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var pbLoading: ProgressBar
    private lateinit var btnRefresh: com.google.android.material.button.MaterialButton
    private val assignmentAdapter = AssignmentAdapter { item ->
        val intent = Intent(requireContext(), AssignmentDetailActivity::class.java).apply {
            putExtra("id", item.id)
            putExtra("title", item.title)
            putExtra("content", item.content)
            putExtra("deadline", item.deadline)
            putExtra("status", item.submitStatus ?: "未提交")
            putExtra("score", item.score?.toString() ?: "-")
            putExtra("rate", "${((item.plagiarismRate ?: 0.0) * 100).toInt()}%")
        }
        startActivity(intent)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_student_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        btnRefresh.setOnClickListener { loadDashboard() }
        rvAssignments.layoutManager = LinearLayoutManager(requireContext())
        rvAssignments.adapter = assignmentAdapter
        loadDashboard()
    }

    private fun bindViews(view: View) {
        rvAssignments = view.findViewById(R.id.rvHomeAssignments)
        tvNotices = view.findViewById(R.id.tvHomeNotices)
        tvEmpty = view.findViewById(R.id.tvHomeEmpty)
        pbLoading = view.findViewById(R.id.pbHomeLoading)
        btnRefresh = view.findViewById(R.id.btnHomeRefresh)
    }

    private fun loadDashboard() {
        pbLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getStudentDashboard(session.getUserId())
                if (resp.code == 401 || resp.message.contains("token", ignoreCase = true)) {
                    session.clear()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                    return@launch
                }
                if (resp.code != 0) {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val data = resp.data ?: return@launch
                assignmentAdapter.submitList(data.assignments)
                tvEmpty.visibility = if (data.assignments.isEmpty()) View.VISIBLE else View.GONE
                tvNotices.text = data.notifications.joinToString("\n") {
                    "${it.createdAt} ${it.title}：${it.message}"
                }.ifBlank { "暂无通知" }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = View.GONE
            }
        }
    }
}