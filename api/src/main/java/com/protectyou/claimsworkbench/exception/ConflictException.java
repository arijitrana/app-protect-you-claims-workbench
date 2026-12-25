package com.protectyou.claimsworkbench.exception;

/** The change was based on data that is no longer current. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
