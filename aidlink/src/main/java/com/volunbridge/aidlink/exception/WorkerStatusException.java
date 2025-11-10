package com.volunbridge.aidlink.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN) // Sets the HTTP status code for this exception
public class WorkerStatusException extends RuntimeException {
    public WorkerStatusException(String message) {
        super(message);
    }

    public WorkerStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}
