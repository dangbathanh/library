package com.project.library.book.controller;

import com.project.library.book.internal.dto.request.AddBookItemRequest;
import com.project.library.book.internal.dto.request.AddBookRequest;
import com.project.library.book.internal.dto.response.AddBookResponse;
import com.project.library.book.internal.dto.response.BookDetailResponse;
import com.project.library.book.internal.dto.response.BookPreviewResponse;
import com.project.library.book.internal.service.BookItemService;
import com.project.library.book.internal.service.BookService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/books")
@RequiredArgsConstructor
public class AdminBookController {
    private final BookService bookService;
    private final MessageService messageService;
    private final BookItemService bookItemService;

    @GetMapping("/preview/{isbn}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<BookPreviewResponse>> previewBook(
            @PathVariable String isbn,
            HttpServletRequest httpServletRequest) {
        BookPreviewResponse response = bookService.previewBook(isbn);
        String successMessage = messageService.getMessage("common.get_preview_book_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<AddBookResponse>> createBook(
            @RequestPart("bookData") @Valid AddBookRequest addBookRequest,
            @RequestPart(value = "coverFile", required = false) MultipartFile coverFile,
            HttpServletRequest httpServletRequest) {
        AddBookResponse response = bookService.createBook(addBookRequest,coverFile);
        String successMessage = messageService.getMessage("common.add_book_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PostMapping("/{bookId}/items")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest")
    public ResponseEntity<ApiResponse<List<String>>> addBookItems(
            @PathVariable UUID bookId,
            @RequestBody AddBookItemRequest request,
            HttpServletRequest httpServletRequest) {

        List<String> newBarcodes = bookItemService.addBookItem(bookId, request.quantity());
        String successMessage = messageService.getMessage("common.add_book_success");
        return ResponseUtil.success(successMessage, newBarcodes);
    }

    @GetMapping("/{bookId}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest")
    public ResponseEntity<ApiResponse<BookDetailResponse>> getBookDetail(
            @PathVariable UUID bookId,
            HttpServletRequest httpServletRequest) {
        BookDetailResponse response = bookService.getBookDetail(bookId);
        String successMessage = messageService.getMessage("common.add_book_success");
        return ResponseUtil.success(successMessage, response);
    }

}
