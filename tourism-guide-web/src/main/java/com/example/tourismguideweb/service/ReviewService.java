package com.example.tourismguideweb.service;

import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.Review;

public interface ReviewService {

    PageResult<Review> getReviews(String targetType, Long targetId, Integer page, Integer size);

    void addReview(String targetType, Long targetId, Integer rating, String content, Long userId);

    void updateReview(Long reviewId, Integer rating, String content, Long userId);

    void deleteReview(Long reviewId, Long userId);

    Double getAvgRating(String targetType, Long targetId);
}
