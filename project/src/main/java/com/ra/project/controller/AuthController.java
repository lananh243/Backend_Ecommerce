package com.ra.project.controller;

import com.ra.project.dto.request.LoginRequest;
import com.ra.project.dto.request.RegisterRequest;
import com.ra.project.dto.request.UpdateProfileRequest;
import com.ra.project.dto.response.AuthResponse;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.entity.User;
import com.ra.project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auths")
public class AuthController {

    @Autowired
    private UserService userService;

    // API đăng kí
    @PostMapping("/register")
    public BaseResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    // API đăng nhập
    @PostMapping("/login")
    public BaseResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    // API lấy thông tin tài khoản
    @GetMapping("/profile")
    public BaseResponse<AuthResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return userService.getProfile(userDetails.getUsername());
    }

    // API cập nhật thông tin cá nhân
    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<AuthResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @ModelAttribute UpdateProfileRequest request) {
        return userService.updateProfile(userDetails.getUsername(), request);
    }
}
