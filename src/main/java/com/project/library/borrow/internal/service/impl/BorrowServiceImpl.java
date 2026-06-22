package com.project.library.borrow.internal.service.impl;

import com.project.library.book.internal.entity.BookItem;
import com.project.library.book.internal.repository.BookItemRepository;
import com.project.library.borrow.internal.dto.AdminBorrowRecordProjection;
import com.project.library.borrow.internal.dto.request.BorrowRequest;
import com.project.library.borrow.internal.dto.request.ReturnBookRequest;
import com.project.library.borrow.internal.dto.response.BorrowRecordResponse;
import com.project.library.borrow.internal.entity.BorrowRecord;
import com.project.library.borrow.internal.mapper.BorrowRecordMapper;
import com.project.library.borrow.internal.repository.BorrowRecordRepository;
import com.project.library.borrow.internal.service.BorrowService;
import com.project.library.core.constant.BookItemStatus;
import com.project.library.core.constant.BorrowStatus;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {
    private final BorrowRecordRepository borrowRecordRepository;
    private final BookItemRepository bookItemRepository;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    @Transactional
    public BorrowRecordResponse borrowBook(BorrowRequest request) {
        BookItem bookItem = bookItemRepository.findByBarcode(request.barcode())
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));

        if (!Objects.equals(bookItem.getStatus(), BookItemStatus.AVAILABLE.toString())) {
            throw new AppException(ErrorCode.BOOK_NOT_AVAILABLE);
        }

        Instant now = Instant.now();
        ZoneId vnZone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant dueDate = LocalDate.ofInstant(now, vnZone)
                .plusDays(request.borrowDays())
                .atTime(LocalTime.MAX)
                .atZone(vnZone)
                .toInstant();
        bookItem.setStatus(BookItemStatus.BORROWED.toString());
        bookItemRepository.save(bookItem);

        BorrowRecord record = BorrowRecord.builder()
                .userId(request.userId())
                .bookItem(bookItem)
                .status(BorrowStatus.BORROWING)
                .borrowedAt(now)
                .dueDate(dueDate)
                .build();

        borrowRecordRepository.save(record);

        return borrowRecordMapper.toResponse(record);
    }

    @Override
    public BorrowRecordResponse returnBook(ReturnBookRequest request) {
        BorrowRecord record = borrowRecordRepository
                .findByBookItem_BarcodeAndStatusIn(request.barcode(), List.of(BorrowStatus.BORROWING, BorrowStatus.OVERDUE))
                .orElseThrow(() -> new AppException(ErrorCode.BORROW_RECORD_NOT_FOUND));

        record.setStatus(BorrowStatus.RETURNED);
        record.setReturnDate(Instant.now());
        borrowRecordRepository.save(record);
        BookItem bookItem = record.getBookItem();
        if (request.isDamaged()) {
            bookItem.setStatus(BookItemStatus.DAMAGED.toString());
        } else {
            bookItem.setStatus(BookItemStatus.AVAILABLE.toString());
            bookItemRepository.save(bookItem);
        }
        return borrowRecordMapper.toResponse(record);
    }

    @Override
    public Page<AdminBorrowRecordProjection> getAllCurrentBorrows(Pageable pageable) {
        return borrowRecordRepository.findAllCurrentBorrows(pageable);
    }
}
