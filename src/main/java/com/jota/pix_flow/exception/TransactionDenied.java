package com.jota.pix_flow.exception;

public class TransactionDenied extends RuntimeException {
    public TransactionDenied(String message) {
        super(message);
    }
    public TransactionDenied(){
        super("Transaction Denied, Check the fields e try again");
    }
}
