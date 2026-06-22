package com.project.library.user.controller;

import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import com.project.library.user.api.UserService;
import com.project.library.user.api.dto.UserSearchCriteria;
import com.project.library.user.internal.dto.request.CreateUserRequest;
import com.project.library.user.internal.dto.request.UpdateUserRequest;
import com.project.library.user.internal.dto.response.PageResponse;
import com.project.library.user.internal.dto.response.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;
    private final MessageService messageService;

    @PostMapping
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> create(
            @Valid @RequestBody CreateUserRequest createUserRequest,
            HttpServletRequest httpServletRequest){
        userService.createUser(createUserRequest);
        String successMessage = messageService.getMessage("admin.create_user_success");
        return ResponseUtil.success(successMessage, null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest updateRequest,
            HttpServletRequest httpServletRequest) {

        userService.updateUserByAdmin(id, updateRequest);
        String successMessage = messageService.getMessage("admin.update_user_success");
        return ResponseUtil.success(successMessage, null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            HttpServletRequest httpServletRequest) {
        userService.deleteUser(id);
        String successMessage = messageService.getMessage("admin.delete_user_success");
        return ResponseUtil.success(successMessage, null);
    }

    @GetMapping
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getUsersPage(
            UserSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            HttpServletRequest httpServletRequest
    ) {
        PageResponse<UserResponse> usersPage = userService.getUsersPage(criteria, page, size, sortBy, sortDir);

        String successMessage = messageService.getMessage("admin.get_all_user_success");
        return ResponseUtil.success(successMessage, usersPage);
    }

}
