package com.smartadmin.mobile.ui

import android.content.Intent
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
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.ChangePwdReq
import com.smartadmin.mobile.model.SubmitReq
import com.smartadmin.mobile.ui.adapter.AssignmentAdapter
import com.smartadmin.mobile.util.AuthGuard
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class StudentActivity : AppCompatActivity() {
    private lateinit var session: SessionManager
    private lateinit var tvProfile: TextView
    private lateinit var rvAssignments: RecyclerView
    private lateinit var tvNotices: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var pbLoading: ProgressBar
    private lateinit var etAssignmentId: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSubmit: Button
    private lateinit var btnRefresh: Button
    private lateinit var etOldPwd: EditText
    private lateinit var etNewPwd: EditText
    private val assignmentAdapter = AssignmentAdapter { item ->
        val intent = Intent(this, AssignmentDetailActivity::class.java).apply {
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student)
        session = SessionManager(this)
        bindViews()
        btnRefresh.setOnClickListener { loadDashboard() }
        btnSubmit.setOnClickListener { submitHomework() }
        findViewById<Button>(R.id.btnStudentChangePwd).setOnClickListener { changePwd() }
        findViewById<Button>(R.id.btnStudentLogout).setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        loadDashboard()
    }

    private fun bindViews() {
        tvProfile = findViewById(R.id.tvStudentProfile)
        rvAssignments = findViewById(R.id.rvStudentAssignments)
        tvNotices = findViewById(R.id.tvStudentNotices)
        tvEmpty = findViewById(R.id.tvStudentEmpty)
        pbLoading = findViewById(R.id.pbStudentLoading)
        etAssignmentId = findViewById(R.id.etStudentAssignmentId)
        etContent = findViewById(R.id.etStudentContent)
        btnSubmit = findViewById(R.id.btnStudentSubmit)
        btnRefresh = findViewById(R.id.btnStudentRefresh)
        etOldPwd = findViewById(R.id.etStudentOldPwd)
        etNewPwd = findViewById(R.id.etStudentNewPwd)
        rvAssignments.layoutManager = LinearLayoutManager(this)
        rvAssignments.adapter = assignmentAdapter
    }

    private fun loadDashboard() {
        pbLoading.visibility = android.view.View.VISIBLE
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getStudentDashboard(session.getUserId())
                if (AuthGuard.handleIfTokenInvalid(this@StudentActivity, session, resp.message)) return@launch
                val data = resp.data ?: return@launch
                tvProfile.text = "学生：${data.profile.realName}（${data.profile.username}）"
                assignmentAdapter.submitList(data.assignments)
                tvEmpty.visibility = if (data.assignments.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                tvNotices.text = data.notifications.joinToString("\n") {
                    "${it.createdAt} ${it.title}：${it.message}"
                }.ifBlank { "暂无通知" }
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = android.view.View.GONE
            }
        }
    }

    private fun submitHomework() {
        val assignmentId = etAssignmentId.text.toString().toLongOrNull()
        val content = etContent.text.toString()
        if (assignmentId == null) {
            Toast.makeText(this, "请输入作业ID", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.submitHomework(
                    SubmitReq(
                        studentId = session.getUserId(),
                        assignmentId = assignmentId,
                        content = content,
                        fileUrl = ""
                    )
                )
                if (resp.code == 0) {
                    Toast.makeText(this@StudentActivity, "提交成功", Toast.LENGTH_SHORT).show()
                    loadDashboard()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@StudentActivity, session, resp.message)) return@launch
                    Toast.makeText(this@StudentActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "提交失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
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
                    Toast.makeText(this@StudentActivity, "密码修改成功", Toast.LENGTH_SHORT).show()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@StudentActivity, session, resp.message)) return@launch
                    Toast.makeText(this@StudentActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "修改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
