package com.smartinfra.service.impl;

import com.smartinfra.model.User;
import com.smartinfra.dto.AuthDTO;
import com.smartinfra.exception.AppException;
import com.smartinfra.repository.UserRepository;
import com.smartinfra.util.JwtUtil;
import com.smartinfra.service.AuthService;
import com.smartinfra.util.AuditUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditUtil auditUtil;

    @Override
    public AuthDTO.LoginResponse register(AuthDTO.RegisterRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw AppException.badRequest("Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole("citizen"); // Public registration always creates citizen

        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        AuthDTO.LoginResponse response = new AuthDTO.LoginResponse();
        response.setToken(token);
        response.setUser(toProfile(user));
        return response;
    }

    @Override
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.unauthorized("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw AppException.unauthorized("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        AuthDTO.LoginResponse response = new AuthDTO.LoginResponse();
        response.setToken(token);
        response.setUser(toProfile(user));
        return response;
    }

    @Override
    public AuthDTO.ProfileResponse me(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.unauthorized("User not found"));
        return toProfile(user);
    }

    @Override
    public AuthDTO.CreateOfficialResponse createOfficial(AuthDTO.CreateOfficialRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw AppException.badRequest("Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole("official"); // Admin-created accounts are always official

        user = userRepository.save(user);

        auditUtil.logAction(
            "Official account created",
            email,
            user.getId(),
            Map.of("email", email)
        );

        AuthDTO.CreateOfficialResponse response = new AuthDTO.CreateOfficialResponse();
        response.setUser(toProfile(user));
        return response;
    }

    private AuthDTO.ProfileResponse toProfile(User user) {
        AuthDTO.ProfileResponse profile = new AuthDTO.ProfileResponse();
        profile.setId(user.getId());
        profile.setEmail(user.getEmail());
        profile.setFullName(user.getFullName());
        profile.setRole(user.getRole());
        return profile;
    }
}
