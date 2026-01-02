package com.example.base.exception;

public class FcmNotificationException extends RuntimeException {
    public FcmNotificationException(String message) {
        super(message);
    }
    // Add these new constructors
    public FcmNotificationException(String message, Throwable cause) {
        super(message, cause);
    }

    public FcmNotificationException(Throwable cause) {
        super(cause);
    }
}

