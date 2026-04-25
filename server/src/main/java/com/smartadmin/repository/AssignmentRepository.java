package com.smartadmin.repository;

import com.smartadmin.entity.AssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, Long> {
    List<AssignmentEntity> findByTeacherId(Long teacherId);
    List<AssignmentEntity> findByClassIdIn(List<Long> classIds);
}
