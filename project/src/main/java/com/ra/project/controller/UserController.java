package com.ra.project.controller;

import com.ra.project.dto.response.AuthResponse;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.entity.User;
import com.ra.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public BaseResponse<List<AuthResponse>> getUsers() {
        return userService.getAllUsers();
    }
}
