package com.veridox.service;

import com.veridox.model.RateLimitRecord;
import com.veridox.model.User;
import com.veridox.repository.RateLimitRecordRepository;
import com.veridox.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class RateLimitingService {

    private static final long ADMIN_QUOTA = 10000L;
    private static final long USER_QUOTA = 1L;
    private static final Duration USER_REFILL_INTERVAL = Duration.ofHours(1);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RateLimitRecordRepository rateLimitRecordRepository;

    public boolean tryConsume(String username) {
        if (isAdmin(username)) {
            return true;
        }

        Instant now = Instant.now();
        RateLimitRecord record = getOrRefreshRecord(username, now);
        if (record.getRemainingTokens() <= 0) {
            return false;
        }

        record.setRemainingTokens(record.getRemainingTokens() - 1);
        record.setWindowStart(now);
        record.setUpdatedAt(now);
        rateLimitRecordRepository.save(record);
        return true;
    }

    public long getRemainingTokens(String username) {
        if (isAdmin(username)) {
            return ADMIN_QUOTA;
        }
        return getOrRefreshRecord(username, Instant.now()).getRemainingTokens();
    }

    public long getTimeUntilRefill(String username) {
        if (isAdmin(username)) {
            return 0L;
        }

        Instant now = Instant.now();
        RateLimitRecord record = getOrRefreshRecord(username, now);
        if (record.getRemainingTokens() > 0) {
            return 0L;
        }

        Instant nextRefill = record.getWindowStart().plus(USER_REFILL_INTERVAL);
        return Math.max(0L, Duration.between(now, nextRefill).toMillis());
    }

    @Scheduled(fixedRate = 86400000)
    public void clearRateLimitCache() {
        rateLimitRecordRepository.deleteAll();
    }

    public void clearUserRateLimit(String username) {
        rateLimitRecordRepository.deleteById(username);
    }

    public void refundToken(String username) {
        if (isAdmin(username)) {
            return;
        }

        Instant now = Instant.now();
        RateLimitRecord record = rateLimitRecordRepository.findById(username).orElse(null);
        if (record != null) {
            record.setRemainingTokens(Math.min(USER_QUOTA, record.getRemainingTokens() + 1));
            record.setUpdatedAt(now);
            rateLimitRecordRepository.save(record);
        }
    }

    private boolean isAdmin(String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private RateLimitRecord getOrRefreshRecord(String username, Instant now) {
        RateLimitRecord record = rateLimitRecordRepository.findById(username).orElse(null);
        if (record == null) {
            return rateLimitRecordRepository.save(new RateLimitRecord(username, USER_QUOTA, now, now));
        }

        if (record.getWindowStart() == null || !now.isBefore(record.getWindowStart().plus(USER_REFILL_INTERVAL))) {
            record.setRemainingTokens(USER_QUOTA);
            record.setWindowStart(now);
            record.setUpdatedAt(now);
            return rateLimitRecordRepository.save(record);
        }

        return record;
    }
}
