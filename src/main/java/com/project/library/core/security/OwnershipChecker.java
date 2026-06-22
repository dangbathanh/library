package com.project.library.core.security;

import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.user.internal.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OwnershipChecker {
    public void check(UUID ownerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        UUID currentUserId = principal.getId();
        if (!ownerId.equals(currentUserId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}
