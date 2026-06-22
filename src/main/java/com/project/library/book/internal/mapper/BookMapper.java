package com.project.library.book.internal.mapper;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.entity.Author;
import com.project.library.book.internal.entity.Book;
import com.project.library.book.internal.entity.Category;
import com.project.library.book.internal.entity.Publisher;
import com.project.library.book.internal.repository.AuthorRepository;
import com.project.library.book.internal.repository.CategoryRepository;
import com.project.library.book.internal.repository.PublisherRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        unmappedTargetPolicy = ReportingPolicy.IGNORE)

public abstract class BookMapper {

    @Autowired
    protected AuthorRepository authorRepository;
    @Autowired
    protected PublisherRepository publisherRepository;
    @Autowired
    protected CategoryRepository categoryRepository;

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "coverUrl", source = "coverPath")

    @Mapping(target = "publisher", source = "publisherId")
    @Mapping(target = "authors", source = "authorIds")
    @Mapping(target = "categories", source = "categoryIds")
    public abstract Book toEntity(AddBookRequest request,
                                  String coverPath,
                                  String publisherId,
                                  List<String> authorIds,
                                  List<UUID> categoryIds);

    //public abstract BookResponse toResponse(BookEntity bookEntity);


    //@Named("idToPublisher")
    protected Publisher idToPublisher(String publisherId) {
        if (publisherId == null || publisherId.isBlank()) return null;
        return publisherRepository.getReferenceById(UUID.fromString(publisherId));
    }

   // @Named("idsToAuthors")
    protected Set<Author> idsToAuthors(List<String> authorIds) {
        if (authorIds == null || authorIds.isEmpty()) return Set.of();
        return authorIds.stream()
                .map(idStr -> authorRepository.getReferenceById(UUID.fromString(idStr)))
                .collect(Collectors.toSet());
    }

   // @Named("idsToCategories")
    protected Set<Category> idsToCategories(List<UUID> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) return Set.of();
        return categoryIds.stream()
                .map(categoryRepository::getReferenceById)
                .collect(Collectors.toSet());
    }
}
