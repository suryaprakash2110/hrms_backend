package com.example.hrms.exception;

@SuppressWarnings("serial")
public class UnauthorizedActionException extends RuntimeException {
    
    public UnauthorizedActionException(String message) {
        super(message);
    }
    
    public UnauthorizedActionException(String message, Throwable cause) {
        super(message, cause);
    }
}