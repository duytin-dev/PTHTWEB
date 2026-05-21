package com.ntt.exception;

import org.springframework.http.HttpStatus;

public class AccountInactiveException extends ApiException {

    public AccountInactiveException() {
        super(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa");
    }
}
