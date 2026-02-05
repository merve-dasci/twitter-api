package com.merve.twitter.exception;

import com.merve.twitter.entity.Like;
import org.springframework.http.HttpStatus;

public class LikeException extends ApiException {
    public LikeException(String message, HttpStatus status) {
        super(message, status);
    }
}