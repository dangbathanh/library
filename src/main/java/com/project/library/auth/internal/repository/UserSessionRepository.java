package com.project.library.auth.internal.repository;

import com.project.library.auth.internal.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

}
