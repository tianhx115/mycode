package com.smartadmin.repository;

import com.smartadmin.entity.SubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<SubmissionEntity, Long> {
    List<SubmissionEntity> findByStudentId(Long studentId);
    List<SubmissionEntity> findByAssignmentId(Long assignmentId);
    List<SubmissionEntity> findByAssignmentIdIn(List<Long> assignmentIds);
    void deleteByStudentId(Long studentId);
}
