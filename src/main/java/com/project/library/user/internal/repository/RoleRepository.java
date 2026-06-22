package com.project.library.user.internal.repository;

import com.project.library.user.internal.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByCode(String code);
    boolean existsByCode(String code);
    @Query("""
            SELECT DISTINCT p.code From Role r
            JOIN r.permissions p
            WHERE r.code IN :roles
            """)
    Set<String> findPermissionsByRoleCode(@Param("roles") Set<String> roleCode);
    Set<Role> findByCodeIn(Collection<String> code);
}
