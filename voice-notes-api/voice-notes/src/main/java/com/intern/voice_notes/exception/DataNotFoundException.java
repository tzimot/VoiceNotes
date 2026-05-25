package com.intern.voice_notes.exception;

import org.springframework.http.HttpStatus;

public class DataNotFoundException extends AppException {
    public DataNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
