package org.example.financeservice.exception;

public class ExternalServiceUnavailableException extends RuntimeException {
  public ExternalServiceUnavailableException(String message) {
    super(message);
  }
}