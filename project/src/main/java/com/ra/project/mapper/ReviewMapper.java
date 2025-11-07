package com.ra.project.mapper;

import com.ra.project.dto.response.ReviewResponse;
import com.ra.project.entity.Review;

public class ReviewMapper {
    public static ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .reviewId(review.getReviewId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .userName(review.getUser().getUsername())
                .userAvatar(review.getUser() != null ? review.getUser().getAvatarUrl() : null)
                .build();
    }
}
