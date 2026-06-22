package com.project.library.post.controller;

import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import com.project.library.post.internal.dto.request.CreatePostRequest;
import com.project.library.post.internal.dto.request.UpdatePostRequest;
import com.project.library.post.internal.dto.response.PostResponse;
import com.project.library.post.internal.service.PostLikeService;
import com.project.library.post.internal.service.PostService;
import com.project.library.user.internal.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final PostLikeService postLikeService;
    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createPost(
            @Valid @RequestBody CreatePostRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpServletRequest) {
        UUID currentUserId = principal.getId();
        postService.createPost(currentUserId, request);
        String successMessage = messageService.getMessage("common.create_post_success");
        return ResponseUtil.success(successMessage, null);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PostResponse>>> getAllPosts(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable,
            HttpServletRequest httpServletRequest) {

        UUID currentUserId = principal.getId();
        List<PostResponse> posts = postService.getAllPosts(currentUserId, pageable);
        String successMessage = messageService.getMessage("common.get_all_post_success");
        return ResponseUtil.success(successMessage, posts);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePostRequest request,
            HttpServletRequest httpServletRequest) {

        postService.updatePost(id, request);
        String successMessage = messageService.getMessage("common.update_post_success");
        return ResponseUtil.success(successMessage, null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable UUID id,
            HttpServletRequest httpServletRequest) {
        postService.deletePost(id);
        String successMessage = messageService.getMessage("common.delete_post_success");
        return ResponseUtil.success(successMessage, null);
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<Boolean>> toggleLikePost(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpServletRequest) {

        UUID currentUserId = principal.getId();
        boolean isLiked = postLikeService.toggleLike(id, currentUserId);
        String successMessage = messageService.getMessage("common.like_post_success");
        return ResponseUtil.success(successMessage, isLiked);
    }
}
