package com.project.library.post.internal.service;

import com.project.library.post.internal.dto.request.CreatePostRequest;
import com.project.library.post.internal.dto.request.UpdatePostRequest;
import com.project.library.post.internal.dto.response.PostResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface PostService {
    void createPost(UUID currentUserId, CreatePostRequest request);
    List<PostResponse> getAllPosts(UUID currentUserId, Pageable pageable);
    void updatePost(UUID postId, UpdatePostRequest request);
    void deletePost(UUID postId);
}
