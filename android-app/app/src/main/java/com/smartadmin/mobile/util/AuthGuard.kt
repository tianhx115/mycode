package com.smartadmin.mobile.util

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import com.smartadmin.mobile.ui.LoginActivity

object AuthGuard {
    fun handleIfTokenInvalid(activity: Activity, session: SessionManager, message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val hit = message.contains("Token", true) || message.contains("未登录")
        if (!hit) return false
        session.clear()
        Toast.makeText(activity, "登录状态失效，请重新登录", Toast.LENGTH_SHORT).show()
        activity.startActivity(Intent(activity, LoginActivity::class.java))
        activity.finish()
        return true
    }
}
