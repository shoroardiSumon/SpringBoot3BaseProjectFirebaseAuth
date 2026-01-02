package com.example.base.response;

import lombok.Data;

/**
 * Response DTO for SMS service API calls.
 */
@Data
public class SMSResponse {
    private boolean success;
    private String message;
    private Obj obj;

    @Data
    public static class Obj {
        private String token;
    }
}


