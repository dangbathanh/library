package com.project.library.post.controller;

import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import com.project.library.post.internal.dto.request.CreateCommentRequest;
import com.project.library.post.internal.dto.request.UpdateCommentRequest;
import com.project.library.post.internal.dto.response.CommentResponse;
import com.project.library.post.internal.service.CommentService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    private final MessageService messageService;

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<Void>> createComment(
            @Valid @RequestBody CreateCommentRequest createCommentRequest,
            @PathVariable UUID postId,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpServletRequest
            ){
        UUID currentUserId = principal.getId();
        commentService.createComment(postId, currentUserId, createCommentRequest);
        String successMessage = messageService.getMessage("common.create_comment_success");
        return ResponseUtil.success(successMessage, null);
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<Page<CommentResponse>>> getRootComments(
            @PathVariable UUID postId,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable,
            HttpServletRequest httpServletRequest
            ) {
        Page<CommentResponse> comments = commentService.getRootComments(postId, pageable);
        String successMessage = messageService.getMessage("common.get_root_comment_success");
        return ResponseUtil.success(successMessage, comments);
    }

    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<ApiResponse<Page<CommentResponse>>> getReplies(
            @PathVariable UUID commentId,
            @PageableDefault(size = 5, sort = "createdAt") Pageable pageable,
            HttpServletRequest httpServletRequest
    ) {
        Page<CommentResponse> replies = commentService.getReplies(commentId, pageable);
        String successMessage = messageService.getMessage("common.get_replies_comment_success");
        return ResponseUtil.success(successMessage, replies);
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> updateComment(
            @PathVariable UUID commentId,
            @Valid @RequestBody UpdateCommentRequest request,

            HttpServletRequest httpServletRequest
    ) {
        commentService.updateComment(commentId, request);
        String successMessage = messageService.getMessage("common.update_comment_success");
        return ResponseUtil.success(successMessage, null);
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable UUID commentId,
            HttpServletRequest httpServletRequest) {
        commentService.deleteComment(commentId);
        String successMessage = messageService.getMessage("common.delete_comment_success");
        return ResponseUtil.success(successMessage, null);
    }
}
