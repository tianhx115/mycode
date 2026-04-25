package com.smartadmin.mobile.api

import com.smartadmin.mobile.model.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body req: LoginReq): ApiResponse<LoginResult>

    @GET("/api/student/dashboard/{studentId}")
    suspend fun getStudentDashboard(@Path("studentId") studentId: Long): ApiResponse<StudentDashboard>

    @POST("/api/student/submit")
    suspend fun submitHomework(@Body req: SubmitReq): ApiResponse<Void>

    @GET("/api/teacher/dashboard/{teacherId}")
    suspend fun getTeacherDashboard(@Path("teacherId") teacherId: Long): ApiResponse<TeacherDashboard>

    @POST("/api/teacher/publish/{teacherId}")
    suspend fun publishHomework(
        @Path("teacherId") teacherId: Long,
        @Body req: PublishReq
    ): ApiResponse<Void>

    @POST("/api/teacher/grade")
    suspend fun gradeHomework(@Body req: GradeReq): ApiResponse<Void>

    @POST("/api/auth/change-password")
    suspend fun changePassword(@Body req: ChangePwdReq): ApiResponse<Void>

    @GET("/api/admin/overview")
    suspend fun getAdminOverview(): ApiResponse<AdminOverview>

    @GET("/api/admin/users")
    suspend fun getUsers(): ApiResponse<List<UserItem>>

    @GET("/api/admin/classes")
    suspend fun getClasses(): ApiResponse<List<ClassItem>>
}
