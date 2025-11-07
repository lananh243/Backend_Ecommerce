package com.ra.project.service;


import com.ra.project.dto.request.LoginRequest;
import com.ra.project.dto.request.RegisterRequest;
import com.ra.project.dto.request.UpdateProfileRequest;
import com.ra.project.dto.response.AuthResponse;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.entity.User;

import java.util.List;

public interface UserService {
    BaseResponse<AuthResponse> register(RegisterRequest request);
    BaseResponse<AuthResponse> login(LoginRequest request);

    // Lấy thông tin người dùng
    BaseResponse<AuthResponse> getProfile(String email);
    BaseResponse<AuthResponse> updateProfile(String email, UpdateProfileRequest request);
    BaseResponse<List<AuthResponse>> getAllUsers();
}
