package com.project.library.book.internal.service;

import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.request.UpdateBookRequest;
import com.project.library.book.internal.dto.response.AddBookResponse;
import com.project.library.book.internal.dto.response.BookDetailResponse;
import com.project.library.book.internal.dto.response.BookPreviewResponse;
import com.project.library.book.internal.dto.response.ClientBookDetailResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface BookService {
    BookPreviewResponse previewBook(String isbn);
    AddBookResponse createBook(AddBookRequest request, MultipartFile coverFile);
    BookDetailResponse getBookDetail(UUID bookId);
    ClientBookDetailResponse getClientBookDetail(UUID bookId);
    void updateBook(UUID bookId, UpdateBookRequest request, MultipartFile coverFile);
}
