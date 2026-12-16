package com.veridox;

import com.veridox.model.RateLimitRecord;
import com.veridox.model.User;
import com.veridox.repository.RateLimitRecordRepository;
import com.veridox.repository.UserRepository;
import com.veridox.service.RateLimitingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RateLimitingServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RateLimitRecordRepository rateLimitRecordRepository;

    @InjectMocks
    private RateLimitingService rateLimitingService;

    @Test
    public void testUserQuotaConsumption() {
        User user = new User();
        user.setUsername("testUser");
        user.setRole("USER");

        Map<String, RateLimitRecord> store = new ConcurrentHashMap<>();
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(rateLimitRecordRepository.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(store.get(inv.getArgument(0))));
        when(rateLimitRecordRepository.save(any(RateLimitRecord.class))).thenAnswer(inv -> {
            RateLimitRecord record = inv.getArgument(0);
            store.put(record.getUsername(), record);
            return record;
        });

        boolean firstRequest = rateLimitingService.tryConsume("testUser");
        assertTrue(firstRequest, "First request should be allowed");

        boolean secondRequest = rateLimitingService.tryConsume("testUser");
        assertFalse(secondRequest, "Second request should be blocked immediately");
    }
}
