package com.project.library.book.internal.service.impl;

import com.project.library.book.internal.entity.Book;
import com.project.library.book.internal.entity.BookItem;
import com.project.library.book.internal.repository.BookItemRepository;
import com.project.library.book.internal.repository.BookRepository;
import com.project.library.book.internal.service.BookItemService;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookItemServiceImpl implements BookItemService {
    private final BookItemRepository bookItemRepository;
    private final BookRepository bookRepository;

    @Override
    public List<String> createBookItems(Book book, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return java.util.Collections.emptyList();
        }
        List<BookItem> bookItemsToSave = new ArrayList<>();
        List<String> generatedBarcodes = new ArrayList<>();

        for (int i = 0; i < quantity; i++) {
            String barcode = this.generateUniqueBarcode();
            generatedBarcodes.add(barcode);
            BookItem item = new BookItem();
            item.setBook(book);
            item.setBarcode(barcode);
            item.setStatus("AVAILABLE");
            bookItemsToSave.add(item);
        }
        bookItemRepository.saveAll(bookItemsToSave);
        return generatedBarcodes;
    }

    @Override
    public List<String> addBookItem(UUID bookId, Integer quantity) {
        Book existingBook = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));
        return this.createBookItems(existingBook, quantity);
    }

    @Override
    public List<BookItem> getBookItemsByBookId(UUID bookId) {
        return bookItemRepository.findByBookId(bookId);
    }

    @Transactional
    public String generateUniqueBarcode() {
        Long nextSequence = bookItemRepository.getNextBarcodeSequence();
        String currentYearShort = String.valueOf(Year.now().getValue()).substring(2);
        String paddedSequence = String.format("%08d", nextSequence);
        return "LIB" + currentYearShort + paddedSequence;
    }
}
