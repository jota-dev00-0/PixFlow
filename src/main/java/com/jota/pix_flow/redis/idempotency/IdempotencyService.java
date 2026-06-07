package com.jota.pix_flow.redis.idempotency;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final StringRedisTemplate redisTemplate;

    public boolean wasProcessed(UUID transactionId) {
        return redisTemplate.hasKey(IdempotencyKeys.transaction(transactionId));
    }

    public Optional<String> getResult(UUID transactionId) {
        String key = IdempotencyKeys.transaction(transactionId);
        return Optional.ofNullable(redisTemplate.opsForValue().get(key));
    }

    
    public void saveResult(UUID transactionId, String value) {
        String key = IdempotencyKeys.transaction(transactionId);
        redisTemplate.opsForValue().set(key, value, Duration.ofHours(24));
    }


    public boolean markProcessing(UUID transactionId) {
        String key = IdempotencyKeys.processing(transactionId);
        Boolean marked = redisTemplate.opsForValue()
                .setIfAbsent(key, "PROCESSING", Duration.ofHours(24));
        return Boolean.TRUE.equals(marked);
    }


    public void removeProcessing(UUID transactionId) {
        redisTemplate.delete(IdempotencyKeys.processing(transactionId));
    }
}
