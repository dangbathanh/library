package com.project.library.core.utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ResponseUtil {
    public static <T> ResponseEntity<ApiResponse<T>> success(String message, T data) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .code("SUCCESS")
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<ApiResponse<T>> error(HttpStatus status, String code, String message) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .build();
        return ResponseEntity.status(status).body(response);
    }

    // 3. Phản hồi Download File (Dùng cho Export Excel sau này)
//    public static ResponseEntity<Resource> download(byte[] fileContent, String fileName) {
//        ByteArrayResource resource = new ByteArrayResource(fileContent);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
//                // Mime-type chuẩn cho file Excel (.xlsx)
//                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//                .contentLength(fileContent.length)
//                .body(resource);
//    }
}
