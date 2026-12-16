package com.veridox.repository;

import com.veridox.model.RateLimitRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RateLimitRecordRepository extends MongoRepository<RateLimitRecord, String> {
}
