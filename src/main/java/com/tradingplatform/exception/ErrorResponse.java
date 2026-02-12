package com.tradingplatform.exception;

import java.time.OffsetDateTime;

public class ErrorResponse {
    private String message;
    private String path;
    private OffsetDateTime timestamp;

    public ErrorResponse(String message, String path, OffsetDateTime timestamp) {
        this.message = message;
        this.path = path;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
