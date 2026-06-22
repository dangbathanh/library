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
@Table(name = "publishers")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SQLDelete(sql = "UPDATE publishers SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Publisher extends BaseEntity {
    @Column(name = "name")
    private String name;
    @Column(name = "description")
    private String description;
}
