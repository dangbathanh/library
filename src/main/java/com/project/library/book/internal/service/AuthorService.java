package com.project.library.book.internal.service;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.AuthorRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.entity.Author;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthorService {
    AuthorResponse createAuthor(AuthorRequest authorRequest);
    List<String> resolveAuthorIds(List<AddBookRequest.BookAuthorRequest> requests);
    List<AuthorResponse> getAuthors(String name);
    AuthorResponse getAuthorById(UUID id);
    AuthorResponse getAuthorByName(String name);
    Optional<AuthorResponse> findAuthorForPreview(String name);
    AuthorResponse getUnknownAuthor();
    List<Author> resolveAndGetAuthors(List<String> authorNames);
    void updateAuthor(UUID id, AuthorRequest authorRequest);
    void deleteAuthor(UUID id);
}
