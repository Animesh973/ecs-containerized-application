package com.veridox.repository;

import com.veridox.model.PendingRegistration;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PendingRegistrationRepository extends MongoRepository<PendingRegistration, String> {
    void deleteByUsernameIgnoreCase(String username);
}
