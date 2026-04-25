package com.smartadmin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartadmin.entity.*;
import com.smartadmin.model.Role;
import com.smartadmin.repository.*;
import com.smartadmin.security.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SystemService {
    private final UserRepository userRepository;
    private final UserClassRepository userClassRepository;
    private final ClassRepository classRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final NoticeRepository noticeRepository;
    private final PlagiarismService plagiarismService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SystemService(UserRepository userRepository, UserClassRepository userClassRepository,
                         ClassRepository classRepository, AssignmentRepository assignmentRepository,
                         SubmissionRepository submissionRepository, NoticeRepository noticeRepository,
                         PlagiarismService plagiarismService, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.userClassRepository = userClassRepository;
        this.classRepository = classRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.noticeRepository = noticeRepository;
        this.plagiarismService = plagiarismService;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String username, String password, Role role) {
        UserEntity user = userRepository.findByUsernameAndRole(username, role)
                .orElseThrow(() -> new RuntimeException("账号或密码错误"));
        if (!matchesPassword(password, user.getPassword())) {
            throw new RuntimeException("账号或密码错误");
        }
        if (!isBcrypt(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtUtil.createToken(user.getId(), user.getRole().name()));
        result.put("user", toUserView(user));
        return result;
    }

    @Transactional
    public void changePassword(long userId, String oldPassword, String newPassword) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!matchesPassword(oldPassword, user.getPassword())) throw new RuntimeException("原密码不正确");
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public Map<String, Object> adminOverview() {
        Map<String, Object> m = new HashMap<>();
        List<UserEntity> users = userRepository.findAll();
        int tc = 0, sc = 0;
        for (UserEntity u : users) {
            if (u.getRole() == Role.TEACHER) tc++;
            if (u.getRole() == Role.STUDENT) sc++;
        }
        m.put("totalUsers", users.size());
        m.put("teacherCount", tc);
        m.put("studentCount", sc);
        m.put("classCount", classRepository.count());
        m.put("assignmentCount", assignmentRepository.count());
        m.put("submissionCount", submissionRepository.count());
        return m;
    }

    public List<Map<String, Object>> users() {
        return userRepository.findAll().stream().map(this::toUserView).collect(Collectors.toList());
    }

    public List<ClassEntity> classes() { return classRepository.findAll(); }

    @Transactional
    public void saveUser(Map<String, Object> payload) {
        Long id = toLong(payload.get("id"));
        UserEntity user = id == null ? new UserEntity() : userRepository.findById(id).orElse(new UserEntity());
        user.setUsername((String) payload.get("username"));
        user.setRealName((String) payload.get("realName"));
        String rawPwd = payload.get("password") == null ? "123456" : (String) payload.get("password");
        if (id != null && payload.get("password") == null) {
            rawPwd = user.getPassword();
        } else {
            rawPwd = passwordEncoder.encode(rawPwd);
        }
        user.setPassword(rawPwd);
        user.setRole(Role.valueOf(((String) payload.get("role")).toUpperCase()));
        UserEntity saved = userRepository.save(user);
        replaceUserClasses(saved.getId(), parseClassIds(payload.get("classIds")));
    }

    @Transactional
    public void deleteUser(long id) {
        // 删除用户的作业提交记录
        submissionRepository.deleteByStudentId(id);
        // 删除用户的通知记录
        noticeRepository.deleteByStudentId(id);
        // 删除用户与班级的关联关系
        userClassRepository.deleteByUserId(id);
        // 删除用户本身
        userRepository.deleteById(id);
    }

    public void saveClass(ClassEntity c) {
        classRepository.save(c);
    }

    public void deleteClass(long id) { classRepository.deleteById(id); }

    public Map<String, Object> studentDashboard(long studentId) {
        UserEntity student = getUser(studentId);
        List<Long> classIds = getClassIdsByUser(studentId);
        List<AssignmentEntity> assignmentList = classIds.isEmpty() ? Collections.emptyList()
                : assignmentRepository.findByClassIdIn(classIds);
        List<SubmissionEntity> mine = submissionRepository.findByStudentId(studentId);
        List<Map<String, Object>> mineViews = mine.stream().map(this::toSubmissionView).collect(Collectors.toList());
        List<NoticeEntity> noticeList = noticeRepository.findByStudentId(studentId);
        Map<Long, SubmissionEntity> submissionMap = mine.stream().collect(Collectors.toMap(SubmissionEntity::getAssignmentId, s -> s, (existing, replacement) -> replacement));
        List<Map<String, Object>> assignmentViews = assignmentList.stream().map(a -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId());
            m.put("title", a.getTitle());
            m.put("content", a.getContent());
            m.put("type", a.getType());
            m.put("classId", a.getClassId());
            m.put("teacherId", a.getTeacherId());
            m.put("deadline", a.getDeadline());
            m.put("attachmentUrl", a.getAttachmentUrl());
            m.put("createdAt", a.getCreatedAt());
            SubmissionEntity sub = submissionMap.get(a.getId());
            if (sub != null) {
                m.put("submitStatus", "已提交");
                m.put("score", sub.getScore());
                m.put("plagiarismRate", sub.getPlagiarismRate());
            } else {
                m.put("submitStatus", "未提交");
                m.put("score", null);
                m.put("plagiarismRate", null);
            }
            return m;
        }).collect(Collectors.toList());
        Map<String, Object> res = new HashMap<>();
        res.put("profile", toUserView(student));
        res.put("assignments", assignmentViews);
        res.put("submissions", mineViews);
        res.put("notifications", noticeList);
        return res;
    }

    @Transactional
    public void submit(long studentId, long assignmentId, String content, String fileUrl) {
        AssignmentEntity a = assignmentRepository.findById(assignmentId).orElseThrow(() -> new RuntimeException("作业不存在"));
        double rate = 0;
        List<Map<String, Object>> report = new ArrayList<>();
        if ("text".equals(a.getType()) && content != null && !content.trim().isEmpty()) {
            List<SubmissionEntity> existingSubs = submissionRepository.findByAssignmentId(assignmentId);
            List<PlagiarismService.CandidateSubmission> candidates = existingSubs.stream()
                    .filter(s -> s.getContent() != null && !s.getContent().trim().isEmpty() && s.getStudentId().longValue() != studentId)
                    .map(s -> new PlagiarismService.CandidateSubmission(
                            s.getId(),
                            s.getContent(),
                            plagiarismService.generateSimHash(s.getContent()),
                            getUser(s.getStudentId()).getRealName()))
                    .collect(Collectors.toList());
            PlagiarismService.PlagiarismResult result = plagiarismService.checkPlagiarism(content, candidates);
            rate = result.maxSimilarity;
            for (PlagiarismService.SimilarItem item : result.similarItems) {
                Map<String, Object> reportItem = new HashMap<>();
                reportItem.put("submissionId", item.submissionId);
                reportItem.put("comparedStudent", item.studentName);
                reportItem.put("similarity", Math.round(item.similarity * 100.0) / 100.0);
                report.add(reportItem);
            }
        }
        SubmissionEntity submission = new SubmissionEntity();
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(studentId);
        submission.setContent(content);
        submission.setFileUrl(fileUrl);
        submission.setSubmittedAt(now());
        submission.setScore(null);
        submission.setFeedback("");
        submission.setPlagiarismRate(rate);
        submission.setReportJson(toJson(report));
        submissionRepository.save(submission);
    }

    public Map<String, Object> teacherDashboard(long teacherId) {
        UserEntity teacher = getUser(teacherId);
        List<Long> classIds = getClassIdsByUser(teacherId);
        List<ClassEntity> c = classIds.isEmpty() ? Collections.emptyList() : classRepository.findAllById(classIds);
        List<AssignmentEntity> a = assignmentRepository.findByTeacherId(teacherId);
        List<Long> assignmentIds = a.stream().map(AssignmentEntity::getId).collect(Collectors.toList());
        List<SubmissionEntity> s = assignmentIds.isEmpty() ? Collections.emptyList() : submissionRepository.findByAssignmentIdIn(assignmentIds);
        Map<Long, Long> assignmentClassCount = s.stream().collect(Collectors.groupingBy(SubmissionEntity::getAssignmentId, Collectors.counting()));
        List<Map<String, Object>> assignmentViews = a.stream().map(assignment -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", assignment.getId());
            m.put("title", assignment.getTitle());
            m.put("content", assignment.getContent());
            m.put("type", assignment.getType());
            m.put("classId", assignment.getClassId());
            m.put("teacherId", assignment.getTeacherId());
            m.put("deadline", assignment.getDeadline());
            m.put("attachmentUrl", assignment.getAttachmentUrl());
            m.put("createdAt", assignment.getCreatedAt());
            m.put("submitStatus", null);
            m.put("score", null);
            m.put("plagiarismRate", null);
            m.put("submitCount", assignmentClassCount.getOrDefault(assignment.getId(), 0L));
            return m;
        }).collect(Collectors.toList());
        Map<String, Object> m = new HashMap<>();
        m.put("profile", toUserView(teacher));
        m.put("classes", c);
        m.put("assignments", assignmentViews);
        m.put("submissions", s.stream().map(this::toSubmissionView).collect(Collectors.toList()));
        return m;
    }

    public void publish(long teacherId, AssignmentEntity payload) {
        payload.setId(null);
        payload.setTeacherId(teacherId);
        payload.setCreatedAt(now());
        assignmentRepository.save(payload);
    }

    @Transactional
    public void grade(long submissionId, Double score, String feedback) {
        SubmissionEntity s = submissionRepository.findById(submissionId).orElseThrow(() -> new RuntimeException("提交不存在"));
        s.setScore(score);
        s.setFeedback(feedback);
        submissionRepository.save(s);
    }

    private UserEntity getUser(long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    private Map<String, Object> toUserView(UserEntity user) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", user.getId());
        m.put("username", user.getUsername());
        m.put("password", null);
        m.put("realName", user.getRealName());
        m.put("role", user.getRole());
        m.put("classIds", getClassIdsByUser(user.getId()));
        return m;
    }

    private Map<String, Object> toSubmissionView(SubmissionEntity s) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", s.getId());
        m.put("assignmentId", s.getAssignmentId());
        m.put("studentId", s.getStudentId());
        m.put("content", s.getContent());
        m.put("fileUrl", s.getFileUrl());
        m.put("submittedAt", s.getSubmittedAt());
        m.put("score", s.getScore());
        m.put("feedback", s.getFeedback());
        m.put("plagiarismRate", s.getPlagiarismRate());
        m.put("plagiarismReport", parseReport(s.getReportJson()));
        try {
            m.put("studentName", getUser(s.getStudentId()).getRealName());
        } catch (Exception e) {
            m.put("studentName", "未知用户");
        }
        return m;
    }

    private List<Map<String, Object>> parseReport(String reportJson) {
        if (reportJson == null || reportJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(reportJson, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception ignored) {
            return new ArrayList<>();
        }
    }

    private String toJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<Long> getClassIdsByUser(Long userId) {
        return userClassRepository.findByUserId(userId).stream().map(UserClassEntity::getClassId).collect(Collectors.toList());
    }

    @Transactional
    private void replaceUserClasses(Long userId, List<Long> classIds) {
        userClassRepository.deleteByUserId(userId);
        for (Long classId : classIds) {
            UserClassEntity uc = new UserClassEntity();
            uc.setUserId(userId);
            uc.setClassId(classId);
            userClassRepository.save(uc);
        }
    }

    private List<Long> parseClassIds(Object classIdsValue) {
        if (!(classIdsValue instanceof List)) return new ArrayList<>();
        List<?> raw = (List<?>) classIdsValue;
        List<Long> ids = new ArrayList<>();
        for (Object item : raw) ids.add(toLong(item));
        return ids;
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        return Long.parseLong(String.valueOf(value));
    }

    private String now() { return LocalDateTime.now().format(F); }
    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private boolean isBcrypt(String encoded) {
        return encoded != null && encoded.startsWith("$2");
    }
    private boolean matchesPassword(String raw, String encoded) {
        if (encoded == null) return false;
        if (isBcrypt(encoded)) {
            return passwordEncoder.matches(raw, encoded);
        }
        return Objects.equals(raw, encoded);
    }
}
