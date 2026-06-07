package com.jota.pix_flow.redis.idempotency;

import java.util.UUID;

public final class IdempotencyKeys {

    private IdempotencyKeys(){}

    public static final String IDEMPOTENCY = "idempotency:";
    public static final String IDEMPOTENCY_PROCESSING = "idempotency:processing:";

    public static String transaction (UUID key){
        return IDEMPOTENCY + key;
    }

    public static String processing(UUID key){
        return IDEMPOTENCY_PROCESSING + key;
    }

}
