package com.jota.pix_flow.exception;

public class AccountNotFound extends RuntimeException {
    public AccountNotFound(String message) {
        super(message);
    }
    public AccountNotFound(){super("Account Not Found");}
}
