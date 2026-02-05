package com.merve.twitter.exception;


import org.springframework.http.HttpStatus;

public class CommentException extends ApiException {
    public CommentException(String message, HttpStatus status) {
        super(message, status);
    }
}
