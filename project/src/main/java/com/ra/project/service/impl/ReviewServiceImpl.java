package com.ra.project.service.impl;

import com.ra.project.dto.request.ReviewRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ReviewResponse;
import com.ra.project.entity.Product;
import com.ra.project.entity.Review;
import com.ra.project.entity.User;
import com.ra.project.mapper.ReviewMapper;
import com.ra.project.repository.ProductRepository;
import com.ra.project.repository.ReviewRepository;
import com.ra.project.repository.UserRepository;
import com.ra.project.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public BaseResponse<ReviewResponse> createReview(String userEmail, ReviewRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + userEmail));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + request.getProductId()));

        Review review = Review.builder()
                .rating(request.getRating())
                .comment(request.getComment())
                .product(product)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();

        reviewRepository.save(review);

        return BaseResponse.success(201, "Thêm bình luận thành công", ReviewMapper.toResponse(review));
    }

    @Override
    public BaseResponse<List<ReviewResponse>> getReviewsByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        List<ReviewResponse> reviews = reviewRepository.findByProduct(product)
                .stream()
                .map(ReviewMapper::toResponse)
                .collect(Collectors.toList());
        return BaseResponse.success(200, "Danh sách bình luận của sản phẩm", reviews);
    }
}
