package com.project.library.analytics.internal.service;

import com.project.library.analytics.internal.dto.BookCategoryStatsProjection;
import com.project.library.analytics.internal.dto.TopPostStatsProjection;

import java.util.List;

public interface AnalyticsService {
    List<BookCategoryStatsProjection> getBooksByCategoryStats();
    List<TopPostStatsProjection> getTop5MostLikedPosts();
}
