package com.project.library.book.controller;

import com.project.library.book.internal.dto.request.PublisherRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.dto.response.PublisherResponse;
import com.project.library.book.internal.service.PublisherService;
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
@RequestMapping("/api/v1/admin/publishers")
@RequiredArgsConstructor
public class PublisherController {
    private final PublisherService publisherService;
    private final MessageService messageService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PublisherResponse>>> getPublishers(
            @RequestParam(value = "name", required = false) String name) {
        List<PublisherResponse> publishers = publisherService.getPublishers(name);
        String successMessage = messageService.getMessage("common.get_publisher_success");
        return ResponseUtil.success(successMessage, publishers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PublisherResponse>> getPublisherById(@PathVariable UUID id) {
        PublisherResponse publisher = publisherService.getPublisherById(id);
        String successMessage = messageService.getMessage("common.get_publisher_success");
        return ResponseUtil.success(successMessage, publisher);
    }

    @PostMapping
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<PublisherResponse>> createPublisher(
            @RequestBody @Valid PublisherRequest request,
            HttpServletRequest httpServletRequest) {
        PublisherResponse response = publisherService.createPublisher(request);
        String successMessage = messageService.getMessage("admin.create_publisher_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> updatePublisher(
            @PathVariable UUID id,
            @RequestBody @Valid PublisherRequest request,
            HttpServletRequest httpServletRequest) {
        publisherService.updatePublisher(id, request);
        String successMessage = messageService.getMessage("admin.update_publisher_success");
        return ResponseUtil.success(successMessage, null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> deletePublisher(@PathVariable UUID id,
                                HttpServletRequest httpServletRequest) {
        publisherService.deletePublisher(id);
        String successMessage = messageService.getMessage("admin.delete_publisher_success");
        return ResponseUtil.success(successMessage, null);
    }
}
