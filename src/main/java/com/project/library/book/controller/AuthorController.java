package com.project.library.book.controller;

import com.project.library.book.internal.dto.request.AuthorRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.service.AuthorService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/admin/authors")
@RequiredArgsConstructor
public class AuthorController {
    private final AuthorService authorService;
    private final MessageService messageService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuthorResponse>>> getAuthors(
            @RequestParam(value = "name", required = false) String name) {

        List<AuthorResponse> authors = authorService.getAuthors(name);
        String successMessage = messageService.getMessage("common.get_author_success");
        return ResponseUtil.success(successMessage, authors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuthorResponse>> getAuthorById(@PathVariable UUID id) {
        AuthorResponse author = authorService.getAuthorById(id);
        String successMessage = messageService.getMessage("common.get_author_success");
        return ResponseUtil.success(successMessage, author);
    }

    @PostMapping
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<AuthorResponse>> create(
            @RequestBody @Valid AuthorRequest authorRequest,
            HttpServletRequest httpServletRequest) {
        AuthorResponse response = authorService.createAuthor(authorRequest);
        String successMessage = messageService.getMessage("admin.create_author_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> updateAuthor(
            @PathVariable UUID id,
            @RequestBody @Valid AuthorRequest authorRequest,
            HttpServletRequest httpServletRequest) {

        authorService.updateAuthor(id, authorRequest);
        String successMessage = messageService.getMessage("admin.update_author_success");
        return ResponseUtil.success(successMessage, null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> deleteAuthor(@PathVariable UUID id,
                          HttpServletRequest httpServletRequest) {
        authorService.deleteAuthor(id);
        String successMessage = messageService.getMessage("admin.delete_author_success");
        return ResponseUtil.success(successMessage, null);
    }

}
