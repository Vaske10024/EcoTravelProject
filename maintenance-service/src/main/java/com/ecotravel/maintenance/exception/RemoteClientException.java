package com.ecotravel.maintenance.exception;

import org.springframework.http.HttpStatus;

public class RemoteClientException extends RuntimeException {

    private final HttpStatus status;

    public RemoteClientException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}