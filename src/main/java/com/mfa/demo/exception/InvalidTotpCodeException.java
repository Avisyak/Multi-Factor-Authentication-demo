package com.mfa.demo.exception;

public class InvalidTotpCodeException extends RuntimeException {
    public InvalidTotpCodeException(String message) { super(message); }
}
