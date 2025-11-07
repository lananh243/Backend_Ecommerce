package com.ra.project.dto.response;

import com.ra.project.enums.Gender;
import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthResponse {
    private String accessToken;
    private Long userId;
    private String lastName;
    private String firstName;
    private String email;
    private String role;
    private Gender gender;
    private String phoneNumber;
    private String avatarUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
