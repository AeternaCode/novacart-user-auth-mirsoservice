package com.test.userauthservice.common.exception.custom_exception;

public class EmailNotVerifiedException extends RuntimeException {
    private final String errorMsg;

    public EmailNotVerifiedException(String message, String errorMsg) {
        super(message);
        this.errorMsg = errorMsg;
    }
}
