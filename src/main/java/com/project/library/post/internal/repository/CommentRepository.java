package com.project.library.post.internal.repository;

import com.project.library.post.internal.entity.Comment;
import com.project.library.post.internal.repository.projection.PostCountProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    // 1. Chỉ đếm các comment CHƯA BỊ XÓA cho tổng số lượng hiển thị ở bài viết
    @Query("SELECT c.post.id as postId, COUNT(c) as count FROM Comment c " +
            "WHERE c.isDeleted = false AND c.post.id IN :postIds GROUP BY c.post.id")
    List<PostCountProjection> countCommentsByPostIds(@Param("postIds") List<UUID> postIds);

    // 2. Lấy danh sách comment gốc: Chưa xóa HOẶC Đã xóa nhưng có bình luận con
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId AND c.parentComment IS NULL " +
            "AND (c.isDeleted = false OR (c.isDeleted = true AND size(c.replies) > 0))")
    Page<Comment> findRootComments(@Param("postId") UUID postId, Pageable pageable);

    // 3. Lấy danh sách reply: Chưa xóa HOẶC Đã xóa nhưng có bình luận con cấp thấp hơn
    @Query("SELECT c FROM Comment c WHERE c.parentComment.id = :parentCommentId " +
            "AND (c.isDeleted = false OR (c.isDeleted = true AND size(c.replies) > 0))")
    Page<Comment> findRepliesByParentId(@Param("parentCommentId") UUID parentCommentId, Pageable pageable);

    // 4. Chỉ đếm các reply chưa xóa
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.parentComment.id = :parentCommentId AND c.isDeleted = false")
    Long countActiveRepliesByParentId(@Param("parentCommentId") UUID parentCommentId);

    @Modifying
    @Query("UPDATE Comment c SET c.isDeleted = true WHERE c.post.id = :postId AND c.isDeleted = false")
    void deleteAllByPostId(@Param("postId") UUID postId);
}