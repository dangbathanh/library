package com.project.library.post.internal.entity;

import com.project.library.core.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Builder
@Entity
@Table(name = "post_likes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
//@SQLDelete(sql = "UPDATE post_likes SET is_deleted = true WHERE id = ?")
//@SQLRestriction("is_deleted = false")
public class PostLike extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(name = "user_id", nullable = false)
    private UUID userId;
}