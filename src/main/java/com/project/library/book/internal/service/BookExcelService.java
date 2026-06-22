package com.project.library.book.internal.service;

import com.project.library.book.internal.dto.BookImportRow;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.web.multipart.MultipartFile;

public interface BookExcelService {
    void importBooksFromExcel(MultipartFile file);
    BookImportRow validateRow(BookImportRow row);
    void saveBookAndItems(BookImportRow row);
    int parseIntegerSafe(String val);
    boolean isRowEmpty(Row row);
}
