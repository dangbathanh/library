package com.project.library.borrow.internal.repository;

import com.project.library.borrow.internal.dto.AdminBorrowRecordProjection;
import com.project.library.book.internal.entity.BookItem;
import com.project.library.borrow.internal.entity.BorrowRecord;
import com.project.library.core.constant.BorrowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {
    Optional<BorrowRecord> findByBookItemAndStatus(BookItem bookItem, BorrowStatus status);
    Optional<BorrowRecord> findByBookItem_BarcodeAndStatus(String barcode, BorrowStatus status);
    Optional<BorrowRecord> findByBookItem_BarcodeAndStatusIn(String barcode, List<BorrowStatus> status);
    @Query("""
            SELECT br.id as borrowRecordId,
            br.userId as userId,
            br.bookItem.book.title as bookTitle,
            br.bookItem.book.coverUrl as coverUrl,
            br.bookItem.barcode as barcode,
            br.borrowedAt as borrowedAt,
            br.dueDate as dueDate,
            br.status as status
            FROM BorrowRecord br
            WHERE br.returnDate IS NULL
            ORDER BY br.dueDate ASC
            """)
    Page<AdminBorrowRecordProjection> findAllCurrentBorrows(Pageable pageable);
}

