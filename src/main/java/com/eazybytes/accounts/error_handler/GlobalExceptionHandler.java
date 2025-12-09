package com.eazybytes.accounts.error_handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({com.eazybytes.accounts.error_handler.DuplicateRecordException.class})
    public ResponseEntity<ErrorResponse> handleDuplicate(com.eazybytes.accounts.error_handler.DuplicateRecordException ex, WebRequest request) {
        String msg = String.valueOf(ex);
        ErrorResponse er = new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), "Conflict", msg, request.getDescription(false));
        return new ResponseEntity<>(er, HttpStatus.CONFLICT);
    }

    @ExceptionHandler({com.eazybytes.accounts.error_handler.RecordNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(com.eazybytes.accounts.error_handler.RecordNotFoundException ex, WebRequest request) {
        String msg = String.valueOf(ex);
        ErrorResponse er = new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), "Not Found", msg, request.getDescription(false));
        return new ResponseEntity<>(er, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({com.eazybytes.accounts.error_handler.ApiException.class})
    public ResponseEntity<ErrorResponse> handleApi(com.eazybytes.accounts.error_handler.ApiException ex, WebRequest request) {
        String msg = String.valueOf(ex);
        ErrorResponse er = new ErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), "Bad Request", msg, request.getDescription(false));
        return new ResponseEntity<>(er, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> handleAll(Exception ex, WebRequest request) {
        String msg = String.valueOf(ex);
        ErrorResponse er = new ErrorResponse(LocalDateTime.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error", msg, request.getDescription(false));
        return new ResponseEntity<>(er, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
