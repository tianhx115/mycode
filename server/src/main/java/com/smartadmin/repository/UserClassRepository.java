package com.smartadmin.repository;

import com.smartadmin.entity.UserClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserClassRepository extends JpaRepository<UserClassEntity, Long> {
    List<UserClassEntity> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
