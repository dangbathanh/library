package com.project.library.book.controller;

import com.project.library.book.internal.service.BookExcelService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
@Slf4j
public class BookExcelController {

    private final BookExcelService bookExcelService;
    private final MessageService messageService;

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Object>> importBooks(@RequestParam("file") MultipartFile file) {
        log.info("Nhận yêu cầu import Excel. Tên file: {}, Size: {} bytes", file.getOriginalFilename(), file.getSize());
        bookExcelService.importBooksFromExcel(file);
        String successMessage = messageService.getMessage("book.import_success");
        return ResponseUtil.success(successMessage, null);
    }
}
