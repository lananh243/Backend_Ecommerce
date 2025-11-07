package com.ra.project.controller;

import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;
import com.ra.project.service.WishListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishListController {
    @Autowired
    public WishListService wishListService;

    // Thêm sản phẩm vào yêu thích
    @PostMapping("/{productId}")
    public BaseResponse<String> addToWishList(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId) {
        return wishListService.addToWishList(userDetails.getUsername(), productId);
    }

    // Xóa sản phẩm khỏi yêu thích
    @DeleteMapping("/{productId}")
    public BaseResponse<String> removeFromWishList(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId) {
        return wishListService.removeFromWishList(userDetails.getUsername(), productId);
    }

    // Lấy danh sách sản phẩm yêu thích
    @GetMapping
    public BaseResponse<List<ProductResponse>> getWishList(
            @AuthenticationPrincipal UserDetails userDetails) {
        return wishListService.getWishList(userDetails.getUsername());
    }
}
