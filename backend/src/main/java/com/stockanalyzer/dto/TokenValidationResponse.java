package com.stockanalyzer.dto;

public class TokenValidationResponse {

    private boolean valid;
    private String message;
    private long expiresInSeconds;

    public TokenValidationResponse() {
    }

    public TokenValidationResponse(boolean valid, String message, long expiresInSeconds) {
        this.valid = valid;
        this.message = message;
        this.expiresInSeconds = expiresInSeconds;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public void setExpiresInSeconds(long expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }
}
