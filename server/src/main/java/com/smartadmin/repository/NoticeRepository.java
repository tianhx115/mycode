package com.smartadmin.repository;

import com.smartadmin.entity.NoticeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<NoticeEntity, Long> {
    List<NoticeEntity> findByStudentId(Long studentId);
    void deleteByStudentId(Long studentId);
}
