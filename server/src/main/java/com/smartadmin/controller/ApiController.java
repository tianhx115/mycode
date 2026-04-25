package com.smartadmin.controller;

import com.smartadmin.common.ApiResponse;
import com.smartadmin.entity.AssignmentEntity;
import com.smartadmin.entity.ClassEntity;
import com.smartadmin.model.Role;
import com.smartadmin.service.SystemService;
import javax.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {
    private final SystemService systemService;

    public ApiController(SystemService systemService) {
        this.systemService = systemService;
    }

    @PostMapping("/auth/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginReq req) {
        Role role = Role.valueOf(req.role.toUpperCase());
        return ApiResponse.ok(systemService.login(req.username, req.password, role));
    }

    @PostMapping("/auth/change-password")
    public ApiResponse<Void> changePassword(@RequestBody ChangePwdReq req) {
        systemService.changePassword(req.userId, req.oldPassword, req.newPassword);
        return ApiResponse.ok(null);
    }

    @GetMapping("/admin/overview")
    public ApiResponse<Map<String, Object>> adminOverview() {
        return ApiResponse.ok(systemService.adminOverview());
    }

    @GetMapping("/admin/users")
    public ApiResponse<List<Map<String, Object>>> users() {
        return ApiResponse.ok(systemService.users());
    }

    @PostMapping("/admin/users")
    public ApiResponse<Void> saveUser(@RequestBody Map<String, Object> user) {
        systemService.saveUser(user);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/admin/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable long id) {
        systemService.deleteUser(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/admin/classes")
    public ApiResponse<List<ClassEntity>> classes() {
        return ApiResponse.ok(systemService.classes());
    }

    @PostMapping("/admin/classes")
    public ApiResponse<Void> saveClass(@RequestBody ClassEntity classroom) {
        systemService.saveClass(classroom);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/admin/classes/{id}")
    public ApiResponse<Void> deleteClass(@PathVariable long id) {
        systemService.deleteClass(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/student/dashboard/{studentId}")
    public ApiResponse<Map<String, Object>> studentDashboard(@PathVariable long studentId) {
        return ApiResponse.ok(systemService.studentDashboard(studentId));
    }

    @PostMapping("/student/submit")
    public ApiResponse<Void> submit(@RequestBody SubmitReq req) {
        systemService.submit(req.studentId, req.assignmentId, req.content, req.fileUrl);
        return ApiResponse.ok(null);
    }

    @GetMapping("/teacher/dashboard/{teacherId}")
    public ApiResponse<Map<String, Object>> teacherDashboard(@PathVariable long teacherId) {
        return ApiResponse.ok(systemService.teacherDashboard(teacherId));
    }

    @PostMapping("/teacher/publish/{teacherId}")
    public ApiResponse<Void> publish(@PathVariable long teacherId, @RequestBody AssignmentEntity payload) {
        systemService.publish(teacherId, payload);
        return ApiResponse.ok(null);
    }

    @PostMapping("/teacher/grade")
    public ApiResponse<Void> grade(@RequestBody GradeReq req) {
        systemService.grade(req.submissionId, req.score, req.feedback);
        return ApiResponse.ok(null);
    }

    public static class LoginReq {
        @NotBlank public String username;
        @NotBlank public String password;
        public String role;
    }
    public static class ChangePwdReq {
        public long userId;
        @NotBlank public String oldPassword;
        @NotBlank public String newPassword;
    }
    public static class SubmitReq {
        public long studentId;
        public long assignmentId;
        public String content;
        public String fileUrl;
    }
    public static class GradeReq {
        public long submissionId;
        public Double score;
        public String feedback;
    }
}
