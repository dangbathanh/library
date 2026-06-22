package com.project.library.book.internal.service.impl;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.AuthorRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.dto.response.PublisherResponse;
import com.project.library.book.internal.entity.Author;
import com.project.library.book.internal.repository.AuthorRepository;
import com.project.library.book.internal.service.AuthorService;
import com.project.library.core.constant.SystemConstants;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.utils.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {
    private final AuthorRepository authorRepository;
    private final MessageService messageService;

    @Override
    public AuthorResponse createAuthor(AuthorRequest authorRequest) {
        Author author = Author.builder()
                .name(authorRequest.name())
                .shortDescription(authorRequest.shortDescription())
                .bio(authorRequest.bio())
                .build();
        Author save = authorRepository.save(author);
        return new AuthorResponse(save.getId(), save.getName(), save.getShortDescription());
    }

    @Override
    @Transactional
    public List<String> resolveAuthorIds(List<AddBookRequest.BookAuthorRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of(SystemConstants.SeedData.UNKNOWN_ID.toString());
        }

        List<String> finalIds = new ArrayList<>();
        List<AddBookRequest.BookAuthorRequest> newAuthorRequests = new ArrayList<>();
        Set<UUID> existingUuids = new HashSet<>();

        for (AddBookRequest.BookAuthorRequest req : requests) {
            if (req.id() != null && !req.id().isBlank()) {
                try {
                    existingUuids.add(UUID.fromString(req.id()));
                } catch (IllegalArgumentException e) {
                    throw new AppException(ErrorCode.AUTHOR_NOT_FOUND);
                }
            } else if (req.name() != null && !req.name().isBlank()) {
                newAuthorRequests.add(req);
            }
        }

        if (!existingUuids.isEmpty()) {
            long count = authorRepository.countByIdIn(existingUuids);
            if (count != existingUuids.size()) {
                throw new AppException(ErrorCode.AUTHOR_NOT_FOUND);
            }

            existingUuids.stream().map(UUID::toString).forEach(finalIds::add);
        }


        for (AddBookRequest.BookAuthorRequest req : newAuthorRequests) {
            AuthorRequest standardRequest = new AuthorRequest(req.name().trim(), req.shortDescription(), null);
            AuthorResponse response = this.createAuthor(standardRequest);
            finalIds.add(String.valueOf(response.id()));
        }

        return finalIds.isEmpty() ? List.of(SystemConstants.SeedData.UNKNOWN_ID.toString()) : finalIds;
    }

    @Override
    public List<AuthorResponse> getAuthors(String name) {
        List<Author> authors = authorRepository.searchByName(name, Limit.of(5));

        return authors.stream()
                .map(author -> new AuthorResponse(
                        author.getId(),
                        author.getName(),
                        author.getShortDescription()
                ))
                .toList();
    }

    @Override
    public AuthorResponse getAuthorById(UUID id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.AUTHOR_NOT_FOUND));
        return new AuthorResponse(author.getId(), author.getName(), author.getShortDescription());
    }

    @Override
    public AuthorResponse getAuthorByName(String name) {
        Author author = authorRepository.findByName(name)
                .orElseThrow(() -> new AppException(ErrorCode.AUTHOR_NOT_FOUND));
        return new AuthorResponse(author.getId(), author.getName(), author.getShortDescription());
    }

    @Override
    public Optional<AuthorResponse> findAuthorForPreview(String name) {
        return authorRepository.findByName(name)
                .map(author -> new AuthorResponse(author.getId(), author.getName(), author.getShortDescription()));
    }

    @Override
    public AuthorResponse getUnknownAuthor() {
        return authorRepository.findById(SystemConstants.SeedData.UNKNOWN_ID)
                .map(author -> new AuthorResponse(author.getId(), author.getName(), author.getShortDescription()))
                .orElseThrow(() -> new AppException(ErrorCode.AUTHOR_NOT_FOUND));
    }

    @Override
    public List<Author> resolveAndGetAuthors(List<String> authorNames) {
        if (authorNames == null || authorNames.isEmpty()) {
            return Collections.emptyList();
        }

        // Duyệt qua danh sách tên, kiểm tra DB hoặc tạo mới tại chỗ
        return authorNames.stream()
                .map(name -> authorRepository.findByName(name)
                        .orElseGet(() -> {
                            Author newAuthor = new Author();
                            newAuthor.setName(name);
                            // Lưu trực tiếp xuống bảng authors
                            return authorRepository.save(newAuthor);
                        }))
                .toList();
    }

    @Override
    public void updateAuthor(UUID id, AuthorRequest authorRequest) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.AUTHOR_NOT_FOUND));
        author.setName(authorRequest.name());
        author.setShortDescription(authorRequest.shortDescription());
        authorRepository.save(author);
    }

    @Override
    public void deleteAuthor(UUID id) {
        if(!authorRepository.existsById(id)){
            throw new AppException(ErrorCode.AUTHOR_NOT_FOUND);
        }
        authorRepository.deleteById(id);
    }
}
