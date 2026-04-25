package com.smartadmin.mobile.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.ChangePwdReq
import com.smartadmin.mobile.ui.LoginActivity
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class StudentProfileFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var tvName: TextView
    private lateinit var tvInfo: TextView
    private lateinit var etOldPwd: TextInputEditText
    private lateinit var etNewPwd: TextInputEditText
    private lateinit var btnChangePwd: MaterialButton
    private lateinit var btnLogout: MaterialButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_student_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        loadUserInfo()
        btnChangePwd.setOnClickListener { changePwd() }
        btnLogout.setOnClickListener { logout() }
    }

    private fun bindViews(view: View) {
        tvName = view.findViewById(R.id.tvProfileName)
        tvInfo = view.findViewById(R.id.tvProfileInfo)
        etOldPwd = view.findViewById(R.id.etProfileOldPwd)
        etNewPwd = view.findViewById(R.id.etProfileNewPwd)
        btnChangePwd = view.findViewById(R.id.btnProfileChangePwd)
        btnLogout = view.findViewById(R.id.btnProfileLogout)
    }

    private fun loadUserInfo() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getStudentDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    val profile = resp.data.profile
                    tvName.text = profile.realName
                    tvInfo.text = "账号：${profile.username}"
                }
            } catch (e: Exception) {
                tvName.text = "学生"
                tvInfo.text = "账号信息"
            }
        }
    }

    private fun changePwd() {
        val oldPwd = etOldPwd.text.toString()
        val newPwd = etNewPwd.text.toString()
        if (oldPwd.isBlank() || newPwd.isBlank()) {
            Toast.makeText(requireContext(), "请填写完整", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.changePassword(
                    ChangePwdReq(
                        userId = session.getUserId(),
                        oldPassword = oldPwd,
                        newPassword = newPwd
                    )
                )
                if (resp.code == 0) {
                    Toast.makeText(requireContext(), "密码修改成功", Toast.LENGTH_SHORT).show()
                    etOldPwd.text?.clear()
                    etNewPwd.text?.clear()
                } else {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "修改失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun logout() {
        session.clear()
        startActivity(Intent(requireContext(), LoginActivity::class.java))
        requireActivity().finish()
    }
}