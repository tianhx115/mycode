package com.smartadmin.repository;

import com.smartadmin.entity.UserEntity;
import com.smartadmin.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsernameAndPasswordAndRole(String username, String password, Role role);
    Optional<UserEntity> findByUsernameAndRole(String username, Role role);
}
