package com.ra.project.service;

import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;

import java.util.List;

public interface WishListService {
    BaseResponse<String> addToWishList(String email, Long productId);
    BaseResponse<String> removeFromWishList(String email, Long productId);
    BaseResponse<List<ProductResponse>> getWishList(String email);
}
