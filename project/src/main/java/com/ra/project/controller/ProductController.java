package com.ra.project.controller;

import com.ra.project.dto.request.ProductRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;
import com.ra.project.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // Lấy danh sách tất cả sản phẩm
    @GetMapping
    public BaseResponse<List<ProductResponse>> getAllProducts() {
        return productService.getAllProducts();
    }

    // Lấy chi tiết sản phẩm theo ID
    @GetMapping("/{productId}")
    public BaseResponse<ProductResponse> getProductDetail(@PathVariable Long productId) {
        return productService.getProductDetail(productId);
    }

    // Thêm sản phẩm
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> createProduct(@Valid @ModelAttribute ProductRequest productRequest) {
        return productService.createProduct(productRequest);
    }

    // Tìm kiếm sản phẩm theo tên
    @GetMapping("/search")
    public BaseResponse<List<ProductResponse>> searchProducts(@RequestParam String keyword) {
        return productService.searchProduct(keyword);
    }

}
