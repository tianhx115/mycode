package com.smartadmin.store;

import com.smartadmin.model.Role;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class DataStore {
    public final List<User> users = new ArrayList<>();
    public final List<Classroom> classes = new ArrayList<>();
    public final List<Assignment> assignments = new ArrayList<>();
    public final List<Submission> submissions = new ArrayList<>();
    public final List<Notice> notices = new ArrayList<>();

    public DataStore() {
        users.add(new User(1L, "admin", "123456", "校级管理员", Role.ADMIN, Collections.<Long>emptyList()));
        users.add(new User(2L, "teacher001", "123456", "王老师", Role.TEACHER, listOf(1L, 2L)));
        users.add(new User(3L, "student001", "123456", "张三", Role.STUDENT, listOf(1L)));
        users.add(new User(4L, "student002", "123456", "李四", Role.STUDENT, listOf(1L)));

        classes.add(new Classroom(1L, "计科2201班", 2L));
        classes.add(new Classroom(2L, "计科2202班", 2L));

        assignments.add(new Assignment(1L, "数据结构作业一", "完成线性表章节习题并提交报告", "text", 1L,
                2L, "2026-04-20 23:59:59", "https://example.com/a1.docx", "2026-04-10 10:00:00"));

        submissions.add(new Submission(1L, 1L, 3L, "我完成了线性表的顺序表与链表实现。", "", "2026-04-11 12:30:00",
                88.0, "实现较完整", 0.12, new ArrayList<SimilarItem>()));
    }

    public long nextId(List<? extends HasId> list) {
        long max = 0L;
        for (HasId item : list) {
            if (item.id() > max) max = item.id();
        }
        return max + 1;
    }

    private List<Long> listOf(Long... arr) {
        List<Long> l = new ArrayList<>();
        for (Long value : arr) {
            l.add(value);
        }
        return l;
    }

    public interface HasId {
        long id();
    }

    public static class User implements HasId {
        public long id; public String username; public String password; public String realName; public Role role; public List<Long> classIds;
        public User() {}
        public User(long id, String username, String password, String realName, Role role, List<Long> classIds) {
            this.id = id; this.username = username; this.password = password; this.realName = realName; this.role = role; this.classIds = classIds;
        }
        public long id() { return id; }
    }

    public static class Classroom implements HasId {
        public long id; public String name; public long teacherId;
        public Classroom() {}
        public Classroom(long id, String name, long teacherId) { this.id = id; this.name = name; this.teacherId = teacherId; }
        public long id() { return id; }
    }

    public static class Assignment implements HasId {
        public long id; public String title; public String content; public String type; public long classId; public long teacherId;
        public String deadline; public String attachmentUrl; public String createdAt;
        public Assignment() {}
        public Assignment(long id, String title, String content, String type, long classId, long teacherId, String deadline, String attachmentUrl, String createdAt) {
            this.id = id; this.title = title; this.content = content; this.type = type; this.classId = classId; this.teacherId = teacherId;
            this.deadline = deadline; this.attachmentUrl = attachmentUrl; this.createdAt = createdAt;
        }
        public long id() { return id; }
    }

    public static class SimilarItem {
        public long submissionId; public String comparedStudent; public double similarity;
        public SimilarItem() {}
        public SimilarItem(long submissionId, String comparedStudent, double similarity) {
            this.submissionId = submissionId; this.comparedStudent = comparedStudent; this.similarity = similarity;
        }
    }

    public static class Submission implements HasId {
        public long id; public long assignmentId; public long studentId; public String content; public String fileUrl; public String submittedAt;
        public Double score; public String feedback; public Double plagiarismRate; public List<SimilarItem> report;
        public Submission() {}
        public Submission(long id, long assignmentId, long studentId, String content, String fileUrl, String submittedAt, Double score,
                          String feedback, Double plagiarismRate, List<SimilarItem> report) {
            this.id = id; this.assignmentId = assignmentId; this.studentId = studentId; this.content = content; this.fileUrl = fileUrl;
            this.submittedAt = submittedAt; this.score = score; this.feedback = feedback; this.plagiarismRate = plagiarismRate; this.report = report;
        }
        public long id() { return id; }
    }

    public static class Notice implements HasId {
        public long id; public long studentId; public String title; public String message; public String createdAt;
        public Notice() {}
        public Notice(long id, long studentId, String title, String message, String createdAt) {
            this.id = id; this.studentId = studentId; this.title = title; this.message = message; this.createdAt = createdAt;
        }
        public long id() { return id; }
    }
}
