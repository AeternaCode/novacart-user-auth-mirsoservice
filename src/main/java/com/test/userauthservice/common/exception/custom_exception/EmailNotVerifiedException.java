package com.test.userauthservice.common.exception.custom_exception;

import lombok.Getter;

@Getter
public class EmailNotVerifiedException extends RuntimeException {
    private final String errorMsg;

    public EmailNotVerifiedException(String message, String errorMsg) {
        super(message);
        this.errorMsg = errorMsg;
    }
}
