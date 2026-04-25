package com.smartadmin.mobile.ui.teacher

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
import com.smartadmin.mobile.model.ClassItem
import com.smartadmin.mobile.model.PublishReq
import com.smartadmin.mobile.util.SessionManager
import kotlinx.coroutines.launch

class TeacherPublishFragment : Fragment() {
    private lateinit var session: SessionManager
    private lateinit var etTitle: TextInputEditText
    private lateinit var actvClass: AutoCompleteTextView
    private lateinit var etContent: TextInputEditText
    private lateinit var etDeadline: TextInputEditText
    private lateinit var btnPublish: MaterialButton
    private lateinit var pbLoading: ProgressBar
    private var classList: List<ClassItem> = emptyList()
    private var selectedClassId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_publish, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        bindViews(view)
        btnPublish.setOnClickListener { publishHomework() }
        loadClasses()
    }

    private fun bindViews(view: View) {
        etTitle = view.findViewById(R.id.etPublishTitle)
        actvClass = view.findViewById(R.id.actvPublishClass)
        etContent = view.findViewById(R.id.etPublishContent)
        etDeadline = view.findViewById(R.id.etPublishDeadline)
        btnPublish = view.findViewById(R.id.btnPublishHomework)
        pbLoading = view.findViewById(R.id.pbPublishLoading)

        actvClass.setOnItemClickListener { _, _, position, _ ->
            if (position < classList.size) {
                selectedClassId = classList[position].id
            }
        }
    }

    private fun loadClasses() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val resp = api.getTeacherDashboard(session.getUserId())
                if (resp.code == 0 && resp.data != null) {
                    classList = resp.data.classes
                    setupClassDropdown()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "加载班级失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupClassDropdown() {
        val classNames = classList.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, classNames)
        actvClass.setAdapter(adapter)
    }

    private fun publishHomework() {
        val title = etTitle.text.toString()
        val content = etContent.text.toString()
        val deadline = etDeadline.text.toString()

        if (title.isBlank()) {
            Toast.makeText(requireContext(), "请输入作业标题", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedClassId == null) {
            Toast.makeText(requireContext(), "请选择班级", Toast.LENGTH_SHORT).show()
            return
        }
        if (content.isBlank()) {
            Toast.makeText(requireContext(), "请输入作业内容", Toast.LENGTH_SHORT).show()
            return
        }

        pbLoading.visibility = View.VISIBLE
        btnPublish.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = ApiClient.create(session)
                val req = PublishReq(
                    title = title,
                    content = content,
                    type = "text",
                    classId = selectedClassId!!,
                    deadline = deadline.ifBlank { "2026-12-31 23:59:59" },
                    attachmentUrl = ""
                )
                val resp = api.publishHomework(session.getUserId(), req)
                if (resp.code == 0) {
                    Toast.makeText(requireContext(), "发布成功", Toast.LENGTH_LONG).show()
                    etTitle.text?.clear()
                    actvClass.text?.clear()
                    etContent.text?.clear()
                    etDeadline.text?.clear()
                    selectedClassId = null
                } else {
                    Toast.makeText(requireContext(), resp.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "发布失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbLoading.visibility = View.GONE
                btnPublish.isEnabled = true
            }
        }
    }
}