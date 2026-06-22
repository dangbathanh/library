package com.project.library.book.internal.repository;

import com.project.library.book.internal.entity.Author;
import com.project.library.book.internal.entity.Category;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Optional<Category> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, UUID id);
    @Query("SELECT c FROM Category c " +
            "WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "ORDER BY c.name ASC")
    List<Category> searchByName(@Param("name") String name, Limit limit);
    long countByIdIn(Collection<UUID> ids);
}
