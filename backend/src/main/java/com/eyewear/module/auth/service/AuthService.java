package com.eyewear.module.auth.service;

import com.eyewear.module.auth.dto.AuthMeResponse;
import com.eyewear.module.auth.dto.LoginRequest;
import com.eyewear.module.auth.dto.LoginResponse;
import com.eyewear.module.auth.dto.RegisterRequest;
import com.eyewear.security.CustomUserDetails;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    AuthMeResponse register(RegisterRequest request);

    AuthMeResponse getMe(CustomUserDetails userDetails);
}
