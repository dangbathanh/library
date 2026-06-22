package com.project.library.user.internal.security;

import com.project.library.user.api.UserService;
import com.project.library.user.api.dto.UserCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserCredentials userCredentials = userService.getCredentialsByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User không tồn tại"));
        return new UserPrincipal(userCredentials);
    }
}
