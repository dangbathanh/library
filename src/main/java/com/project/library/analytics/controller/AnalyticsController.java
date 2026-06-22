package com.project.library.analytics.controller;

import com.project.library.analytics.internal.dto.BookCategoryStatsProjection;
import com.project.library.analytics.internal.dto.TopPostStatsProjection;
import com.project.library.analytics.internal.service.AnalyticsService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final MessageService messageService;

    @GetMapping("/books-by-category")
    public ResponseEntity<ApiResponse<List<BookCategoryStatsProjection>>> getBooksByCategoryStats() {
        List<BookCategoryStatsProjection> stats = analyticsService.getBooksByCategoryStats();
        String successMessage = messageService.getMessage("common.success");
        return ResponseUtil.success(successMessage, stats);
    }

    @GetMapping("/top-liked-posts")
    public ResponseEntity<ApiResponse<List<TopPostStatsProjection>>> getTop5MostLikedPosts() {

        List<TopPostStatsProjection> stats = analyticsService.getTop5MostLikedPosts();
        String successMessage = messageService.getMessage("common.success");
        return ResponseUtil.success(successMessage, stats);
    }
}
