package com.smartinfra.service;

import com.smartinfra.dto.AuthDTO;

public interface AuthService {
    AuthDTO.LoginResponse register(AuthDTO.RegisterRequest request);
    AuthDTO.LoginResponse login(AuthDTO.LoginRequest request);
    AuthDTO.ProfileResponse me(String userId);
    AuthDTO.CreateOfficialResponse createOfficial(AuthDTO.CreateOfficialRequest request);
}
