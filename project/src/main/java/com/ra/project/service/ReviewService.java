package com.ra.project.service;

import com.ra.project.dto.request.ReviewRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    BaseResponse<ReviewResponse> createReview(String userEmail, ReviewRequest request);
    BaseResponse<List<ReviewResponse>> getReviewsByProduct(Long productId);
}
