package com.project.library.post.internal.repository.projection;

import java.util.UUID;

public interface PostCountProjection {
    UUID getPostId();
    Long getCount();
}
