package com.merve.twitter.exception;

import org.springframework.http.HttpStatus;

public class RetweetException extends ApiException{
    public RetweetException(String message, HttpStatus status){
        super(message, status);
    }
}
