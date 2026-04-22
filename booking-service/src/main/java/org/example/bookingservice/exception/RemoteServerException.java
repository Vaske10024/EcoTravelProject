package org.example.bookingservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RemoteServerException extends RuntimeException {

    private final HttpStatus status;

    public RemoteServerException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}