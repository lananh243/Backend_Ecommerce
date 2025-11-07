package com.ra.project.service;

import com.ra.project.dto.request.ProductRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {
    BaseResponse<List<ProductResponse>> getAllProducts();
    BaseResponse<ProductResponse> getProductDetail(Long productId);
    BaseResponse<?> createProduct(ProductRequest request);

    BaseResponse<List<ProductResponse>> searchProduct(String keyword);
}
