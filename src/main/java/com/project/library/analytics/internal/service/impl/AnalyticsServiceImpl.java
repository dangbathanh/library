package com.project.library.analytics.internal.service.impl;

import com.project.library.analytics.internal.dto.BookCategoryStatsProjection;
import com.project.library.analytics.internal.dto.TopPostStatsProjection;
import com.project.library.analytics.internal.service.AnalyticsService;
import com.project.library.book.internal.repository.BookRepository;
import com.project.library.post.internal.repository.PostLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final BookRepository bookRepository;
    private final PostLikeRepository postLikeRepository;

    @Override
    public List<BookCategoryStatsProjection> getBooksByCategoryStats() {
        return bookRepository.countBooksByCategory();
    }

    @Override
    public List<TopPostStatsProjection> getTop5MostLikedPosts() {
        return postLikeRepository.findTopLikedPosts(Limit.of(5));
    }
}
