package com.smartadmin.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.ChangePwdReq
import com.smartadmin.mobile.util.AuthGuard
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {
    private lateinit var session: SessionManager
    private lateinit var tvOverview: TextView
    private lateinit var tvUsers: TextView
    private lateinit var tvClasses: TextView
    private lateinit var etOldPwd: EditText
    private lateinit var etNewPwd: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        session = SessionManager(this)

        tvOverview = findViewById(R.id.tvAdminOverview)
        tvUsers = findViewById(R.id.tvAdminUsers)
        tvClasses = findViewById(R.id.tvAdminClasses)
        etOldPwd = findViewById(R.id.etAdminOldPwd)
        etNewPwd = findViewById(R.id.etAdminNewPwd)

        findViewById<Button>(R.id.btnAdminRefresh).setOnClickListener { loadData() }
        findViewById<Button>(R.id.btnAdminChangePwd).setOnClickListener { changePwd() }
        findViewById<Button>(R.id.btnAdminLogout).setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val overview = api.getAdminOverview().data
                val usersResp = api.getUsers()
                if (AuthGuard.handleIfTokenInvalid(this@AdminActivity, session, usersResp.message)) return@launch
                val classesResp = api.getClasses()
                if (AuthGuard.handleIfTokenInvalid(this@AdminActivity, session, classesResp.message)) return@launch
                val users = usersResp.data ?: emptyList()
                val classes = classesResp.data ?: emptyList()

                if (overview != null) {
                    tvOverview.text = "总用户:${overview.totalUsers} 教师:${overview.teacherCount} 学生:${overview.studentCount}\n" +
                            "班级:${overview.classCount} 作业:${overview.assignmentCount} 提交:${overview.submissionCount}"
                }
                tvUsers.text = users.joinToString("\n") {
                    "#${it.id} ${it.realName}(${it.username}) 角色:${it.role}"
                }.ifBlank { "暂无用户" }
                tvClasses.text = classes.joinToString("\n") {
                    "#${it.id} ${it.name} 教师ID:${it.teacherId}"
                }.ifBlank { "暂无班级" }
            } catch (e: Exception) {
                Toast.makeText(this@AdminActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@AdminActivity, "密码修改成功", Toast.LENGTH_SHORT).show()
                } else {
                    if (AuthGuard.handleIfTokenInvalid(this@AdminActivity, session, resp.message)) return@launch
                    Toast.makeText(this@AdminActivity, resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminActivity, "修改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
