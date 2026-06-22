package com.project.library.book.internal.entity;

import com.project.library.core.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Builder
@Entity
@Table(name = "book_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SQLDelete(sql = "UPDATE book_items SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class BookItem extends BaseEntity {
    @Column(name = "barcode")
    private String barcode;
    @Column(name = "status")
    private String status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;
}
