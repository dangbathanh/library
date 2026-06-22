package com.project.library.post.internal.repository;

import com.project.library.analytics.internal.dto.TopPostStatsProjection;
import com.project.library.post.internal.entity.PostLike;
import com.project.library.post.internal.repository.projection.PostCountProjection;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostLikeRepository extends JpaRepository<PostLike, UUID> {

    @Query("SELECT l.post.id as postId, COUNT(l) as count FROM PostLike l " +
            "WHERE l.isDeleted = false AND l.post.id IN :postIds GROUP BY l.post.id")
    List<PostCountProjection> countLikesByPostIds(@Param("postIds") List<UUID> postIds);

    @Query("SELECT l.post.id FROM PostLike l " +
            "WHERE l.isDeleted = false AND l.userId = :userId AND l.post.id IN :postIds")
    List<UUID> findLikedPostIds(@Param("userId") UUID userId, @Param("postIds") List<UUID> postIds);

    Optional<PostLike> findByPostIdAndUserId(UUID postId, UUID userId);

    @Query("SELECT pl.post.content as postContent, COUNT(pl) as likeCount " +
            "FROM PostLike pl " +
            "WHERE pl.isDeleted = false " +
            "GROUP BY pl.post.id, pl.post.content " +
            "ORDER BY COUNT(pl) DESC")
    List<TopPostStatsProjection> findTopLikedPosts(Limit limit);

    @Modifying
    @Query("UPDATE PostLike l SET l.isDeleted = true WHERE l.post.id = :postId AND l.isDeleted = false")
    void deleteAllByPostId(@Param("postId") UUID postId);
}
