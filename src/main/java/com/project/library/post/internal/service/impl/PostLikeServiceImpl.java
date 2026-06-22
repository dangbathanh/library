package com.project.library.post.internal.service.impl;

import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.post.internal.entity.Post;
import com.project.library.post.internal.entity.PostLike;
import com.project.library.post.internal.repository.PostLikeRepository;
import com.project.library.post.internal.repository.PostRepository;
import com.project.library.post.internal.service.PostLikeService;
import com.project.library.user.internal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostLikeServiceImpl implements PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    public boolean toggleLike(UUID postId, UUID currentUserId) {
        if (!postRepository.existsById(postId)) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        Optional<PostLike> existingLike = postLikeRepository.findByPostIdAndUserId(postId, currentUserId);

        if (existingLike.isPresent()) {
            PostLike like = existingLike.get();
            like.setDeleted(!like.isDeleted());
            postLikeRepository.save(like);
            return !like.isDeleted();
        } else {
            Post postProxy = postRepository.getReferenceById(postId);
            PostLike newLike = PostLike.builder()
                    .post(postProxy)
                    .userId(currentUserId)
                    .build();

            postLikeRepository.save(newLike);
            return true;
        }
    }
}
