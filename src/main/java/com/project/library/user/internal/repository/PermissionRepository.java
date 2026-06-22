package com.project.library.user.internal.repository;

import com.project.library.core.constant.PermissionEnum;
import com.project.library.user.internal.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    Optional<Permission> findByCode(PermissionEnum code);
    boolean existsByCode(PermissionEnum code);
}
