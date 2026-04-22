package org.example.financeservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RemoteClientException extends RuntimeException {

    private final HttpStatus status;

    public RemoteClientException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}