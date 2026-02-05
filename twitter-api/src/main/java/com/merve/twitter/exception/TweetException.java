package com.merve.twitter.exception;

import org.springframework.http.HttpStatus;


public class TweetException extends ApiException {
    public TweetException(String message, HttpStatus status) {
        super(message, status);
    }
}
