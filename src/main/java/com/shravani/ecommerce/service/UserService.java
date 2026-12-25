package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.LoginRequest;
import com.shravani.ecommerce.dto.request.RegisterRequest;
import com.shravani.ecommerce.dto.response.LoginResponse;
import com.shravani.ecommerce.dto.response.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);

    LoginResponse loginUser(LoginRequest request);

    UserResponse getCurrentUser(String email);
}
