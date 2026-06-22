package com.project.library.post.internal.service.impl;

import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.security.OwnershipChecker;
import com.project.library.post.internal.dto.request.CreateCommentRequest;
import com.project.library.post.internal.dto.request.UpdateCommentRequest;
import com.project.library.post.internal.dto.response.CommentResponse;
import com.project.library.post.internal.entity.Comment;
import com.project.library.post.internal.entity.Post;
import com.project.library.post.internal.mapper.CommentMapper;
import com.project.library.post.internal.repository.CommentRepository;
import com.project.library.post.internal.repository.PostRepository;
import com.project.library.post.internal.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final OwnershipChecker ownershipChecker;
    private final CommentMapper commentMapper;

    @Override
    public void createComment(UUID postId, UUID currentUserId, CreateCommentRequest request) {
        Post postProxy = postRepository.getReferenceById(postId);
        Comment.CommentBuilder commentBuilder = Comment.builder()
                .post(postProxy)
                .userId(currentUserId)
                .content(request.content());
        if (request.parentCommentId() != null) {
            Comment parentCommentProxy = commentRepository.getReferenceById(request.parentCommentId());
            commentBuilder.parentComment(parentCommentProxy);
        }
        commentRepository.save(commentBuilder.build());
    }

    @Override
    public Page<CommentResponse> getRootComments(UUID postId, Pageable pageable) {
        if (!postRepository.existsById(postId)) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return commentRepository.findRootComments(postId, pageable)
                .map(commentMapper::toResponse);
    }

    @Override
    public Page<CommentResponse> getReplies(UUID parentCommentId, Pageable pageable) {
        return commentRepository.findRepliesByParentId(parentCommentId, pageable)
                .map(commentMapper::toResponse);
    }

    @Override
    public void updateComment(UUID commentId, UpdateCommentRequest request) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        if (comment.isDeleted()) {
            throw new AppException(ErrorCode.COMMENT_NOT_FOUND);
        }

        ownershipChecker.check(comment.getUserId());

        comment.setContent(request.content());
        commentRepository.save(comment);
    }

    @Override
    public void deleteComment(UUID commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        ownershipChecker.check(comment.getUserId());
        comment.setDeleted(true);
        commentRepository.save(comment);
    }
}
