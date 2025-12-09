package com.eazybytes.accounts.error_handler;

public class DuplicateRecordException extends ApiException {
    public DuplicateRecordException(String message) {
        super(message);
    }
}

