package com.smartadmin.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.LoginReq
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        session = SessionManager(this)

        val accountEt = findViewById<EditText>(R.id.etAccount)
        val pwdEt = findViewById<EditText>(R.id.etPassword)
        val roleSpinner = findViewById<Spinner>(R.id.spRole)
        val loginBtn = findViewById<Button>(R.id.btnLogin)

        val roleItems = listOf("管理员", "教师", "学生")
        roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roleItems)

        accountEt.setText("student001")
        pwdEt.setText("123456")
        roleSpinner.setSelection(2)

        loginBtn.setOnClickListener {
            val account = accountEt.text.toString().trim()
            val pwd = pwdEt.text.toString().trim()
            val role = when (roleSpinner.selectedItemPosition) {
                0 -> "ADMIN"
                1 -> "TEACHER"
                else -> "STUDENT"
            }
            doLogin(account, pwd, role)
        }
    }

    private fun doLogin(account: String, pwd: String, role: String) {
        lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.login(LoginReq(account, pwd, role))
                if (resp.code != 0 || resp.data == null) {
                    Toast.makeText(this@LoginActivity, resp.message, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val user = resp.data.user
                session.saveSession(resp.data.token, user.id, user.role, user.realName)
                when (role) {
                    "ADMIN" -> startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                    "TEACHER" -> startActivity(Intent(this@LoginActivity, TeacherContainerActivity::class.java))
                    else -> startActivity(Intent(this@LoginActivity, StudentContainerActivity::class.java))
                }
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "登录失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
