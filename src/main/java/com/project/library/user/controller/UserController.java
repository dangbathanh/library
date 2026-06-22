package com.project.library.user.controller;

import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import com.project.library.user.api.UserService;
import com.project.library.user.internal.dto.request.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final MessageService messageService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest registerRequest){
        userService.register(registerRequest);
        String successMessage = messageService.getMessage("auth.register_success");
        return ResponseUtil.success(successMessage, null);
    }
}
