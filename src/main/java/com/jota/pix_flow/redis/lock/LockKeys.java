package com.jota.pix_flow.redis.lock;

import lombok.Getter;

@Getter
public class LockKeys {
    public static final String ACCOUNT_LOCK = "lock:account";

    public static String transfer(Long fromAccount, Long toAccount){
        long lower = Math.min(fromAccount, toAccount);
        long higher = Math.max(fromAccount, toAccount);
        return ACCOUNT_LOCK + ":" + lower + ":" + higher;
    }
}
