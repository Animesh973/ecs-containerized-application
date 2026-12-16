package com.veridox.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "rate_limits")
public class RateLimitRecord {

    @Id
    private String username;
    private long remainingTokens;
    private Instant windowStart;

    @Indexed(expireAfter = "24h")
    private Instant updatedAt;

    public RateLimitRecord() {}

    public RateLimitRecord(String username, long remainingTokens, Instant windowStart, Instant updatedAt) {
        this.username = username;
        this.remainingTokens = remainingTokens;
        this.windowStart = windowStart;
        this.updatedAt = updatedAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getRemainingTokens() {
        return remainingTokens;
    }

    public void setRemainingTokens(long remainingTokens) {
        this.remainingTokens = remainingTokens;
    }

    public Instant getWindowStart() {
        return windowStart;
    }

    public void setWindowStart(Instant windowStart) {
        this.windowStart = windowStart;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
