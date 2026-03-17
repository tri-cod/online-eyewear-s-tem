package com.eyewear.module.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthMeResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String avatarUrl;
    private String role;
    private String status;
}
