package com.project.library.post.internal.service.impl;

import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.security.OwnershipChecker;
import com.project.library.post.internal.dto.request.CreatePostRequest;
import com.project.library.post.internal.dto.request.UpdatePostRequest;
import com.project.library.post.internal.dto.response.PostResponse;
import com.project.library.post.internal.entity.Post;
import com.project.library.post.internal.repository.CommentRepository;
import com.project.library.post.internal.repository.PostLikeRepository;
import com.project.library.post.internal.repository.PostRepository;
import com.project.library.post.internal.repository.projection.PostCountProjection;
import com.project.library.post.internal.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final OwnershipChecker ownershipChecker;

    @Override
    public void createPost(UUID currentUserId, CreatePostRequest request) {
        Post post = Post.builder()
                .userId(currentUserId)
                .bookId(request.bookId())
                .content(request.content())
                .build();

        postRepository.save(post);
    }

    @Override
    public List<PostResponse> getAllPosts(UUID currentUserId, Pageable pageable) {

        Page<Post> postPage = postRepository.findByOrderByCreatedAtDesc(pageable);
        List<Post> posts = postPage.getContent();

        if (posts.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> postIds = posts.stream().map(Post::getId).toList();

        Map<UUID, Long> likeCounts = postLikeRepository.countLikesByPostIds(postIds)
                .stream().collect(Collectors.toMap(PostCountProjection::getPostId, PostCountProjection::getCount));

        Map<UUID, Long> commentCounts = commentRepository.countCommentsByPostIds(postIds)
                .stream().collect(Collectors.toMap(PostCountProjection::getPostId, PostCountProjection::getCount));

        List<UUID> likedPostIds = postLikeRepository.findLikedPostIds(currentUserId, postIds);

        return posts.stream().map(post -> {
            UUID postId = post.getId();
            return PostResponse.builder()
                    .id(postId)
                    .content(post.getContent())
                    .bookId(post.getBookId())
                    .userId(post.getUserId())
                    .createdAt(post.getCreatedAt())
                    .likeCount(likeCounts.getOrDefault(postId, 0L))
                    .commentCount(commentCounts.getOrDefault(postId, 0L))
                    .isLiked(likedPostIds.contains(postId))
                    .build();
        }).toList();
    }

    @Override
    public void updatePost(UUID postId, UpdatePostRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));

        ownershipChecker.check(post.getUserId());
        post.setContent(request.content());
        postRepository.save(post);
    }

    @Override
    @Transactional
    public void deletePost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        ownershipChecker.check(post.getUserId());
        postRepository.delete(post);
        postLikeRepository.deleteAllByPostId(postId);
        commentRepository.deleteAllByPostId(postId);
    }
}
