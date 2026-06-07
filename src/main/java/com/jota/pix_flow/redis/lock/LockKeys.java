package com.jota.pix_flow.redis.lock;

import lombok.Getter;

@Getter
public class LockKeys {
    public static final String ACCOUNT_LOCK = "lock:account";

    public static String transfer(Long fromAccount, Long toAccount){
        return ACCOUNT_LOCK + ":" + fromAccount + ":" + toAccount;
    }
}
