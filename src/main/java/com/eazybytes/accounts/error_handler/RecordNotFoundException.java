package com.eazybytes.accounts.error_handler;

public class RecordNotFoundException extends ApiException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}

