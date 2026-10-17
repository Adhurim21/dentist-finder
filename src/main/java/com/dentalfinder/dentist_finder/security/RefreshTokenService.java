package com.dentalfinder.dentist_finder.security;

import com.dentalfinder.dentist_finder.model.RefreshToken;
import com.dentalfinder.dentist_finder.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private static final long REFRESH_TOKEN_DURATION = 7 * 24 * 60 * 60 * 1000L;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String createRefreshToken(String email,String role){
       RefreshToken refreshToken=RefreshToken.builder()
               .token(UUID.randomUUID().toString())
               .email(email)
               .role(role)
               .expiresAt(Instant.now().plusMillis(REFRESH_TOKEN_DURATION))
               .build();
       refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new IllegalArgumentException("Refresh token expired");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
    @Transactional
    public void revokeAllForUser(String email) {
        refreshTokenRepository.deleteByEmail(email);
    }

    @Transactional
    public void revokeAllForUser(String email, String role) {
        refreshTokenRepository.deleteByEmailAndRole(email, role);
    }

    // Keeps existing sessions working after the user changes their email
    @Transactional
    public void changeEmail(String oldEmail, String newEmail, String role) {
        refreshTokenRepository.updateEmail(oldEmail, newEmail, role);
    }
}
