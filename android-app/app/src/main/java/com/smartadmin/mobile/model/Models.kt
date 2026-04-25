package com.smartadmin.mobile.model

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)

data class LoginReq(
    val username: String,
    val password: String,
    val role: String
)

data class LoginResult(
    val token: String,
    val user: UserProfile
)

data class UserProfile(
    val id: Long,
    val username: String,
    val realName: String,
    val role: String,
    val classIds: List<Long> = emptyList()
)

data class StudentDashboard(
    val profile: UserProfile,
    val assignments: List<AssignmentItem>,
    val notifications: List<NoticeItem>
)

data class TeacherDashboard(
    val profile: UserProfile,
    val classes: List<ClassItem>,
    val assignments: List<AssignmentItem>,
    val submissions: List<SubmissionItem>
)

data class AssignmentItem(
    val id: Long,
    val title: String,
    val content: String,
    val type: String,
    val classId: Long,
    val teacherId: Long,
    val deadline: String,
    val attachmentUrl: String?,
    val createdAt: String?,
    val submitStatus: String?,
    val score: Double?,
    val plagiarismRate: Double?
)

data class NoticeItem(
    val id: Long,
    val studentId: Long,
    val title: String,
    val message: String,
    val createdAt: String
)

data class ClassItem(
    val id: Long,
    val name: String,
    val teacherId: Long
)

data class SubmissionItem(
    val id: Long,
    val assignmentId: Long,
    val studentId: Long,
    val submittedAt: String,
    val score: Double?,
    val feedback: String?,
    val plagiarismRate: Double?,
    val assignmentTitle: String?,
    val studentName: String?,
    val content: String? = null,
    val similarItems: List<String>? = null
)

data class SubmitReq(
    val studentId: Long,
    val assignmentId: Long,
    val content: String,
    val fileUrl: String
)

data class PublishReq(
    val title: String,
    val content: String,
    val type: String,
    val classId: Long,
    val deadline: String,
    val attachmentUrl: String
)

data class GradeReq(
    val submissionId: Long,
    val score: Double,
    val feedback: String
)

data class ChangePwdReq(
    val userId: Long,
    val oldPassword: String,
    val newPassword: String
)

data class AdminOverview(
    val totalUsers: Int,
    val teacherCount: Int,
    val studentCount: Int,
    val classCount: Int,
    val assignmentCount: Int,
    val submissionCount: Int
)

data class UserItem(
    val id: Long,
    val username: String,
    val realName: String,
    val role: String,
    val classIds: List<Long>?
)
