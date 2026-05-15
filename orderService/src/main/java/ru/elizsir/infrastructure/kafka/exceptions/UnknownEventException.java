package ru.elizsir.infrastructure.kafka.exceptions;

public class UnknownEventException extends RuntimeException {
    public UnknownEventException(String message) {
        super(message);
    }
}
