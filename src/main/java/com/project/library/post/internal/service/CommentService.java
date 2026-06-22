package com.project.library.post.internal.service;

import com.project.library.post.internal.dto.request.CreateCommentRequest;
import com.project.library.post.internal.dto.request.UpdateCommentRequest;
import com.project.library.post.internal.dto.response.CommentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CommentService {
    void createComment(UUID postId, UUID currentUserId, CreateCommentRequest request);
    Page<CommentResponse> getRootComments(UUID postId, Pageable pageable);
    Page<CommentResponse> getReplies(UUID parentCommentId, Pageable pageable);
    void updateComment(UUID commentId, UpdateCommentRequest request);
    void deleteComment(UUID commentId);
}
