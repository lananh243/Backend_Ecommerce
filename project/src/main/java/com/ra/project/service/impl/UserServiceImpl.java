package com.ra.project.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ra.project.dto.request.LoginRequest;
import com.ra.project.dto.request.RegisterRequest;
import com.ra.project.dto.request.UpdateProfileRequest;
import com.ra.project.dto.response.AuthResponse;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.entity.Role;
import com.ra.project.entity.User;
import com.ra.project.exception.AppException;
import com.ra.project.mapper.UserMapper;
import com.ra.project.repository.RoleRepository;
import com.ra.project.repository.UserRepository;
import com.ra.project.security.jwt.JWTProvider;
import com.ra.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public BaseResponse<AuthResponse> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Email đã tồn tại", "Bad Request");
        }

        // Kiểm tra nhập lại mật khẩu
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Nhập lại mật khẩu không khớp", "Bad Request");
        }

        Role userRole = roleRepository.findByRoleName("ROLE_USER")
            .orElseGet(() -> {
                Role role = new Role();
                role.setRoleName("ROLE_USER");
                return roleRepository.save(role);
        });


        // Tạo người dùng mới
        User user = User.builder()
                .username(request.getUsername())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .gender(request.getGender())
                .password(passwordEncoder.encode(request.getPassword()))
                .avatarUrl(request.getAvatarUrl())
                .role(userRole)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        userRepository.save(user);

        // Tạo token JWT
        String accessToken  = jwtProvider.generateToken(user.getEmail());

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().getRoleName())
                .phoneNumber(user.getPhoneNumber())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
        return BaseResponse.success(HttpStatus.OK.value(), "Đăng ký thành công", authResponse);
    }

    @Override
    public BaseResponse<AuthResponse> login(LoginRequest request) {
        // Tìm người dùng theo email
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() ->
                new AppException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng", "Unauthorized"));


        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng", "Unauthorized");
        }


        // Tạo token JWT
        String accessToken  = jwtProvider.generateToken(user.getEmail());

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole() != null ? user.getRole().getRoleName() : "ROLE_USER")
                .phoneNumber(user.getPhoneNumber())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
        return BaseResponse.success(HttpStatus.OK.value(), "Đăng nhập thành công", authResponse);
    }

    @Override
    public BaseResponse<AuthResponse> getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + email));

        return BaseResponse.success(HttpStatus.OK.value(), "Lấy thông tin người dùng thành công", UserMapper.toAuthResponse(user));
    }

    @Override
    public BaseResponse<AuthResponse> updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + email));

        // Cập nhật thông tin người dùng
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setGender(request.getGender());
        user.setUpdatedAt(LocalDateTime.now());

        // Upload avatar
        MultipartFile avatar = request.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(avatar.getBytes(),
                        ObjectUtils.asMap("folder", "user_avatars"));
                user.setAvatarUrl(uploadResult.get("secure_url").toString());
            } catch (IOException e) {
                e.printStackTrace();
                return BaseResponse.error(500, "Upload ảnh thất bại", "Internal Server Error");
            }
        }

        userRepository.save(user);
        return BaseResponse.success(200, "Cập nhật thông tin người dùng thành công", UserMapper.toAuthResponse(user));
    }

    @Override
    public BaseResponse<List<AuthResponse>> getAllUsers() {
        List<User> users = userRepository.findAll();

        List<AuthResponse> listUsers = users.stream()
                .map(UserMapper::toAuthResponse)
                .toList();
        return BaseResponse.success(200, "Danh sách người dùng", listUsers);
    }


}
