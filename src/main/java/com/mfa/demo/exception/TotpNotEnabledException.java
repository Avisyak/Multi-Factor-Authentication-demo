package com.mfa.demo.exception;

public class TotpNotEnabledException extends RuntimeException {
    public TotpNotEnabledException(String message) { super(message); }
}
