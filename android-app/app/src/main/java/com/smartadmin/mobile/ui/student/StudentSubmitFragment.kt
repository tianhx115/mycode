package com.smartadmin.mobile.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartadmin.mobile.R
import com.smartadmin.mobile.api.ApiClient
import com.smartadmin.mobile.model.AssignmentItem
import com.smartadmin.mobile.model.SubmitReq
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class StudentSubmitFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var spAssignment: AutoCompleteTextView
    private lateinit var etContent: TextInputEditText
    private lateinit var btnSubmit: MaterialButton
    private lateinit var pbLoading: ProgressBar
    private var assignmentList: List<AssignmentItem> = emptyList()
    private var selectedAssignmentId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_student_submit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        btnSubmit.setOnClickListener { submitHomework() }
        loadAssignments()
    }

    private fun bindViews(view: View) {
        spAssignment = view.findViewById(R.id.spAssignment)
        etContent = view.findViewById(R.id.etSubmitContent)
        btnSubmit = view.findViewById(R.id.btnSubmitHomework)
        pbLoading = view.findViewById(R.id.pbSubmitLoading)

        spAssignment.setOnItemClickListener { _, _, position, _ ->
            if (position < assignmentList.size) {
                selectedAssignmentId = assignmentList[position].id
            }
        }
    }

    private fun loadAssignments() {
        pbLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getStudentDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    assignmentList = resp.data.assignments
                    val items = assignmentList.map { "${it.title} (ID: ${it.id})" }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, items)
                    spAssignment.setAdapter(adapter)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "加载作业列表失败", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = View.GONE
            }
        }
    }

    private fun submitHomework() {
        val assignmentId = selectedAssignmentId
        val content = etContent.text.toString()
        if (assignmentId == null) {
            Toast.makeText(requireContext(), "请选择作业", Toast.LENGTH_SHORT).show()
            return
        }
        if (content.isBlank()) {
            Toast.makeText(requireContext(), "请输入作业内容", Toast.LENGTH_SHORT).show()
            return
        }
        pbLoading.visibility = View.VISIBLE
        btnSubmit.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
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
                    Toast.makeText(requireContext(), "提交成功！已自动进行查重检测", Toast.LENGTH_LONG).show()
                    spAssignment.text?.clear()
                    etContent.text?.clear()
                    selectedAssignmentId = null
                } else {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "提交失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = View.GONE
                btnSubmit.isEnabled = true
            }
        }
    }
}