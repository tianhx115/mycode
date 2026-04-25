package com.smartadmin.mobile.util

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val sp = context.getSharedPreferences("smart_admin_mobile", Context.MODE_PRIVATE)

    fun saveSession(token: String, userId: Long, role: String, realName: String) {
        sp.edit {
            putString("token", token)
            putLong("userId", userId)
            putString("role", role)
            putString("realName", realName)
        }
    }

    fun clear() {
        sp.edit { clear() }
    }

    fun getToken(): String? = sp.getString("token", null)
    fun getUserId(): Long = sp.getLong("userId", -1L)
    fun getRole(): String? = sp.getString("role", null)
    fun getRealName(): String = sp.getString("realName", "用户") ?: "用户"
}
