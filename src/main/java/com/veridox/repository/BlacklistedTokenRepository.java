package com.veridox.repository;

import com.veridox.model.BlacklistedToken;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Date;

public interface BlacklistedTokenRepository extends MongoRepository<BlacklistedToken, String> {
    void deleteByExpiresAtBefore(Date date);
}
