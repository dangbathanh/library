package com.project.library.borrow.controller;

import com.project.library.borrow.internal.dto.request.BorrowRequest;
import com.project.library.borrow.internal.dto.request.ReturnBookRequest;
import com.project.library.borrow.internal.dto.response.BorrowRecordResponse;
import com.project.library.borrow.internal.service.BorrowService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/borrows")
@RequiredArgsConstructor
public class BorrowController {
    private final BorrowService borrowService;
    private final MessageService messageService;

    @PostMapping("/borrow")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> borrowBook(
            @Valid @RequestBody BorrowRequest request,
            HttpServletRequest httpServletRequest) {
        BorrowRecordResponse response = borrowService.borrowBook(request);
        String successMessage = messageService.getMessage("admin.create_borrow_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PostMapping("/return")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(
            @Valid @RequestBody ReturnBookRequest request,
            HttpServletRequest httpServletRequest) {
        BorrowRecordResponse response = borrowService.returnBook(request);
        String successMessage = messageService.getMessage("admin.return_book_success");
        return ResponseUtil.success(successMessage, response);
    }
}
