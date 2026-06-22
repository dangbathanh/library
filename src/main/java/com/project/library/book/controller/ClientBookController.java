package com.project.library.book.controller;

import com.project.library.book.internal.dto.response.ClientBookDetailResponse;
import com.project.library.book.internal.service.BookService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/client/books")
@RequiredArgsConstructor
public class ClientBookController {
    private final BookService bookService;
    private final MessageService messageService;

    @GetMapping("/{bookId}")
    public ResponseEntity<ApiResponse<ClientBookDetailResponse>> getClientBookDetail(@PathVariable UUID bookId) {
        ClientBookDetailResponse response = bookService.getClientBookDetail(bookId);
        String successMessage = messageService.getMessage("common.add_book_success");
        return ResponseUtil.success(successMessage, response);
    }
}