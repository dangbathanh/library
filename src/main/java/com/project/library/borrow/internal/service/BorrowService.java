package com.project.library.borrow.internal.service;

import com.project.library.borrow.internal.dto.AdminBorrowRecordProjection;
import com.project.library.borrow.internal.dto.request.BorrowRequest;
import com.project.library.borrow.internal.dto.request.ReturnBookRequest;
import com.project.library.borrow.internal.dto.response.BorrowRecordResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BorrowService {
    BorrowRecordResponse borrowBook(BorrowRequest request);
    BorrowRecordResponse returnBook(ReturnBookRequest request);
    Page<AdminBorrowRecordProjection> getAllCurrentBorrows(Pageable pageable);
}
