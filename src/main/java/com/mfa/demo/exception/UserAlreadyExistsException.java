package com.mfa.demo.exception;

/** Thrown when a duplicate username or email is detected at registration. */
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) { super(message); }
}
