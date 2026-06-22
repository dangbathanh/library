package com.project.library.borrow.internal.entity;

import com.project.library.book.internal.entity.BookItem;
import com.project.library.core.constant.BorrowStatus;
import com.project.library.core.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.UUID;

@Builder
@Entity
@Table(name = "borrow_record")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SQLDelete(sql = "UPDATE borrow_record SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class BorrowRecord extends BaseEntity {
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_item_id", nullable = false)
    private BookItem bookItem;
    @Column(name = "borrowed_at")
    private Instant borrowedAt;
    @Column(name = "due_date", nullable = false)
    private Instant dueDate;
    @Column(name = "return_date")
    private Instant returnDate;
    @Builder.Default
    @Column(name = "renewal_count", nullable = false)
    private int renewalCount = 0;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private BorrowStatus status;
}
