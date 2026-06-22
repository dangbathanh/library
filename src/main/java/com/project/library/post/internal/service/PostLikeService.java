package com.project.library.post.internal.service;

import java.util.UUID;

public interface PostLikeService {
    boolean toggleLike(UUID postId, UUID currentUserId);

}
