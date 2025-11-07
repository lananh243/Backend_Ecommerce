package com.ra.project.controller;

import com.ra.project.dto.request.ReviewRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ReviewResponse;
import com.ra.project.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // API thêm bình luận
    @PostMapping
    public BaseResponse<ReviewResponse> createReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReviewRequest request) {
        return reviewService.createReview(userDetails.getUsername(), request);
    }

    // API hiển thị danh sách bình luận của sản phẩm
    @GetMapping("/product/{productId}")
    public BaseResponse<List<ReviewResponse>> getReviewsByProduct(@PathVariable Long productId) {
        return reviewService.getReviewsByProduct(productId);
    }
}
