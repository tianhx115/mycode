package com.smartadmin.mobile.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartadmin.mobile.util.SessionManager

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val session = SessionManager(this)
        val target = if (session.getToken().isNullOrBlank()) {
            LoginActivity::class.java
        } else {
            when (session.getRole()) {
                "ADMIN" -> AdminActivity::class.java
                "TEACHER" -> TeacherContainerActivity::class.java
                else -> StudentContainerActivity::class.java
            }
        }
        startActivity(Intent(this, target))
        finish()
    }
}
