package com.veridox.service;

import com.veridox.model.BlacklistedToken;
import com.veridox.repository.BlacklistedTokenRepository;
import com.veridox.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class TokenBlacklistService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    public void blacklistToken(String token) {
        try {
            Date expiry = jwtUtil.extractExpiration(token);
            blacklistedTokenRepository.save(new BlacklistedToken(token, expiry));
        } catch (Exception e) {
            System.err.println("Could not blacklist invalid token: " + e.getMessage());
        }
    }

    public boolean isBlacklisted(String token) {
        return blacklistedTokenRepository.existsById(token);
    }

    @Scheduled(fixedRate = 600000)
    public void cleanupExpiredTokens() {
        blacklistedTokenRepository.deleteByExpiresAtBefore(new Date());
    }
}
