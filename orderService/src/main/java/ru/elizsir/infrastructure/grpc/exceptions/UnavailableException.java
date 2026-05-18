package ru.elizsir.infrastructure.grpc.exceptions;

public class UnavailableException extends RuntimeException {
    public UnavailableException(String message) {
        super(message);
    }
}
