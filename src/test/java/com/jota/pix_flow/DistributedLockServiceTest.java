package com.jota.pix_flow;

import com.jota.pix_flow.redis.lock.DistributedLockService;
import com.jota.pix_flow.redis.lock.LockKeys;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
public class DistributedLockServiceTest {

    @Mock
    RedisTemplate<String, String> redisTemplate;

    @Mock
    ValueOperations<String, String> valueOperations;

    @InjectMocks
    DistributedLockService lockService;

    @Test
    void LockAdquirido(){
        Long idFrom = 1L;
        Long idTo = 2L;

        Mockito.when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.setIfAbsent(any(), any(), any())).thenReturn(true);

        boolean result = lockService.acquireLock(idFrom, idTo);

        Assertions.assertTrue(result);
        Mockito.verify(valueOperations).setIfAbsent(eq(LockKeys.transfer(idFrom, idTo)), any(), eq(Duration.ofSeconds(30)));
    }


    @Test
    void LockNaoAdquirido(){
        Long idFrom = 1L;
        Long idTo = 2L;

        Mockito.when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.setIfAbsent(any(), any(), any())).thenReturn(false);

        boolean result = lockService.acquireLock(idFrom, idTo);

        Assertions.assertFalse(result);
        Mockito.verify(valueOperations)
                .setIfAbsent(eq(LockKeys.transfer(idFrom, idTo)), any(), eq(Duration.ofSeconds(30)));
    }
}
