package com.project.library.core.security;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("ss")
@RequiredArgsConstructor
public class SecurityService {
    private final UrlMappingProvider urlMappingProvider;

    public boolean checkPermission(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String requiredPermission = urlMappingProvider.getRequiredPermissionForRequest(request);
        if (requiredPermission == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(requiredPermission));
    }
}
