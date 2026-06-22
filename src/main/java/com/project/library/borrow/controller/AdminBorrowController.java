package com.project.library.borrow.controller;

import com.project.library.borrow.internal.dto.AdminBorrowRecordProjection;
import com.project.library.borrow.internal.service.BorrowService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/borrow-records")
@RequiredArgsConstructor
public class AdminBorrowController {

    private final BorrowService borrowService;
    private final MessageService messageService;

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<AdminBorrowRecordProjection>>> getActiveBorrows(
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
        Page<AdminBorrowRecordProjection> result = borrowService.getAllCurrentBorrows(pageable);
        String successMessage = messageService.getMessage("common.success");
        return ResponseUtil.success(successMessage, result);
    }
}
