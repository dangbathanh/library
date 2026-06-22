package com.project.library.book.internal.repository;

import com.project.library.book.internal.entity.Author;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthorRepository extends JpaRepository<Author, UUID> {
    Optional<Author> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, UUID id);
    @Query("SELECT a FROM Author a " +
            "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "ORDER BY a.name ASC")
    List<Author> searchByName(@Param("name") String name, Limit limit);
    long countByIdIn(Collection<UUID> ids);
}

