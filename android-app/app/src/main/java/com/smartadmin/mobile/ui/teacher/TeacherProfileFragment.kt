package com.smartadmin.mobile.ui.teacher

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

class TeacherProfileFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var tvName: TextView
    private lateinit var tvRole: TextView
    private lateinit var tvClassCount: TextView
    private lateinit var tvSubmissionCount: TextView
    private lateinit var tvInfo: TextView
    private lateinit var tvClasses: TextView
    private lateinit var etOldPwd: TextInputEditText
    private lateinit var etNewPwd: TextInputEditText
    private lateinit var btnChangePwd: MaterialButton
    private lateinit var btnLogout: MaterialButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_profile, container, false)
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
        tvName = view.findViewById(R.id.tvTeacherName)
        tvRole = view.findViewById(R.id.tvTeacherRole)
        tvClassCount = view.findViewById(R.id.tvTeacherClassCount)
        tvSubmissionCount = view.findViewById(R.id.tvTeacherSubmissionCount)
        tvInfo = view.findViewById(R.id.tvTeacherInfo)
        tvClasses = view.findViewById(R.id.tvTeacherClasses)
        etOldPwd = view.findViewById(R.id.etProfileOldPwd)
        etNewPwd = view.findViewById(R.id.etProfileNewPwd)
        btnChangePwd = view.findViewById(R.id.btnProfileChangePwd)
        btnLogout = view.findViewById(R.id.btnProfileLogout)
    }

    private fun loadUserInfo() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getTeacherDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    val profile = resp.data.profile
                    val classes = resp.data.classes
                    val classNames = classes.joinToString("、") { it.name }
                    val ungradedCount = resp.data.submissions.count { it.score == null }

                    tvName.text = profile.realName
                    tvRole.text = "教师"
                    tvClassCount.text = classes.size.toString()
                    tvSubmissionCount.text = ungradedCount.toString()
                    tvInfo.text = profile.username
                    tvClasses.text = if (classNames.isBlank()) "暂无" else classNames
                }
            } catch (e: Exception) {
                tvName.text = "教师"
                tvRole.text = "教师"
                tvClassCount.text = "0"
                tvSubmissionCount.text = "0"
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