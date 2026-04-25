package com.smartadmin.entity;

import javax.persistence.*;

@Entity
@Table(name = "submission")
public class SubmissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(columnDefinition = "text")
    private String content;
    @Column(name = "file_url", length = 255)
    private String fileUrl;
    @Column(name = "submitted_at", nullable = false, length = 32)
    private String submittedAt;
    private Double score;
    @Column(columnDefinition = "text")
    private String feedback;
    @Column(name = "plagiarism_rate")
    private Double plagiarismRate;
    @Column(name = "report_json", columnDefinition = "text")
    private String reportJson;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public Double getPlagiarismRate() { return plagiarismRate; }
    public void setPlagiarismRate(Double plagiarismRate) { this.plagiarismRate = plagiarismRate; }
    public String getReportJson() { return reportJson; }
    public void setReportJson(String reportJson) { this.reportJson = reportJson; }
}
