package com.ntt.exception;

import org.springframework.http.HttpStatus;

public class InstructorNotVerifiedException extends ApiException {

    public InstructorNotVerifiedException() {
        super(HttpStatus.FORBIDDEN, "Tài khoản giảng viên chưa được quản trị viên xác minh");
    }
}
