package com.project.library.book.internal.entity;

import com.project.library.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Builder
@Entity
@Table(name = "authors")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SQLDelete(sql = "UPDATE authors SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Author extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "short_description")
    private String shortDescription;
    @Column(name = "bio")
    private String bio;

}
