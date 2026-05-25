package com.intern.voice_notes.service;

import com.intern.voice_notes.dto.*;
import com.intern.voice_notes.entity.RefreshToken;
import com.intern.voice_notes.entity.User;
import com.intern.voice_notes.exception.UnauthorizedException;
import com.intern.voice_notes.repository.RefreshTokenRepository;
import com.intern.voice_notes.repository.UserRepository;
import com.intern.voice_notes.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .enabled(true)
                .build();

        userRepository.save(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        // Store hashed version of refresh token in database
        String hashedToken = hashToken(refreshToken);
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(user)
                .tokenHash(hashedToken)
                .expiresAt(LocalDateTime.now().plusNanos(jwtUtil.getRefreshTokenExpirationMs() * 1_000_000))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public LoginResponse refresh(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        if (!jwtUtil.validateToken(requestRefreshToken)) {
            throw new UnauthorizedException("Invalid refresh token signature or expired");
        }

        String email = jwtUtil.getEmailFromToken(requestRefreshToken);
        String hashedToken = hashToken(requestRefreshToken);

        RefreshToken tokenEntity = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not found"));

        if (tokenEntity.isRevoked()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }

        if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        String newAccessToken = jwtUtil.generateAccessToken(email);
        
        // Return existing refresh token or rotate. The spec mentions "New access token" for /refresh.
        // We'll keep the same refresh token or generate a new rotated one. Let's rotate it for extra security.
        String newRefreshToken = jwtUtil.generateRefreshToken(email);
        
        // Revoke the old token
        tokenEntity.setRevoked(true);
        refreshTokenRepository.save(tokenEntity);

        // Save the new token
        RefreshToken newRefreshTokenEntity = RefreshToken.builder()
                .user(tokenEntity.getUser())
                .tokenHash(hashToken(newRefreshToken))
                .expiresAt(LocalDateTime.now().plusNanos(jwtUtil.getRefreshTokenExpirationMs() * 1_000_000))
                .revoked(false)
                .build();
        refreshTokenRepository.save(newRefreshTokenEntity);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new UnauthorizedException("No refresh token provided");
        }
        String hashedToken = hashToken(refreshToken);
        RefreshToken tokenEntity = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        tokenEntity.setRevoked(true);
        refreshTokenRepository.save(tokenEntity);
    }

    public UserResponse getMe(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}