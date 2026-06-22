package com.project.library.book.internal.service.impl;

import com.project.library.book.internal.dto.BookImportRow;
import com.project.library.book.internal.service.BookExcelService;
import com.project.library.core.exception.ExcelImportException;
import com.project.library.core.utils.ExcelUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookExcelServiceImpl implements BookExcelService {

    @Override
    @Transactional
    public void importBooksFromExcel(MultipartFile file) {
        List<BookImportRow> importRows = new ArrayList<>();
        boolean hasAnyError = false;

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();

            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                BookImportRow importRow = BookImportRow.builder()
                        .rowIndex(i)
                        .isbn(ExcelUtil.getCellValueAsString(row.getCell(0)))
                        .title(ExcelUtil.getCellValueAsString(row.getCell(1)))
                        .coverUrl(ExcelUtil.getCellValueAsString(row.getCell(2)))
                        .pageCount(parseIntegerSafe(ExcelUtil.getCellValueAsString(row.getCell(3))))
                        .printType(ExcelUtil.getCellValueAsString(row.getCell(4)))
                        .language(ExcelUtil.getCellValueAsString(row.getCell(5)))
                        .publishDate(ExcelUtil.getCellValueAsString(row.getCell(6)))
                        .description(ExcelUtil.getCellValueAsString(row.getCell(7)))
                        .publisherName(ExcelUtil.getCellValueAsString(row.getCell(8)))
                        .authorsRaw(ExcelUtil.getCellValueAsString(row.getCell(9)))
                        .categoriesRaw(ExcelUtil.getCellValueAsString(row.getCell(10)))
                        .quantity(parseIntegerSafe(ExcelUtil.getCellValueAsString(row.getCell(11))))
                        .build();

                importRow = validateRow(importRow);

                if (importRow.hasError()) {
                    hasAnyError = true;
                    Cell errorCell = row.createCell(12);
                    errorCell.setCellValue(importRow.errorMessage());
                    CellStyle errorStyle = workbook.createCellStyle();
                    Font font = workbook.createFont();
                    font.setColor(IndexedColors.RED.getIndex());
                    errorStyle.setFont(font);
                    errorCell.setCellStyle(errorStyle);
                }

                importRows.add(importRow);
            }

            if (hasAnyError) {
                Row headerRow = sheet.getRow(0);
                Cell headerErrorCell = headerRow.createCell(12);
                headerErrorCell.setCellValue("Lý do lỗi");

                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                workbook.write(bos);
                byte[] errorBytes = bos.toByteArray();
                throw new ExcelImportException("Dữ liệu file Excel không hợp lệ", errorBytes);
            }

            for (BookImportRow row : importRows) {
                saveBookAndItems(row);
            }

        } catch (ExcelImportException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi import Excel", e);
            throw new RuntimeException("Lỗi cấu trúc file Excel không thể đọc");
        }
    }

    public BookImportRow validateRow(BookImportRow row) {
        StringBuilder sb = new StringBuilder();
        if (row.isbn().isBlank()) sb.append("ISBN trống. ");
        if (row.title().isBlank()) sb.append("Tiêu đề trống. ");
        if (row.pageCount() <= 0) sb.append("Số trang phải lớn hơn 0. ");
        if (row.quantity() <= 0) sb.append("Số lượng phải lớn hơn 0. ");
        if (row.publisherName().isBlank()) sb.append("Nhà xuất bản trống. ");

        if (!sb.isEmpty()) {
            return BookImportRow.builder()
                    .rowIndex(row.rowIndex()).isbn(row.isbn()).title(row.title()).coverUrl(row.coverUrl())
                    .pageCount(row.pageCount()).printType(row.printType()).language(row.language())
                    .publishDate(row.publishDate()).description(row.description()).publisherName(row.publisherName())
                    .authorsRaw(row.authorsRaw()).categoriesRaw(row.categoriesRaw()).quantity(row.quantity())
                    .errorMessage(sb.toString().trim())
                    .build();
        }
        return row;
    }

    public void saveBookAndItems(BookImportRow row) {
        // Logic lưu DB thực tế của bác nằm ở đây
        log.info("Lưu thành công cuốn sách: {}", row.title());
    }

    public int parseIntegerSafe(String val) {
        try { return Integer.parseInt(val); } catch (NumberFormatException e) { return -1; }
    }

    public boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }
}
