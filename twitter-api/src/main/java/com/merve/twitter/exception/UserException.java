package com.merve.twitter.exception;

import org.springframework.http.HttpStatus;


public class UserException extends ApiException {
    public UserException(String message, HttpStatus status) {
        super(message, status);
    }
}