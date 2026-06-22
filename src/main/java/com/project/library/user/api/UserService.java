package com.project.library.user.api;

import com.project.library.user.api.dto.UserCredentials;
import com.project.library.user.api.dto.UserSearchCriteria;
import com.project.library.user.internal.dto.request.CreateUserRequest;
import com.project.library.user.internal.dto.request.RegisterRequest;
import com.project.library.user.internal.dto.request.UpdateUserRequest;
import com.project.library.user.internal.dto.response.PageResponse;
import com.project.library.user.internal.dto.response.UserResponse;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserService {
    Optional<UserCredentials> getCredentialsByUsername(String username);

    UserCredentials getCredentialsById(UUID id);
    void register(RegisterRequest registerRequest);
    Set<String> getPermissionsByRoleCode(Set<String> roleCode);
    void createUser(CreateUserRequest createUserRequest);
    void updateUserByAdmin(UUID userId, UpdateUserRequest updateUserRequest);
    void deleteUser(UUID userId);
    PageResponse<UserResponse> getUsersPage(UserSearchCriteria criteria, int page, int size, String sortBy, String sortDir);
}
