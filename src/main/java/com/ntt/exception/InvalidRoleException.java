package com.ntt.exception;

import org.springframework.http.HttpStatus;

public class InvalidRoleException extends ApiException {

    public InvalidRoleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
