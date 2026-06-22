package com.project.library.book.internal.repository;

import com.project.library.book.internal.entity.Publisher;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublisherRepository extends JpaRepository<Publisher, UUID> {
    @Query("SELECT p FROM Publisher p " +
            "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "ORDER BY p.name ASC")
    List<Publisher> searchByName(@Param("name") String name, Limit limit);
    Optional<Publisher> findByName(String name);
}
