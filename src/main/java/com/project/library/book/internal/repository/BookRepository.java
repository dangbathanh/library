package com.project.library.book.internal.repository;

import com.project.library.analytics.internal.dto.BookCategoryStatsProjection;
import com.project.library.book.internal.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {
    @Query(value =
            """
            SELECT c.name as categoryName, COUNT(b) as bookCount
            FROM Book b
            JOIN b.categories c
            GROUP BY c.name
            """)
    List<BookCategoryStatsProjection> countBooksByCategory();
}
