package com.jota.pix_flow;

import com.jota.pix_flow.redis.idempotency.IdempotencyKeys;
import com.jota.pix_flow.redis.idempotency.IdempotencyService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class IdempotencyServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private IdempotencyService idempotencyService;


    @Test
    void wasProcessd(){
        UUID transactionID = UUID.randomUUID();

        idempotencyService.wasProcessed(transactionID);
        when(redisTemplate.hasKey(any())).thenReturn(true);
        Assertions.assertTrue(idempotencyService.wasProcessed(transactionID));
    }

    @Test
    void markProcessing(){
        UUID transactionID = UUID.randomUUID();

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(any(), any(), any())).thenReturn(true);

        Assertions.assertTrue(idempotencyService.markProcessing(transactionID));

        verify(valueOperations, times(1))
                .setIfAbsent(eq(IdempotencyKeys.processing(transactionID)), eq("PROCESSING"), eq(Duration.ofHours(24)));
    }

    @Test
    void saveResult(){
        UUID transactionID = UUID.randomUUID();
        String value = "Ask";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        idempotencyService.saveResult(transactionID, value);

        verify(valueOperations, times(1))
                .set(IdempotencyKeys.transaction(transactionID), value, Duration.ofHours(24));
    }
}
