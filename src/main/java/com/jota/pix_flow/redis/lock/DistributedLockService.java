package com.jota.pix_flow.redis.lock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class DistributedLockService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public boolean acquireLock(Long fromAccountId, Long toAccountId){
        String owner = UUID.randomUUID().toString();
        String key = LockKeys.transfer(fromAccountId, toAccountId);

        Boolean adquire =
                redisTemplate.opsForValue().setIfAbsent(key, owner, Duration.ofSeconds(30));
        return Boolean.TRUE.equals(adquire);
    }

    public void releaseLock(Long fromAccountId, Long toAccountId){
        String key = LockKeys.transfer(fromAccountId, toAccountId);
        redisTemplate.delete(key);
    }
}
