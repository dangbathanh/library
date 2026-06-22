package com.project.library.post.internal.repository;

import com.project.library.post.internal.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    Page<Post> findByOrderByCreatedAtDesc(Pageable pageable);
}
