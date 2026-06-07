package com.jota.pix_flow.redis.exception;

public class LockNotAcquiredException extends RuntimeException {
    public LockNotAcquiredException(String message) {
        super(message);
    }
    public LockNotAcquiredException() {
        super("It was not possible to acquire a lock.");
    }
}
