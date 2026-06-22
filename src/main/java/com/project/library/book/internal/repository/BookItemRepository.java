package com.project.library.book.internal.repository;

import com.project.library.book.internal.entity.BookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookItemRepository extends JpaRepository<BookItem, UUID> {
    @Query(value = "SELECT NEXTVAL(book_barcode_sequence)", nativeQuery = true)
    Long getNextBarcodeSequence();
    List<BookItem> findByBookId(UUID bookId);
    Optional<BookItem> findByBarcode(String barcode);
}
