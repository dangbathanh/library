package com.project.library.book.internal.service;

import com.project.library.book.internal.entity.Book;
import com.project.library.book.internal.entity.BookItem;

import java.util.List;
import java.util.UUID;

public interface BookItemService {
    List<String> createBookItems(Book book, Integer quantity);
    List<String> addBookItem(UUID bookId, Integer quantity);
    List<BookItem> getBookItemsByBookId(UUID bookId);
}
